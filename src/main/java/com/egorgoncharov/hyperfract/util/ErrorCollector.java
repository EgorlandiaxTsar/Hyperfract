package com.egorgoncharov.hyperfract.util;

import org.jspecify.annotations.Nullable;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ErrorCollector<E extends Exception> implements AutoCloseable {
    private final Queue<E> errors = new ConcurrentLinkedQueue<>();

    // For end-stream functions (like ```forEach()```)
    @FunctionalInterface
    public interface ThrowingTask<E extends Exception> {
        void run() throws E;
    }

    // For mid-stream functions (like ```map()```)
    @FunctionalInterface
    public interface ThrowingSupplier<T, E extends Exception> {
        T collect() throws E;
    }

    @Override
    public void close() throws E {
        if (!errors.isEmpty()) {
            E primary = errors.poll();
            errors.forEach(primary::addSuppressed);
            throw primary;
        }
    }

    public void run(ThrowingTask<E> task) {
        try {
            task.run();
        } catch (Exception e) {
            capture(e);
        }
    }

    @Nullable
    public <T> T collect(ThrowingSupplier<T, E> supplier) {
        try {
            return supplier.collect();
        } catch (Exception e) {
            capture(e);
            return null;
        }
    }

    public void add(E error) {
        errors.add(error);
    }

    @SuppressWarnings("unchecked")
    private void capture(Exception e) {
        if (e instanceof RuntimeException re) throw re;
        errors.add((E) e);
    }
}
