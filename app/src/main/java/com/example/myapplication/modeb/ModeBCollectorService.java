package com.example.myapplication.modeb;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Environment;
import android.os.IBinder;
import androidx.annotation.Nullable;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ModeBCollectorService extends Service {
    private static final String CHANNEL_ID = "modeb_channel";
    private final List<RansomFileObserver> observers = new ArrayList<>();
    private Thread processorThread;
    private volatile boolean running = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, buildNotification());
        
        HoneyfileManager.createHoneyfiles();
        startFileObservers();
        startEventProcessor();
    }

    private void startFileObservers() {
        File sdcard = Environment.getExternalStorageDirectory();
        String[] dirs = {"Documents", "Download", "DCIM", "Pictures"};

        for (String dir : dirs) {
            File target = new File(sdcard, dir);
            if (target.exists()) {
                RansomFileObserver observer = new RansomFileObserver(target.getAbsolutePath());
                observer.startWatching();
                observers.add(observer);
            }
        }
    }

    private void startEventProcessor() {
        running = true;
        processorThread = new Thread(() -> {
            while (running) {
                try {
                    Object rawEvent = EventQueue.dequeue();
                    NormalizedEvent normalized = EventNormalizer.normalize(rawEvent);
                    
                    if (normalized != null) {
                        try {
                            NativeDetector.processEvent(
                                normalized.pid,
                                normalized.dataChunk,
                                normalized.type.ordinal(),
                                normalized.confidence.ordinal()
                            );
                        } catch (UnsatisfiedLinkError e) {
                            // Native lib not loaded, skip
                        }
                        
                        EventStreamUI.broadcast(normalized);
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        processorThread.start();
    }

    @Override
    public void onDestroy() {
        running = false;
        if (processorThread != null) processorThread.interrupt();
        for (RansomFileObserver obs : observers) obs.stopWatching();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID, "Mode B Collector", NotificationManager.IMPORTANCE_LOW);
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);
    }

    private Notification buildNotification() {
        return new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Mode B Active")
            .setContentText("Monitoring filesystem events")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build();
    }
}
