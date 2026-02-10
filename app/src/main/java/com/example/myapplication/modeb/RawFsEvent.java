package com.example.myapplication.modeb;

public class RawFsEvent {
    public final String fullPath;
    public final int event;
    public final long timestamp;

    public RawFsEvent(String fullPath, int event, long timestamp) {
        this.fullPath = fullPath;
        this.event = event;
        this.timestamp = timestamp;
    }
}
