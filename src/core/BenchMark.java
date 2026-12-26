package core;

import java.util.Arrays;
import java.util.Locale;

/** Benchmarks the four range-sum structures on repeatable query/update workloads. */
public final class BenchMark {
    private static final int[] DATASET_SIZES = {1_000, 10_000, 100_000};
    private static final Workload[] WORKLOADS = {
            new Workload("query-heavy", 90),
            new Workload("balanced", 50),
            new Workload("update-heavy", 10)
    };
    private static final int DEFAULT_OPERATION_COUNT = 1_000;

    private BenchMark() {
    }

    public static void main(String[] args) {
        int operationCount = parseOperationCount(args);
        System.out.print(runBenchmark(operationCount));
    }

    public static String runBenchmark(int operationCount) {
        if (operationCount < 1) {
            throw new IllegalArgumentException("Operation count must be positive.");
        }

        StringBuilder output = new StringBuilder(8_192);
        output.append("size,workload,structure,operation,count,avg_ns,p95_ns,avg_work")
                .append(System.lineSeparator());

        for (int size : DATASET_SIZES) {
            long[] initialValues = SalesDataGenerator.generateSales(size, 20261223L + size);
            for (Workload workload : WORKLOADS) {
                SalesDataGenerator.Operation[] operations =
                        SalesDataGenerator.generateWorkload(
                                size, operationCount, workload.queryPercent, 20261224L + size);
                runWorkload(size, workload, initialValues, operations, output);
            }
        }
        return output.toString();
    }

    private static void runWorkload(
            int size,
            Workload workload,
            long[] initialValues,
            SalesDataGenerator.Operation[] operations,
            StringBuilder output) {
        RangeSumAPI[] structures = {
                new BruteForceArray(initialValues),
                new PrefixSumArray(initialValues),
                new FenwickTree(initialValues),
                new SegmentTree(initialValues)
        };
        long[] expectedQuerySums = new long[operations.length];
        long[] expectedValues = initialValues.clone();
        for (int i = 0; i < operations.length; i++) {
            SalesDataGenerator.Operation operation = operations[i];
            if (operation.isQuery()) {
                expectedQuerySums[i] = referenceRangeSum(
                        expectedValues,
                        operation.getLeftInclusive(),
                        operation.getRightInclusive());
            } else {
                expectedValues[operation.getIndex()] = operation.getNewValue();
            }
        }

        for (RangeSumAPI structure : structures) {
            long[] queryTimes = new long[operations.length];
            long[] updateTimes = new long[operations.length];
            long queryWork = 0;
            long updateWork = 0;
            int queryCount = 0;
            int updateCount = 0;

            for (int i = 0; i < operations.length; i++) {
                SalesDataGenerator.Operation operation = operations[i];
                if (operation.isQuery()) {
                    long started = System.nanoTime();
                    long actual = structure.rangeSum(
                            operation.getLeftInclusive(), operation.getRightInclusive());
                    long elapsed = System.nanoTime() - started;
                    queryTimes[queryCount++] = elapsed;
                    queryWork += structure.getLastOperationWork();

                    if (actual != expectedQuerySums[i]) {
                        throw new AssertionError(structure.getClass().getSimpleName()
                                + " returned an incorrect range sum.");
                    }
                } else {
                    long started = System.nanoTime();
                    structure.update(operation.getIndex(), operation.getNewValue());
                    long elapsed = System.nanoTime() - started;
                    updateTimes[updateCount++] = elapsed;
                    updateWork += structure.getLastOperationWork();
                }
            }

            appendMetrics(output, size, workload.name, structure, "query",
                    queryTimes, queryCount, queryWork);
            appendMetrics(output, size, workload.name, structure, "update",
                    updateTimes, updateCount, updateWork);
            verifyFinalValues(structure, expectedValues);
        }
    }

    private static long referenceRangeSum(long[] values, int left, int right) {
        long sum = 0;
        for (int i = left; i <= right; i++) {
            sum = Math.addExact(sum, values[i]);
        }
        return sum;
    }

    private static void verifyFinalValues(RangeSumAPI structure, long[] expectedValues) {
        if (structure.size() != expectedValues.length) {
            throw new AssertionError("Structure size changed during the benchmark.");
        }
        for (int i = 0; i < expectedValues.length; i++) {
            if (structure.getValue(i) != expectedValues[i]) {
                throw new AssertionError(structure.getClass().getSimpleName()
                        + " has an incorrect final value at index " + i + ".");
            }
        }
    }

    private static void appendMetrics(
            StringBuilder output,
            int size,
            String workload,
            RangeSumAPI structure,
            String operation,
            long[] durations,
            int count,
            long totalWork) {
        if (count == 0) {
            return;
        }
        Arrays.sort(durations, 0, count);
        long totalTime = 0;
        for (int i = 0; i < count; i++) {
            totalTime += durations[i];
        }
        int p95Index = (int) Math.ceil(count * 0.95) - 1;
        double averageTime = (double) totalTime / count;
        double averageWork = (double) totalWork / count;

        output.append(String.format(Locale.ROOT, "%d,%s,%s,%s,%d,%.2f,%d,%.2f%n",
                size,
                workload,
                structure.getClass().getSimpleName(),
                operation,
                count,
                averageTime,
                durations[p95Index],
                averageWork));
    }

    private static int parseOperationCount(String[] args) {
        if (args.length == 0) {
            return DEFAULT_OPERATION_COUNT;
        }
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: BenchMark [operation-count]");
        }
        int operationCount = Integer.parseInt(args[0]);
        if (operationCount < 1) {
            throw new IllegalArgumentException("Operation count must be positive.");
        }
        return operationCount;
    }

    private static final class Workload {
        private final String name;
        private final int queryPercent;

        private Workload(String name, int queryPercent) {
            this.name = name;
            this.queryPercent = queryPercent;
        }
    }
}
