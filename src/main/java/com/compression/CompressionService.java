package com.compression;

import java.io.*;
import java.util.zip.*;

/**
 * Service class for handling file compression and decompression operations.
 * Supports both GZIP and ZIP compression formats.
 */

public class CompressionService {
    private static final int BUFFER_SIZE = 8192;
    private ProgressTracker progressTracker;

    public CompressionService() {
        this.progressTracker = new ProgressTracker();
    }

    /**
     * Compresses a file using GZIP or ZIP format based on file extension.
     * @param sourcePath Path to the source file
     * @param destPath Path to the destination compressed file
     * @return true if compression successful, false otherwise
     * @throws IOException if I/O error occurs
     */
    public boolean compressFile(String sourcePath, String destPath) throws IOException {
        File sourceFile = new File(sourcePath);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            throw new FileNotFoundException("Source file not found: " + sourcePath);
        }

        long fileSize = sourceFile.length();
        progressTracker.startTracking(fileSize);

        try {
            if (destPath.toLowerCase().endsWith(".gz") || destPath.toLowerCase().endsWith(".gzip")) {
                return compressGZIP(sourcePath, destPath);
            } else if (destPath.toLowerCase().endsWith(".zip")) {
                return compressZIP(sourcePath, destPath);
            } else {
                throw new IllegalArgumentException("Unsupported compression format. Use .gz or .zip");
            }
        } finally {
            progressTracker.stopTracking();
        }
    }

    /**
     * Compresses a file using GZIP algorithm.
     */
    private boolean compressGZIP(String sourcePath, String destPath) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];

        try (FileInputStream fis = new FileInputStream(sourcePath);
             FileOutputStream fos = new FileOutputStream(destPath);
             GZIPOutputStream gzipOS = new GZIPOutputStream(fos)) {

            int bytesRead;
            long bytesProcessed = 0;
            while ((bytesRead = fis.read(buffer)) != -1) {
                gzipOS.write(buffer, 0, bytesRead);
                bytesProcessed += bytesRead;
                progressTracker.updateProgress(bytesProcessed);
            }
            gzipOS.finish();
            return true;
        }
    }

    /**
     * Compresses a file using ZIP algorithm.
     */
    private boolean compressZIP(String sourcePath, String destPath) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];

        try (FileOutputStream fos = new FileOutputStream(destPath);
             ZipOutputStream zipOS = new ZipOutputStream(fos)) {

            File sourceFile = new File(sourcePath);
            ZipEntry zipEntry = new ZipEntry(sourceFile.getName());
            zipOS.putNextEntry(zipEntry);

            try (FileInputStream fis = new FileInputStream(sourcePath)) {
                int bytesRead;
                long bytesProcessed = 0;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    zipOS.write(buffer, 0, bytesRead);
                    bytesProcessed += bytesRead;
                    progressTracker.updateProgress(bytesProcessed);
                }
            }

            zipOS.closeEntry();
            return true;
        }
    }

    /**
     * Decompresses a compressed file.
     * @param sourcePath Path to compressed file
     * @param destPath Path to decompressed output file
     * @return true if decompression successful
     * @throws IOException if I/O error occurs
     */
    public boolean decompressFile(String sourcePath, String destPath) throws IOException {
        File sourceFile = new File(sourcePath);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            throw new FileNotFoundException("Compressed file not found: " + sourcePath);
        }

        long fileSize = sourceFile.length();
        progressTracker.startTracking(fileSize);

        try {
            if (sourcePath.toLowerCase().endsWith(".gz") || sourcePath.toLowerCase().endsWith(".gzip")) {
                return decompressGZIP(sourcePath, destPath);
            } else if (sourcePath.toLowerCase().endsWith(".zip")) {
                return decompressZIP(sourcePath, destPath);
            } else {
                throw new IllegalArgumentException("Unsupported compression format. Use .gz or .zip");
            }
        } finally {
            progressTracker.stopTracking();
        }
    }

    /**
     * Decompresses a GZIP file.
     */
    private boolean decompressGZIP(String sourcePath, String destPath) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];

        try (FileInputStream fis = new FileInputStream(sourcePath);
             GZIPInputStream gzipIS = new GZIPInputStream(fis);
             FileOutputStream fos = new FileOutputStream(destPath)) {

            int bytesRead;
            long bytesProcessed = 0;
            while ((bytesRead = gzipIS.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
                bytesProcessed += bytesRead;
                progressTracker.updateProgress(bytesProcessed);
            }
            return true;
        }
    }

    /**
     * Decompresses a ZIP file.
     */
    private boolean decompressZIP(String sourcePath, String destPath) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];

        try (FileInputStream fis = new FileInputStream(sourcePath);
             ZipInputStream zipIS = new ZipInputStream(fis)) {

            ZipEntry entry = zipIS.getNextEntry();
            if (entry == null) {
                throw new IOException("Empty ZIP file");
            }

            try (FileOutputStream fos = new FileOutputStream(destPath)) {
                int bytesRead;
                long bytesProcessed = 0;
                while ((bytesRead = zipIS.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    bytesProcessed += bytesRead;
                    progressTracker.updateProgress(bytesProcessed);
                }
            }

            zipIS.closeEntry();
            return true;
        }
    }

    /**
     * Gets the compression ratio.
     */
    public double getCompressionRatio(String originalPath, String compressedPath) {
        long originalSize = new File(originalPath).length();
        long compressedSize = new File(compressedPath).length();
        return (double) compressedSize / originalSize;
    }
}
