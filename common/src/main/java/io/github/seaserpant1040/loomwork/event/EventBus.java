package io.github.seaserpant1040.loomwork.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class EventBus<T> {
    private final List<T> listeners = new CopyOnWriteArrayList<>();

    public void register(T listener) {
        listeners.add(listener);
    }

    public void post(Consumer<T> invoker) {
        for (T listener : listeners) {
            invoker.accept(listener);
        }
    }

    /**
     * Returns true if any listener cancels the action.
     */
    public boolean postCancellable(Predicate<T> invoker) {
        for (T listener : listeners) {
            if (invoker.test(listener)) {
                return true;
            }
        }
        return false;
    }
}
