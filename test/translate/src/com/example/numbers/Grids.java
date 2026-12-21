package com.example.numbers;

/** Arrays of several dimensions made at once (multianewarray), as a machine's grid of the chunks around it is. */
public final class Grids {
    private Grids() {}

    /** A grid made whole, some of its cells set, read row by row: each row is an array of its own. */
    public static String grid(int rows, int columns) {
        boolean[][] grid = new boolean[rows][columns];
        for (int r = 0; r < rows; r++) for (int c = r; c < columns; c += r + 2) grid[r][c] = true;
        StringBuilder b = new StringBuilder().append(grid.length);
        for (boolean[] row : grid) {
            b.append(' ').append(row.length).append(':');
            for (boolean cell : row) b.append(cell ? '#' : '.');
        }
        return b.toString();
    }

    /** Three dimensions of longs, zero when made: how many cells, and their sum once each is added to. */
    public static String cube(int a, int b, int c) {
        long[][][] cube = new long[a][b][c];
        long sum = 0;
        int cells = 0;
        for (long[][] plane : cube) for (long[] line : plane) for (int i = 0; i < line.length; i++) {
            line[i] += ++cells * 1_000_000_007L;
            sum += line[i];
        }
        return cube.length + " " + cells + " " + sum;
    }

    /** Fewer counts than dimensions: what is below the last one made is null. */
    public static String partly(int a, int b) {
        String[][][] made = new String[a][b][];
        StringBuilder s = new StringBuilder().append(made.length);
        for (String[][] row : made) {
            s.append(' ').append(row.length).append(':');
            for (String[] cell : row) s.append(cell == null ? 'n' : 'm');
        }
        return s.toString();
    }

    /** What each dimension is: its class's name, and its type as instanceof, a cast and a store ask it. */
    public static String types() {
        Object o = new String[2][3];
        Object[] rows = (Object[]) o;
        rows[1] = new String[] {"put"};
        String stored;
        try {
            rows[0] = new Integer[1];
            stored = "stored";
        } catch (ArrayStoreException e) {
            stored = e.toString();
        }
        return o.getClass().getName() + " " + rows[0].getClass().getName() + " " + (o instanceof String[][]) + " " + (o instanceof Object[][])
            + " " + (o instanceof String[]) + " " + (rows[0] instanceof String[]) + " " + ((String[][]) o)[1][0] + " " + ((String[][]) o)[0][2]
            + " " + stored;
    }
}
