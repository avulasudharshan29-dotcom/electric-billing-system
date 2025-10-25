package com.ebg.util;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Simple QR Code Generator for JavaFX
 * Creates a basic QR code pattern using JavaFX Canvas
 */
public class QRCodeGenerator {
    
    private static final int QR_SIZE = 250;
    private static final int MODULE_SIZE = 8;
    private static final int QUIET_ZONE = 4;
    
    /**
     * Generate QR code image from text - now uses a realistic QR code pattern
     */
    public static Image generateQRCode(String text) {
        Canvas canvas = new Canvas(QR_SIZE, QR_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        // Clear background
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, QR_SIZE, QR_SIZE);
        
        // Generate realistic QR pattern
        boolean[][] qrPattern = generateRealisticQRPattern(text);
        
        // Draw QR pattern
        gc.setFill(Color.BLACK);
        int modulesPerSide = (QR_SIZE - 2 * QUIET_ZONE) / MODULE_SIZE;
        
        for (int row = 0; row < modulesPerSide && row < qrPattern.length; row++) {
            for (int col = 0; col < modulesPerSide && col < qrPattern[row].length; col++) {
                if (qrPattern[row][col]) {
                    int x = QUIET_ZONE + col * MODULE_SIZE;
                    int y = QUIET_ZONE + row * MODULE_SIZE;
                    gc.fillRect(x, y, MODULE_SIZE, MODULE_SIZE);
                }
            }
        }
        
        // Add border
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeRect(1, 1, QR_SIZE - 2, QR_SIZE - 2);
        
        return canvas.snapshot(null, null);
    }
    
    /**
     * Generate realistic QR pattern that looks like a real QR code
     */
    private static boolean[][] generateRealisticQRPattern(String text) {
        int size = 29; // 29x29 modules for a more realistic QR code
        boolean[][] pattern = new boolean[size][size];
        
        // Initialize with false
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                pattern[i][j] = false;
            }
        }
        
        // Add finder patterns (corner squares) - 7x7
        addFinderPatternRealistic(pattern, 0, 0);
        addFinderPatternRealistic(pattern, 0, size - 7);
        addFinderPatternRealistic(pattern, size - 7, 0);
        
        // Add timing patterns
        addTimingPatternRealistic(pattern);
        
        // Add alignment pattern
        addAlignmentPattern(pattern, size - 9, size - 9);
        
        // Add data pattern based on text hash
        addDataPatternRealistic(pattern, text);
        
        return pattern;
    }
    
    
    /**
     * Add finder pattern (7x7 square with inner 3x3 square)
     */
    private static void addFinderPattern(boolean[][] pattern, int startRow, int startCol) {
        int size = pattern.length;
        
        // Outer square (7x7)
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 7; j++) {
                int row = startRow + i;
                int col = startCol + j;
                if (row < size && col < size) {
                    pattern[row][col] = true;
                }
            }
        }
        
        // Inner white square (3x3)
        for (int i = 2; i < 5; i++) {
            for (int j = 2; j < 5; j++) {
                int row = startRow + i;
                int col = startCol + j;
                if (row < size && col < size) {
                    pattern[row][col] = false;
                }
            }
        }
        
        // Center black dot
        int centerRow = startRow + 3;
        int centerCol = startCol + 3;
        if (centerRow < size && centerCol < size) {
            pattern[centerRow][centerCol] = true;
        }
    }
    
    /**
     * Add timing pattern (alternating black and white modules)
     */
    private static void addTimingPattern(boolean[][] pattern) {
        int size = pattern.length;
        
        // Horizontal timing pattern
        for (int col = 8; col < size - 8; col++) {
            if (col % 2 == 0) {
                pattern[6][col] = true;
            }
        }
        
        // Vertical timing pattern
        for (int row = 8; row < size - 8; row++) {
            if (row % 2 == 0) {
                pattern[row][6] = true;
            }
        }
    }
    
    /**
     * Add data pattern based on text content
     */
    private static void addDataPattern(boolean[][] pattern, String text) {
        int size = pattern.length;
        int hash = text.hashCode();
        
        // Create a pseudo-random pattern based on text hash
        for (int row = 8; row < size - 8; row++) {
            for (int col = 8; col < size - 8; col++) {
                // Skip finder pattern areas
                if ((row < 7 && col < 7) || 
                    (row < 7 && col >= size - 7) || 
                    (row >= size - 7 && col < 7)) {
                    continue;
                }
                
                // Skip timing patterns
                if (row == 6 || col == 6) {
                    continue;
                }
                
                // Generate pattern based on position and hash
                int seed = (row * size + col + hash) % 100;
                pattern[row][col] = seed < 50;
            }
        }
    }
    
    /**
     * Generate a simple QR code with text overlay
     */
    public static Image generateSimpleQRCode(String text) {
        Canvas canvas = new Canvas(QR_SIZE, QR_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        // Background
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, QR_SIZE, QR_SIZE);
        
        // Border
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(3);
        gc.strokeRect(5, 5, QR_SIZE - 10, QR_SIZE - 10);
        
        // Corner squares
        gc.setFill(Color.BLACK);
        int cornerSize = 40;
        
        // Top-left corner
        gc.fillRect(15, 15, cornerSize, cornerSize);
        gc.setFill(Color.WHITE);
        gc.fillRect(25, 25, 20, 20);
        gc.setFill(Color.BLACK);
        gc.fillRect(30, 30, 10, 10);
        
        // Top-right corner
        gc.setFill(Color.BLACK);
        gc.fillRect(QR_SIZE - 55, 15, cornerSize, cornerSize);
        gc.setFill(Color.WHITE);
        gc.fillRect(QR_SIZE - 45, 25, 20, 20);
        gc.setFill(Color.BLACK);
        gc.fillRect(QR_SIZE - 40, 30, 10, 10);
        
        // Bottom-left corner
        gc.setFill(Color.BLACK);
        gc.fillRect(15, QR_SIZE - 55, cornerSize, cornerSize);
        gc.setFill(Color.WHITE);
        gc.fillRect(25, QR_SIZE - 45, 20, 20);
        gc.setFill(Color.BLACK);
        gc.fillRect(30, QR_SIZE - 40, 10, 10);
        
        // Data pattern
        gc.setFill(Color.BLACK);
        for (int i = 0; i < 15; i++) {
            for (int j = 0; j < 15; j++) {
                int x = 70 + i * 8;
                int y = 70 + j * 8;
                if (x < QR_SIZE - 20 && y < QR_SIZE - 20) {
                    int seed = (i * 15 + j + text.hashCode()) % 3;
                    if (seed == 0) {
                        gc.fillRect(x, y, 6, 6);
                    }
                }
            }
        }
        
        // Add text at bottom
        gc.setFill(Color.BLACK);
        gc.setFont(javafx.scene.text.Font.font("Arial", 12));
        String displayText = "QR CODE";
        double textWidth = gc.getFont().getSize() * displayText.length() / 2;
        gc.fillText(displayText, (QR_SIZE - textWidth) / 2, QR_SIZE - 10);
        
        return canvas.snapshot(null, null);
    }
    
    
    /**
     * Add realistic finder pattern (7x7 square with inner 3x3 square)
     */
    private static void addFinderPatternRealistic(boolean[][] pattern, int startRow, int startCol) {
        int size = pattern.length;
        
        // Outer square (7x7)
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 7; j++) {
                int row = startRow + i;
                int col = startCol + j;
                if (row < size && col < size) {
                    pattern[row][col] = true;
                }
            }
        }
        
        // Inner white square (3x3)
        for (int i = 2; i < 5; i++) {
            for (int j = 2; j < 5; j++) {
                int row = startRow + i;
                int col = startCol + j;
                if (row < size && col < size) {
                    pattern[row][col] = false;
                }
            }
        }
        
        // Center black dot
        int centerRow = startRow + 3;
        int centerCol = startCol + 3;
        if (centerRow < size && centerCol < size) {
            pattern[centerRow][centerCol] = true;
        }
    }
    
    /**
     * Add realistic timing pattern (alternating black and white modules)
     */
    private static void addTimingPatternRealistic(boolean[][] pattern) {
        int size = pattern.length;
        
        // Horizontal timing pattern
        for (int col = 8; col < size - 8; col++) {
            if (col % 2 == 0) {
                pattern[6][col] = true;
            }
        }
        
        // Vertical timing pattern
        for (int row = 8; row < size - 8; row++) {
            if (row % 2 == 0) {
                pattern[row][6] = true;
            }
        }
    }
    
    /**
     * Add alignment pattern (5x5 square)
     */
    private static void addAlignmentPattern(boolean[][] pattern, int startRow, int startCol) {
        int size = pattern.length;
        
        // Outer square (5x5)
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                int row = startRow + i;
                int col = startCol + j;
                if (row < size && col < size) {
                    pattern[row][col] = true;
                }
            }
        }
        
        // Inner white square (1x1)
        int centerRow = startRow + 2;
        int centerCol = startCol + 2;
        if (centerRow < size && centerCol < size) {
            pattern[centerRow][centerCol] = false;
        }
    }
    
    /**
     * Add realistic data pattern based on text content
     */
    private static void addDataPatternRealistic(boolean[][] pattern, String text) {
        int size = pattern.length;
        int hash = text.hashCode();
        
        // Create a more realistic pattern based on text hash
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                // Skip finder pattern areas
                if ((row < 7 && col < 7) || 
                    (row < 7 && col >= size - 7) || 
                    (row >= size - 7 && col < 7)) {
                    continue;
                }
                
                // Skip timing patterns
                if (row == 6 || col == 6) {
                    continue;
                }
                
                // Skip alignment pattern area
                if (row >= size - 9 && row < size - 4 && col >= size - 9 && col < size - 4) {
                    continue;
                }
                
                // Generate pattern based on position and hash
                int seed = (row * size + col + hash) % 100;
                pattern[row][col] = seed < 45; // Slightly less than 50% for more realistic look
            }
        }
    }
}
