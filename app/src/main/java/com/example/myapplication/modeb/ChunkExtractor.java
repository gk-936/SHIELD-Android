package com.example.myapplication.modeb;

import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.Map;

public class ChunkExtractor {
    private static final int CHUNK_SIZE = 4096;
    private static final Map<String, Long> lastReadTime = new HashMap<>();
    private static final long THROTTLE_MS = 1000;

    public static byte[] extractChunk(String path) {
        Long lastRead = lastReadTime.get(path);
        long now = System.currentTimeMillis();
        
        if (lastRead != null && (now - lastRead) < THROTTLE_MS) {
            return null;
        }

        try (RandomAccessFile raf = new RandomAccessFile(path, "r")) {
            byte[] buffer = new byte[CHUNK_SIZE];
            int bytesRead = raf.read(buffer);
            lastReadTime.put(path, now);
            return bytesRead > 0 ? buffer : null;
        } catch (Exception e) {
            return null;
        }
    }
}
