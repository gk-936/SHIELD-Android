package com.example.myapplication.modeb;

import android.os.FileObserver;

public class EventNormalizer {
    
    public static NormalizedEvent normalize(Object rawEvent) {
        if (rawEvent instanceof RawFsEvent) {
            return normalizeFsEvent((RawFsEvent) rawEvent);
        } else if (rawEvent instanceof RawUiEvent) {
            return normalizeUiEvent((RawUiEvent) rawEvent);
        }
        return null;
    }

    private static NormalizedEvent normalizeFsEvent(RawFsEvent raw) {
        EventType type;
        ConfidenceLevel confidence;
        byte[] chunk = null;

        if (HoneyfileManager.isHoneyfile(raw.fullPath)) {
            type = EventType.FIFO_TOUCH;
            confidence = ConfidenceLevel.HIGH;
        } else {
            type = EventType.FILE_WRITE;
            confidence = ConfidenceLevel.MEDIUM;
            
            if ((raw.event & FileObserver.MODIFY) != 0) {
                chunk = ChunkExtractor.extractChunk(raw.fullPath);
            }
        }

        return new NormalizedEvent(-1, raw.fullPath, chunk, type, raw.timestamp, confidence);
    }

    private static NormalizedEvent normalizeUiEvent(RawUiEvent raw) {
        return new NormalizedEvent(-1, null, null, EventType.LOCKER, 
                                   raw.timestamp, ConfidenceLevel.HIGH);
    }
}
