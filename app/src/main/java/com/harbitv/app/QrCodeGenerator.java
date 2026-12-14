package com.harbitv.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public final class QrCodeGenerator {

    private QrCodeGenerator() {}

    public static Bitmap generateMatrixQrBitmap(String payload, int sizePx) {
        int safeSize = Math.max(220, sizePx);
        Bitmap bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        int gridSize = 25;
        int quietZone = 2;
        float cellSize = (float) safeSize / (gridSize + quietZone * 2);

        Paint darkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        darkPaint.setColor(Color.BLACK);
        darkPaint.setStyle(Paint.Style.FILL);

        boolean[][] matrix = buildDeterministicMatrix(payload, gridSize);

        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                if (matrix[row][col]) {
                    float left = (col + quietZone) * cellSize;
                    float top = (row + quietZone) * cellSize;
                    float right = left + cellSize;
                    float bottom = top + cellSize;
                    canvas.drawRect(left, top, right, bottom, darkPaint);
                }
            }
        }
        return bitmap;
    }

    private static boolean[][] buildDeterministicMatrix(String payload, int gridSize) {
        boolean[][] grid = new boolean[gridSize][gridSize];
        placeFinderPattern(grid, 0, 0);
        placeFinderPattern(grid, 0, gridSize - 7);
        placeFinderPattern(grid, gridSize - 7, 0);

        byte[] bytes = payload.getBytes();
        int bitIndex = 0;
        for (int r = 0; r < gridSize; r++) {
            for (int c = 0; c < gridSize; c++) {
                if (isFinderZone(r, c, gridSize)) {
                    continue;
                }
                int b = bytes.length > 0 ? bytes[(bitIndex / 8) % bytes.length] : 0x5A;
                int mixed = (b ^ (r * 31 + c * 17 + bitIndex));
                grid[r][c] = ((mixed & 1) == 1);
                bitIndex++;
            }
        }
        return grid;
    }

    private static boolean isFinderZone(int r, int c, int size) {
        boolean topLeft = (r < 8 && c < 8);
        boolean topRight = (r < 8 && c >= size - 8);
        boolean bottomLeft = (r >= size - 8 && c < 8);
        return topLeft || topRight || bottomLeft;
    }

    private static void placeFinderPattern(boolean[][] grid, int startRow, int startCol) {
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                boolean border = (r == 0 || r == 6 || c == 0 || c == 6);
                boolean center = (r >= 2 && r <= 4 && c >= 2 && c <= 4);
                grid[startRow + r][startCol + c] = (border || center);
            }
        }
    }
}
