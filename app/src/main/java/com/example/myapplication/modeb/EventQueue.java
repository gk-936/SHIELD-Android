package com.example.myapplication.modeb;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class EventQueue {
    private static final BlockingQueue<Object> queue = new LinkedBlockingQueue<>();

    public static void enqueue(Object event) {
        queue.offer(event);
    }

    public static Object dequeue() throws InterruptedException {
        return queue.take();
    }

    public static int size() {
        return queue.size();
    }
}
