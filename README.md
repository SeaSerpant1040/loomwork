<div align="center">

# 🧶 LOOMWORK

### *Write once. Run across Fabric and NeoForge.*

**Zero bloat. Shared registries. Automatic multiplayer config syncing.**

</div>

---

## ⚠️ Note for Players

**Loomwork is a dependency library mod** required by other mods—it does **not** add any blocks, items, mobs, or gameplay changes on its own.

* Only install Loomwork if another mod lists it as a requirement.
* Loomwork allows developers to build dual-loader mods from one shared codebase, **but players must still download the Fabric version for Fabric modpacks and the NeoForge version for NeoForge modpacks.**

---

## 📦 Requirements

* **Minecraft version:** 1.21.1
* **Mod loader:** Fabric **or** NeoForge
* **Fabric Dependency:** Fabric API *(required on Fabric only)*

---

## ⚡ Features

* **📦 Unified Registries (`LoomRegistry` & `LoomCreativeTabs`):** Registers Blocks, Items, Entities, and Creative Mode Tabs across both Fabric (`Registry.register`) and NeoForge (`DeferredRegister`) from one shared declaration.
* **📡 Client ↔ Server Networking (`LoomChannel`):** Wraps Minecraft's `CustomPacketPayload` and `StreamCodec` systems to send type-safe packets (`sendToServer`, `sendToPlayer`, `sendToAllPlayers`, `sendToTracking`, `sendToLevel`) with main-thread work queuing.
* **⚙️ Auto-Syncing JSON Configs (`LoomConfig`):** Reads and writes formatted `.json` files in `config/` using Gson, automatically syncing server balance settings to joining players and restoring local configs on disconnect.
* **🔥 Cross-Loader Events (`LoomEvents`):** Thread-safe, loader-agnostic listeners for `PLAYER_JOIN`, `PLAYER_LEAVE`, `CLIENT_DISCONNECT`, `SERVER_TICK_END`, `PLAYER_TICK_END`, and cancellable `BLOCK_BREAK` events.
* **🔍 Platform Utilities (`PlatformHelper`):** Exposes active mod loader detection, installed mod checks (`isModLoaded`), dev-environment checks, and config directory paths.

---

## 🛠️ For Developers: Gradle Setup (JitPack)

Add JitPack to your `repositories` and import the Loomwork submodules:

```groovy
repositories {
    mavenCentral()
    maven { url = 'https://jitpack.io' }
}

dependencies {
    // Common module
    compileOnly "com.github.SeaSerpant1040.loomwork:loomwork-common:1.0.0"

    // Fabric module
    modImplementation "com.github.SeaSerpant1040.loomwork:loomwork-fabric:1.0.0"

    // NeoForge module
    implementation "com.github.SeaSerpant1040.loomwork:loomwork-neoforge:1.0.0"
}
```

### Quickstart Examples

#### 1. Registering Items (`LoomRegistry`)
```java
public class ModItems {
    public static final LoomRegistry<Item> ITEMS =
            LoomRegistry.create(BuiltInRegistries.ITEM, "yourmodid");

    public static final RegistryEntry<Item> RUBY =
            ITEMS.register("ruby", () -> new Item(new Item.Properties()));

    public static void init() {
        ITEMS.register();
    }
}
```

#### 2. Sending Custom Packets (`LoomChannel`)
```java
public class ModNetworking {
    public static final LoomChannel CHANNEL = LoomChannel.create("yourmodid");

    public static void init() {
        CHANNEL.registerServerbound(MyPayload.TYPE, MyPayload.STREAM_CODEC, (payload, ctx) -> {
            ctx.enqueueWork(() -> {
                Player sender = ctx.getPlayer();
            });
        });
        CHANNEL.register();
    }
}
```

#### 3. Auto-Syncing Configs (`LoomConfig`)
```java
public class ModConfig {
    public int maxMana = 100;
    public boolean enableHardMode = false;

    public static final LoomConfig<ModConfig> INSTANCE =
            LoomConfig.register("yourmodid", "yourmodid", ModConfig.class, ModConfig::new, true);
}
```

#### 4. Listening to Events (`LoomEvents`)
```java
LoomEvents.PLAYER_JOIN.register(player -> {
    player.sendSystemMessage(Component.literal("Welcome to the server!"));
});

LoomEvents.BLOCK_BREAK.register((level, player, pos, state) -> {
    return state.is(Blocks.DIAMOND_BLOCK) && !player.isCreative();
});
```

---

## 👥 ~ Emily Gang ~ Roster

* **Creators:**
  * **SeaSerpantDev** — Owner / Lead Developer
  * **Apocalypsing** — Maintainer / DevOps
  * **Malina09** — Moderator
* **Credits:**
  * **CoolVictor2002** — Admin
  * **Whaleboy_14** — QA / Tester

---

## 🛡️ Acceptable Use & Security

While Loomwork is open-source under MIT, **~ Emily Gang ~** strictly opposes using this library to build hacked clients, unfair multiplayer cheats, server-crashing exploits, or malware. Third-party mods built with Loomwork are the sole responsibility of their respective authors.

If you discover a security or packet vulnerability inside Loomwork, please report it privately via the GitHub Security / Issues tab rather than exploiting it publicly.

---

## ⚖️ License

Licensed under the **MIT License** — see the `LICENSE` file for details.
