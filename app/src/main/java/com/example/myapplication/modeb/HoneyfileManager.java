package com.example.myapplication.modeb;

import android.os.Environment;
import android.util.Log;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class HoneyfileManager {
    private static final String TAG = "HoneyfileManager";
    private static final Set<String> honeyfiles = new HashSet<>();

    public static void createHoneyfiles() {
        String[] decoys = {
            "financial_report.pdf",
            "backup_2023.docx",
            "salary_data.xlsx"
        };

        File docsDir = new File(Environment.getExternalStorageDirectory(), "Documents");
        if (!docsDir.exists()) docsDir.mkdirs();

        for (String decoy : decoys) {
            String path = docsDir.getAbsolutePath() + "/" + decoy;
            try {
                Runtime.getRuntime().exec("mkfifo " + path).waitFor();
                honeyfiles.add(path);
                Log.d(TAG, "Created FIFO: " + path);
            } catch (Exception e) {
                Log.e(TAG, "Failed to create FIFO: " + path, e);
            }
        }
    }

    public static boolean isHoneyfile(String path) {
        return honeyfiles.contains(path);
    }
}
