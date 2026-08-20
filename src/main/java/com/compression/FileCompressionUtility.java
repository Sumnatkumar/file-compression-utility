package com.compression;

import java.util.Scanner;

/**
 * Main entry point for the File Compression Utility application.
 * Provides a menu-driven interface for compression/decompression operations
 * and network file transfer capabilities.
 */

public class FileCompressionUtility {
    private static final Scanner scanner = new Scanner(System.in);
    private static CompressionService compressionService;
    private static NetworkManager networkManager;

    public static void main(String[] args) {
        compressionService = new CompressionService();
        networkManager = new NetworkManager();

        System.out.println("=========================================");
        System.out.println("   FILE COMPRESSION UTILITY v1.0");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getUserChoice();

            switch (choice) {
                case 1:
                    compressFile();
                    break;
                case 2:
                    decompressFile();
                    break;
                case 3:
                    sendFileOverNetwork();
                    break;
                case 4:
                    receiveFileOverNetwork();
                    break;
                case 5:
                    compressAndSend();
                    break;
                case 6:
                    receiveAndDecompress();
                    break;
                case 0:
                    running = false;
                    System.out.println("Thank you for using File Compression Utility!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Compress File (GZIP)");
        System.out.println("2. Decompress File (GUNZIP)");
        System.out.println("3. Send File over Network (Compressed)");
        System.out.println("4. Receive File from Network");
        System.out.println("5. Compress and Send File");
        System.out.println("6. Receive and Decompress File");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static int getUserChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void compressFile() {
        System.out.print("Enter source file path: ");
        String sourcePath = scanner.nextLine();
        System.out.print("Enter destination file path (output.zip/.gz): ");
        String destPath = scanner.nextLine();

        try {
            boolean success = compressionService.compressFile(sourcePath, destPath);
            if (success) {
                System.out.println("✓ File compressed successfully!");
            } else {
                System.out.println("✗ Compression failed.");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void decompressFile() {
        System.out.print("Enter compressed file path: ");
        String sourcePath = scanner.nextLine();
        System.out.print("Enter destination file path: ");
        String destPath = scanner.nextLine();

        try {
            boolean success = compressionService.decompressFile(sourcePath, destPath);
            if (success) {
                System.out.println("✓ File decompressed successfully!");
            } else {
                System.out.println("✗ Decompression failed.");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void sendFileOverNetwork() {
        System.out.print("Enter server IP address: ");
        String serverIP = scanner.nextLine();
        System.out.print("Enter port number: ");
        int port = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter file path to send: ");
        String filePath = scanner.nextLine();

        try {
            networkManager.sendFile(serverIP, port, filePath);
        } catch (Exception e) {
            System.err.println("Error sending file: " + e.getMessage());
        }
    }

    private static void receiveFileOverNetwork() {
        System.out.print("Enter port to listen on: ");
        int port = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter destination path for received file: ");
        String destPath = scanner.nextLine();

        try {
            networkManager.receiveFile(port, destPath);
        } catch (Exception e) {
            System.err.println("Error receiving file: " + e.getMessage());
        }
    }

    private static void compressAndSend() {
        System.out.print("Enter source file path: ");
        String sourcePath = scanner.nextLine();
        System.out.print("Enter server IP address: ");
        String serverIP = scanner.nextLine();
        System.out.print("Enter port number: ");
        int port = Integer.parseInt(scanner.nextLine());

        try {
            // Create temporary compressed file
            String tempCompressed = "temp_" + System.currentTimeMillis() + ".gz";
            boolean compressed = compressionService.compressFile(sourcePath, tempCompressed);

            if (compressed) {
                networkManager.sendFile(serverIP, port, tempCompressed);
                // Clean up temp file
                FileUtils.deleteFile(tempCompressed);
                System.out.println("✓ File compressed and sent successfully!");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void receiveAndDecompress() {
        System.out.print("Enter port to listen on: ");
        int port = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter destination path for decompressed file: ");
        String destPath = scanner.nextLine();

        try {
            // Receive compressed file
            String tempReceived = "temp_received_" + System.currentTimeMillis() + ".gz";
            networkManager.receiveFile(port, tempReceived);

            // Decompress
            boolean decompressed = compressionService.decompressFile(tempReceived, destPath);
            if (decompressed) {
                System.out.println("✓ File received and decompressed successfully!");
            }
            // Clean up temp file
            FileUtils.deleteFile(tempReceived);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
