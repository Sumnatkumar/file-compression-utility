package com.compression.tests;

import com.compression.CompressionService;
import com.compression.FileUtils;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.nio.file.*;

public class CompressionServiceTest {
    private CompressionService compressionService;
    private static final String TEST_DIR = "test_files";
    private static final String TEST_FILE = TEST_DIR + "/test.txt";
    private static final String COMPRESSED_GZ = TEST_DIR + "/test.gz";
    private static final String COMPRESSED_ZIP = TEST_DIR + "/test.zip";
    private static final String DECOMPRESSED_FILE = TEST_DIR + "/test_decompressed.txt";

    @BeforeEach
    public void setUp() throws IOException {
        compressionService = new CompressionService();
        FileUtils.createDirectory(TEST_DIR);

        // Create test file
        String content = "This is a test file for compression testing.";
        FileUtils.writeFile(TEST_FILE, content.getBytes());
    }

    @AfterEach
    public void tearDown() {
        // Clean up test files
        FileUtils.deleteFile(TEST_FILE);
        FileUtils.deleteFile(COMPRESSED_GZ);
        FileUtils.deleteFile(COMPRESSED_ZIP);
        FileUtils.deleteFile(DECOMPRESSED_FILE);
        FileUtils.deleteFile(TEST_DIR);
    }

    @Test
    public void testCompressGZIP() throws IOException {
        boolean result = compressionService.compressFile(TEST_FILE, COMPRESSED_GZ);
        assertTrue(result);
        assertTrue(new File(COMPRESSED_GZ).exists());
        assertTrue(new File(COMPRESSED_GZ).length() > 0);
    }

    @Test
    public void testCompressZIP() throws IOException {
        boolean result = compressionService.compressFile(TEST_FILE, COMPRESSED_ZIP);
        assertTrue(result);
        assertTrue(new File(COMPRESSED_ZIP).exists());
        assertTrue(new File(COMPRESSED_ZIP).length() > 0);
    }

    @Test
    public void testDecompressGZIP() throws IOException {
        // Compress first
        compressionService.compressFile(TEST_FILE, COMPRESSED_GZ);

        // Decompress
        boolean result = compressionService.decompressFile(COMPRESSED_GZ, DECOMPRESSED_FILE);
        assertTrue(result);

        // Verify content
        byte[] original = FileUtils.readFile(TEST_FILE);
        byte[] decompressed = FileUtils.readFile(DECOMPRESSED_FILE);
        assertArrayEquals(original, decompressed);
    }

    @Test
    public void testDecompressZIP() throws IOException {
        // Compress first
        compressionService.compressFile(TEST_FILE, COMPRESSED_ZIP);

        // Decompress
        boolean result = compressionService.decompressFile(COMPRESSED_ZIP, DECOMPRESSED_FILE);
        assertTrue(result);

        // Verify content
        byte[] original = FileUtils.readFile(TEST_FILE);
        byte[] decompressed = FileUtils.readFile(DECOMPRESSED_FILE);
        assertArrayEquals(original, decompressed);
    }

    @Test
    public void testCompressionRatio() throws IOException {
        compressionService.compressFile(TEST_FILE, COMPRESSED_GZ);
        double ratio = compressionService.getCompressionRatio(TEST_FILE, COMPRESSED_GZ);
        assertTrue(ratio > 0 && ratio <= 1);
    }

    @Test
    public void testInvalidSourceFile() {
        assertThrows(FileNotFoundException.class, () -> {
            compressionService.compressFile("nonexistent.txt", "output.gz");
        });
    }

    @Test
    public void testInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> {
            compressionService.compressFile(TEST_FILE, "output.xyz");
        });
    }

    @Test
    public void testLargeFileCompression() throws IOException {
        // Create a larger test file
        String largeContent = "A".repeat(1024 * 1024); // 1MB
        String largeFile = TEST_DIR + "/large.txt";
        FileUtils.writeFile(largeFile, largeContent.getBytes());

        boolean result = compressionService.compressFile(largeFile, TEST_DIR + "/large.gz");
        assertTrue(result);

        // Clean up
        FileUtils.deleteFile(largeFile);
        FileUtils.deleteFile(TEST_DIR + "/large.gz");
    }
}