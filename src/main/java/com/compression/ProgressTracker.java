package com.compression;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Tracks progress of file operations and displays progress updates.
 */

public class ProgressTracker {
    private long totalBytes;
    private long processedBytes;
    private long startTime;
    private Timer timer;
    private boolean active;
    private String currentOperation;

    public ProgressTracker() {
        this.active = false;
        this.currentOperation = "Processing";
    }

    /**
     * Starts tracking progress for an operation.
     */
    public void startTracking(long totalBytes) {
        this.totalBytes = totalBytes;
        this.processedBytes = 0;
        this.startTime = System.currentTimeMillis();
        this.active = true;

        // Start periodic progress display
        timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (active) {
                    displayProgress();
                }
            }
        }, 0, 1000); // Update every second
    }

    /**
     * Updates the progress with bytes processed.
     */
    public void updateProgress(long bytesProcessed) {
        this.processedBytes = bytesProcessed;
    }

    /**
     * Stops tracking progress.
     */
    public void stopTracking() {
        this.active = false;
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        // Print final progress
        displayProgress();
        System.out.println(); // New line after progress
    }

    /**
     * Displays the current progress.
     */
    private void displayProgress() {
        if (totalBytes <= 0) {
            System.out.print("\r" + currentOperation + ": " +
                    FileUtils.getReadableFileSize(processedBytes));
            return;
        }

        int progress = (int) ((processedBytes * 100) / totalBytes);
        int barLength = 40;
        int filledLength = (int) ((progress * barLength) / 100);

        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < barLength; i++) {
            if (i < filledLength) {
                bar.append("=");
            } else if (i == filledLength) {
                bar.append(">");
            } else {
                bar.append(" ");
            }
        }
        bar.append("]");

        long elapsedTime = System.currentTimeMillis() - startTime;
        double speed = elapsedTime > 0 ? (processedBytes / (double) elapsedTime) * 1000 : 0;
        String speedStr = FileUtils.getReadableFileSize((long) speed) + "/s";

        System.out.print("\r" + currentOperation + " " + bar + " " + progress + "% " +
                "(" + FileUtils.getReadableFileSize(processedBytes) + "/" +
                FileUtils.getReadableFileSize(totalBytes) + ") " + speedStr);
    }

    /**
     * Sets the operation name.
     */
    public void setOperation(String operation) {
        this.currentOperation = operation;
    }

    /**
     * Gets the current progress percentage.
     */
    public int getProgressPercentage() {
        if (totalBytes <= 0) {
            return 0;
        }
        return (int) ((processedBytes * 100) / totalBytes);
    }

    /**
     * Gets the estimated time remaining.
     */
    public String getEstimatedTimeRemaining() {
        if (processedBytes == 0) {
            return "Calculating...";
        }
        long elapsedTime = System.currentTimeMillis() - startTime;
        long bytesRemaining = totalBytes - processedBytes;
        double speed = processedBytes / (double) elapsedTime;
        long remainingMillis = (long) (bytesRemaining / speed);

        long seconds = remainingMillis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;

        if (minutes > 0) {
            return String.format("%d min %d sec", minutes, seconds);
        } else {
            return String.format("%d sec", seconds);
        }
    }

    /**
     * Resets the tracker.
     */
    public void reset() {
        this.totalBytes = 0;
        this.processedBytes = 0;
        this.startTime = 0;
        this.active = false;
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}
