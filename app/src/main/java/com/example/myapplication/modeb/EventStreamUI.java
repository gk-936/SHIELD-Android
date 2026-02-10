package com.example.myapplication.modeb;

import java.util.ArrayList;
import java.util.List;

public class EventStreamUI {
    public interface EventListener {
        void onEvent(NormalizedEvent event);
    }

    private static final List<EventListener> listeners = new ArrayList<>();

    public static void addListener(EventListener listener) {
        synchronized (listeners) {
            listeners.add(listener);
        }
    }

    public static void removeListener(EventListener listener) {
        synchronized (listeners) {
            listeners.remove(listener);
        }
    }

    public static void broadcast(NormalizedEvent event) {
        synchronized (listeners) {
            for (EventListener listener : listeners) {
                listener.onEvent(event);
            }
        }
    }
}
