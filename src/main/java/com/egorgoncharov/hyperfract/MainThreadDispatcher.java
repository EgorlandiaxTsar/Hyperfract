package com.egorgoncharov.hyperfract;

import java.util.concurrent.ConcurrentLinkedQueue;

import static org.lwjgl.glfw.GLFW.glfwPostEmptyEvent;

public class MainThreadDispatcher {
    private static final ConcurrentLinkedQueue<Runnable> QUEUE = new ConcurrentLinkedQueue<>();

    public static void runOnMainThread(Runnable task) {
        QUEUE.offer(task);
        glfwPostEmptyEvent();
    }

    public static void drainQueue() {
        Runnable task;
        while ((task = QUEUE.poll()) != null) task.run();
    }

    public static boolean hasPendingTasks() {
        return !QUEUE.isEmpty();
    }
}
