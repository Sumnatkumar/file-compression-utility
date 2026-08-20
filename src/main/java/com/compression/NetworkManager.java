package com.compression;

import java.io.*;
import java.net.*;

/**
 * Handles network file transfer operations using sockets.
 * Supports sending and receiving files over TCP/IP.
 */

public class NetworkManager {

    private static final int BUFFER_SIZE = 8192;
    private static final int TIMEOUT = 30000; // 30 seconds
    private ProgressTracker progressTracker;

    public NetworkManager() {
        this.progressTracker = new ProgressTracker();
    }

    /**
     * Sends a file over the network to a specified server.
     * @param serverIP Server IP address
     * @param port Server port
     * @param filePath Path to file to send
     * @throws IOException if network or I/O error occurs
     */
    public void sendFile(String serverIP, int port, String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("File not found: " + filePath);
        }

        long fileSize = file.length();
        progressTracker.startTracking(fileSize);

        try (Socket socket = new Socket(serverIP, port);
             FileInputStream fis = new FileInputStream(file);
             BufferedOutputStream bos = new BufferedOutputStream(socket.getOutputStream());
             DataOutputStream dos = new DataOutputStream(bos)) {

            // Set timeout
            socket.setSoTimeout(TIMEOUT);

            // Send file name and size
            dos.writeUTF(file.getName());
            dos.writeLong(fileSize);

            // Send file data
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            long bytesSent = 0;

            System.out.println("Sending file: " + file.getName() + " (" + fileSize + " bytes)");

            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
                bytesSent += bytesRead;
                progressTracker.updateProgress(bytesSent);
            }

            dos.flush();
            System.out.println("✓ File sent successfully: " + file.getName());

        } catch (SocketException e) {
            throw new IOException("Network error: " + e.getMessage());
        } catch (SocketTimeoutException e) {
            throw new IOException("Connection timeout");
        } finally {
            progressTracker.stopTracking();
        }
    }

    /**
     * Receives a file from a network connection.
     * @param port Port to listen on
     * @param destPath Destination path for received file
     * @throws IOException if network or I/O error occurs
     */
    public void receiveFile(int port, String destPath) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Listening for connections on port " + port + "...");

            try (Socket clientSocket = serverSocket.accept();
                 BufferedInputStream bis = new BufferedInputStream(clientSocket.getInputStream());
                 DataInputStream dis = new DataInputStream(bis)) {

                System.out.println("Connection established from: " +
                        clientSocket.getInetAddress().getHostAddress());

                // Read file name and size
                String fileName = dis.readUTF();
                long fileSize = dis.readLong();

                progressTracker.startTracking(fileSize);

                // Create destination directory if it doesn't exist
                File destFile = new File(destPath);
                destFile.getParentFile().mkdirs();

                try (FileOutputStream fos = new FileOutputStream(destFile)) {
                    byte[] buffer = new byte[BUFFER_SIZE];
                    int bytesRead;
                    long bytesReceived = 0;

                    System.out.println("Receiving file: " + fileName + " (" + fileSize + " bytes)");

                    while (bytesReceived < fileSize) {
                        bytesRead = dis.read(buffer, 0, (int) Math.min(BUFFER_SIZE, fileSize - bytesReceived));
                        if (bytesRead == -1) break;

                        fos.write(buffer, 0, bytesRead);
                        bytesReceived += bytesRead;
                        progressTracker.updateProgress(bytesReceived);
                    }

                    System.out.println("✓ File received successfully: " + fileName);

                } catch (EOFException e) {
                    throw new IOException("Unexpected end of stream");
                }
            }
        } finally {
            progressTracker.stopTracking();
        }
    }

    /**
     * Sends file with progress callback.
     */
    public void sendFileWithProgress(String serverIP, int port, String filePath,
                                     ProgressCallback callback) throws IOException {
        // Implementation similar to sendFile but with callback
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("File not found: " + filePath);
        }

        try (Socket socket = new Socket(serverIP, port);
             FileInputStream fis = new FileInputStream(file);
             BufferedOutputStream bos = new BufferedOutputStream(socket.getOutputStream());
             DataOutputStream dos = new DataOutputStream(bos)) {

            socket.setSoTimeout(TIMEOUT);
            dos.writeUTF(file.getName());
            dos.writeLong(file.length());

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            long bytesSent = 0;
            long totalBytes = file.length();

            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
                bytesSent += bytesRead;
                if (callback != null) {
                    callback.onProgress(bytesSent, totalBytes);
                }
            }
            dos.flush();
        }
    }

    /**
     * Checks if a port is available.
     */
    public boolean isPortAvailable(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Interface for progress callbacks.
     */
    public interface ProgressCallback {
        void onProgress(long bytesTransferred, long totalBytes);
    }
}
