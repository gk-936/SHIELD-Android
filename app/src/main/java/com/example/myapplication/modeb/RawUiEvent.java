package com.example.myapplication.modeb;

public class RawUiEvent {
    public final String packageName;
    public final int eventType;
    public final long timestamp;

    public RawUiEvent(String packageName, int eventType, long timestamp) {
        this.packageName = packageName;
        this.eventType = eventType;
        this.timestamp = timestamp;
    }
}
