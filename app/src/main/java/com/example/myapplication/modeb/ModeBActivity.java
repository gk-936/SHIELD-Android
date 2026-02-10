package com.example.myapplication.modeb;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.example.myapplication.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ModeBActivity extends AppCompatActivity implements EventStreamUI.EventListener {
    private TextView eventLog;
    private ScrollView scrollView;
    private Button startButton;
    private Button stopButton;
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modeb);

        eventLog = findViewById(R.id.eventLog);
        scrollView = findViewById(R.id.scrollView);
        startButton = findViewById(R.id.startButton);
        stopButton = findViewById(R.id.stopButton);

        startButton.setOnClickListener(v -> startCollection());
        stopButton.setOnClickListener(v -> stopCollection());

        requestPermissions();
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            }, 100);
        }
    }

    private void startCollection() {
        Intent intent = new Intent(this, ModeBCollectorService.class);
        startForegroundService(intent);
        EventStreamUI.addListener(this);
        appendLog("=== Mode B Started ===");
    }

    private void stopCollection() {
        Intent intent = new Intent(this, ModeBCollectorService.class);
        stopService(intent);
        EventStreamUI.removeListener(this);
        appendLog("=== Mode B Stopped ===");
    }

    @Override
    public void onEvent(NormalizedEvent event) {
        runOnUiThread(() -> {
            String time = timeFormat.format(new Date(event.timestamp));
            String msg = String.format("[%s] %s | %s | %s | chunk=%s",
                time,
                event.type,
                event.confidence,
                event.filePath != null ? event.filePath : "N/A",
                event.dataChunk != null ? event.dataChunk.length + "B" : "null"
            );
            appendLog(msg);
        });
    }

    private void appendLog(String msg) {
        eventLog.append(msg + "\n");
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }

    @Override
    protected void onDestroy() {
        EventStreamUI.removeListener(this);
        super.onDestroy();
    }
}
