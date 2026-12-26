package core;
import java.util.Random;

/** Runs the B16 example and randomized correctness checks for all range-sum structures. */
public final class RangeSumStructures {
    private RangeSumStructures() {
    }

    public static void main(String[] args) {
        long[] demoValues = {5, 2, 7, 3, 4};
        RangeSumAPI[] structures = {
                new BruteForceArray(demoValues),
                new PrefixSumArray(demoValues),
                new FenwickTree(demoValues),
                new SegmentTree(demoValues)
        };

        for (RangeSumAPI structure : structures) {
            long beforeUpdate = structure.rangeSum(1, 3);
            structure.update(2, 10);
            long afterUpdate = structure.rangeSum(1, 3);
            if (beforeUpdate != 12 || afterUpdate != 15) {
                throw new AssertionError("The B16 demo scenario returned an incorrect sum.");
            }
            System.out.println(structure.getClass().getSimpleName()
                    + ": sum[2..4]=" + beforeUpdate + ", after update=" + afterUpdate);
        }

        SegmentTree segmentTree = new SegmentTree(demoValues);
        if (segmentTree.rangeMax(1, 3) != 7) {
            throw new AssertionError("Segment tree range maximum is incorrect.");
        }

        verifyPrefixSumUpdateIsAtomic();
        runRandomizedCorrectnessTest(10_000, 20261222L);
        System.out.println("Randomized correctness test passed: 10,000 operations.");
    }

    private static void verifyPrefixSumUpdateIsAtomic() {
        PrefixSumArray prefixSum = new PrefixSumArray(new long[] {Long.MAX_VALUE, 0});
        try {
            prefixSum.update(1, 1);
            throw new AssertionError("An overflowing prefix-sum update should fail.");
        } catch (ArithmeticException expected) {
            if (prefixSum.getValue(1) != 0
                    || prefixSum.rangeSum(0, 1) != Long.MAX_VALUE) {
                throw new AssertionError("A failed prefix-sum update changed stored data.");
            }
        }
    }

    private static void runRandomizedCorrectnessTest(int operations, long seed) {
        Random random = new Random(seed);
        int size = 1 + random.nextInt(100);
        long[] oracleValues = new long[size];
        for (int i = 0; i < size; i++) {
            oracleValues[i] = random.nextInt(2_001) - 1_000;
        }

        RangeSumAPI[] structures = {
                new BruteForceArray(oracleValues),
                new PrefixSumArray(oracleValues),
                new FenwickTree(oracleValues),
                new SegmentTree(oracleValues)
        };

        for (int operation = 0; operation < operations; operation++) {
            if (random.nextBoolean()) {
                int index = random.nextInt(size);
                long newValue = random.nextInt(2_001) - 1_000;
                oracleValues[index] = newValue;
                for (RangeSumAPI structure : structures) {
                    structure.update(index, newValue);
                    if (structure.getLastOperationWork() <= 0) {
                        throw new AssertionError("Update work must be reported.");
                    }
                }
            } else {
                int left = random.nextInt(size);
                int right = left + random.nextInt(size - left);
                long expected = 0;
                for (int i = left; i <= right; i++) {
                    expected = Math.addExact(expected, oracleValues[i]);
                }
                for (RangeSumAPI structure : structures) {
                    long actual = structure.rangeSum(left, right);
                    if (actual != expected) {
                        throw new AssertionError(structure.getClass().getSimpleName()
                                + " mismatch for range [" + left + ", " + right + "]: expected "
                                + expected + ", got " + actual + ".");
                    }
                    if (structure.getLastOperationWork() <= 0) {
                        throw new AssertionError("Query work must be reported.");
                    }
                }
                long expectedMax = oracleValues[left];
                for (int i = left + 1; i <= right; i++) {
                    expectedMax = Math.max(expectedMax, oracleValues[i]);
                }
                long actualMax = ((SegmentTree) structures[3]).rangeMax(left, right);
                if (actualMax != expectedMax) {
                    throw new AssertionError("Segment tree range maximum is incorrect.");
                }
            }
        }
    }
}
