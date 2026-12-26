package core;

import java.util.Random;

public final class SalesDataGenerator {
    private static final long MAX_DAILY_SALES = 10_000L;

    private SalesDataGenerator() {
    }

    public static long[] demoSales() {
        return new long[] {5, 2, 7, 3, 4};
    }

    public static long[] generateSales(int size, long seed) {
        if (size < 1) {
            throw new IllegalArgumentException("Dataset size must be positive.");
        }

        Random random = new Random(seed);
        long[] sales = new long[size];
        for (int i = 0; i < sales.length; i++) {
            sales[i] = random.nextInt((int) MAX_DAILY_SALES + 1);
        }
        return sales;
    }

    public static Operation[] generateWorkload(
            int size, int operationCount, int queryPercent, long seed) {
        if (size < 1) {
            throw new IllegalArgumentException("Dataset size must be positive.");
        }
        if (operationCount < 1) {
            throw new IllegalArgumentException("Operation count must be positive.");
        }
        if (queryPercent < 0 || queryPercent > 100) {
            throw new IllegalArgumentException("Query percentage must be between 0 and 100.");
        }

        Random random = new Random(seed);
        Operation[] operations = new Operation[operationCount];
        for (int i = 0; i < operations.length; i++) {
            if (random.nextInt(100) < queryPercent) {
                int left = random.nextInt(size);
                int right = left + random.nextInt(size - left);
                operations[i] = Operation.query(left, right);
            } else {
                operations[i] = Operation.update(
                        random.nextInt(size), random.nextInt((int) MAX_DAILY_SALES + 1));
            }
        }
        return operations;
    }

    public static final class Operation {
        private final boolean query;
        private final int index;
        private final int leftInclusive;
        private final int rightInclusive;
        private final long newValue;

        private Operation(
                boolean query, int index, int leftInclusive, int rightInclusive, long newValue) {
            this.query = query;
            this.index = index;
            this.leftInclusive = leftInclusive;
            this.rightInclusive = rightInclusive;
            this.newValue = newValue;
        }

        private static Operation query(int leftInclusive, int rightInclusive) {
            return new Operation(true, -1, leftInclusive, rightInclusive, 0);
        }

        private static Operation update(int index, long newValue) {
            return new Operation(false, index, -1, -1, newValue);
        }

        public boolean isQuery() {
            return query;
        }

        public int getIndex() {
            return index;
        }

        public int getLeftInclusive() {
            return leftInclusive;
        }

        public int getRightInclusive() {
            return rightInclusive;
        }

        public long getNewValue() {
            return newValue;
        }
    }
}
