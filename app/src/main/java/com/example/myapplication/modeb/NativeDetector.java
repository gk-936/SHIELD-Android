package com.example.myapplication.modeb;

public class NativeDetector {
    static {
        System.loadLibrary("modeb_detector");
    }

    public static native int processEvent(int pid, byte[] dataChunk, int eventType, int confidence);
}
