package io.github.seaserpant1040.loomwork.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.seaserpant1040.loomwork.Loomwork;
import io.github.seaserpant1040.loomwork.network.LoomChannel;
import io.github.seaserpant1040.loomwork.platform.PlatformHelper;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class LoomConfig<T> {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Map<String, LoomConfig<?>> SYNCED_CONFIGS = new ConcurrentHashMap<>();
    private static LoomChannel INTERNAL_CHANNEL;

    private final String id;
    private final Path filePath;
    private final Class<T> configClass;
    private final Supplier<T> defaultSupplier;
    private final boolean syncToClient;
    private T localInstance;
    private T activeInstance;

    private LoomConfig(String modId, String fileName, Class<T> configClass, Supplier<T> defaultSupplier, boolean syncToClient) {
        this.id = modId + ":" + fileName;
        this.filePath = PlatformHelper.INSTANCE.getConfigDirectory().resolve(fileName + ".json");
        this.configClass = configClass;
        this.defaultSupplier = defaultSupplier;
        this.syncToClient = syncToClient;
        this.localInstance = defaultSupplier.get();
        this.activeInstance = this.localInstance;

        if (syncToClient) {
            SYNCED_CONFIGS.put(this.id, this);
        }
    }

    /**
     * Registers and immediately loads a JSON config file from config/<fileName>.json.
     */
    public static <T> LoomConfig<T> register(String modId, String fileName, Class<T> configClass, Supplier<T> defaultSupplier, boolean syncToClient) {
        LoomConfig<T> config = new LoomConfig<>(modId, fileName, configClass, defaultSupplier, syncToClient);
        config.load();
        return config;
    }

    /**
     * Returns the active config (uses synced server values when connected to a server, or local file otherwise).
     */
    public T get() {
        return activeInstance;
    }

    public void load() {
        try {
            if (Files.exists(filePath)) {
                String json = Files.readString(filePath);
                T loaded = GSON.fromJson(json, configClass);
                if (loaded != null) {
                    this.localInstance = loaded;
                    this.activeInstance = loaded;
                }
            }
            save(); // Writes defaults or updates missing fields on disk
        } catch (Exception e) {
            Loomwork.LOGGER.error("Failed to load Loomwork config at {}", filePath, e);
        }
    }

    public void save() {
        try {
            Files.createDirectories(filePath.getParent());
            Files.writeString(filePath, GSON.toJson(localInstance));
        } catch (IOException e) {
            Loomwork.LOGGER.error("Failed to save Loomwork config at {}", filePath, e);
        }
    }

    private void resetToLocal() {
        this.activeInstance = this.localInstance;
    }

    /**
     * Resets back to the player's local config when disconnecting from a multiplayer server.
     */
    public static void restoreAllLocal() {
        for (LoomConfig<?> config : SYNCED_CONFIGS.values()) {
            config.resetToLocal();
        }
    }

    /**
     * Call this when a player joins the server to sync all server-controlled configs to them.
     */
    public static void syncAllToPlayer(ServerPlayer player) {
        if (INTERNAL_CHANNEL == null) return;
        for (LoomConfig<?> config : SYNCED_CONFIGS.values()) {
            String json = GSON.toJson(config.localInstance);
            INTERNAL_CHANNEL.sendToPlayer(player, new ConfigSyncPayload(config.id, json));
        }
    }

    public static void initNetworking() {
        INTERNAL_CHANNEL = LoomChannel.create(Loomwork.MOD_ID);
        INTERNAL_CHANNEL.registerClientbound(ConfigSyncPayload.TYPE, ConfigSyncPayload.STREAM_CODEC, (payload, ctx) -> {
            ctx.enqueueWork(() -> {
                LoomConfig<?> target = SYNCED_CONFIGS.get(payload.configId());
                if (target != null) {
                    target.applyRemoteJson(payload.jsonData());
                }
            });
        });
        INTERNAL_CHANNEL.register();
    }

    private void applyRemoteJson(String json) {
        try {
            T synced = GSON.fromJson(json, configClass);
            if (synced != null) {
                this.activeInstance = synced;
                Loomwork.LOGGER.debug("Applied server config sync for {}", id);
            }
        } catch (Exception e) {
            Loomwork.LOGGER.error("Failed to parse synced config for {}", id, e);
        }
    }
}
