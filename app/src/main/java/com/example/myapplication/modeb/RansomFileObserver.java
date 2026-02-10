package com.example.myapplication.modeb;

import android.os.FileObserver;
import androidx.annotation.Nullable;

public class RansomFileObserver extends FileObserver {
    private final String basePath;

    public RansomFileObserver(String path) {
        super(path, CREATE | MODIFY | OPEN | MOVED_TO | MOVED_FROM);
        this.basePath = path;
    }

    @Override
    public void onEvent(int event, @Nullable String relativePath) {
        if (relativePath == null) return;

        String fullPath = basePath + "/" + relativePath;
        RawFsEvent evt = new RawFsEvent(fullPath, event, System.currentTimeMillis());
        EventQueue.enqueue(evt);
    }
}
