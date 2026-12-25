
public final class FenwickTree implements RangeSumAPI {
    private final long[] values;
    private final long[] tree;
    private long lastOperationWork;

    public FenwickTree(long[] initialValues) {
        values = RangeSumSupport.copyValues(initialValues);
        tree = new long[values.length + 1];

        for (int i = 1; i < tree.length; i++) {
            tree[i] = Math.addExact(tree[i], values[i - 1]);
            int parent = i + (i & -i);
            if (parent < tree.length) {
                tree[parent] = Math.addExact(tree[parent], tree[i]);
            }
        }
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public long getValue(int index) {
        RangeSumSupport.checkIndex(index, values.length);
        lastOperationWork = 1;
        return values[index];
    }

    @Override
    public void update(int index, long newValue) {
        RangeSumSupport.checkIndex(index, values.length);
        long delta = Math.subtractExact(newValue, values[index]);

        for (int i = index + 1; i < tree.length; i += i & -i) {
            Math.addExact(tree[i], delta);
        }

        lastOperationWork = 0;
        for (int i = index + 1; i < tree.length; i += i & -i) {
            tree[i] += delta;
            lastOperationWork++;
        }
        values[index] = newValue;
    }

    @Override
    public long rangeSum(int leftInclusive, int rightInclusive) {
        RangeSumSupport.checkRange(leftInclusive, rightInclusive, values.length);
        lastOperationWork = 0;
        long rightSum = prefixSum(rightInclusive + 1);
        long leftSum = prefixSum(leftInclusive);
        return Math.subtractExact(rightSum, leftSum);
    }

    private long prefixSum(int endExclusive) {
        long sum = 0;
        for (int i = endExclusive; i > 0; i -= i & -i) {
            sum = Math.addExact(sum, tree[i]);
            lastOperationWork++;
        }
        return sum;
    }

    @Override
    public long getLastOperationWork() {
        return lastOperationWork;
    }
}
