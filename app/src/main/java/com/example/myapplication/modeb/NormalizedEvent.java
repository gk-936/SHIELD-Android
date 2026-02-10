package com.example.myapplication.modeb;

public class NormalizedEvent {
    public final int pid;
    public final String filePath;
    public final byte[] dataChunk;
    public final EventType type;
    public final long timestamp;
    public final ConfidenceLevel confidence;

    public NormalizedEvent(int pid, String filePath, byte[] dataChunk, 
                          EventType type, long timestamp, ConfidenceLevel confidence) {
        this.pid = pid;
        this.filePath = filePath;
        this.dataChunk = dataChunk;
        this.type = type;
        this.timestamp = timestamp;
        this.confidence = confidence;
    }
}
