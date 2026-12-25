
public final class BruteForceArray implements RangeSumAPI {
    private final long[] values;
    private long lastOperationWork;

    public BruteForceArray(long[] initialValues) {
        values = RangeSumSupport.copyValues(initialValues);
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
        values[index] = newValue;
        lastOperationWork = 1;
    }

    @Override
    public long rangeSum(int leftInclusive, int rightInclusive) {
        RangeSumSupport.checkRange(leftInclusive, rightInclusive, values.length);
        long sum = 0;
        lastOperationWork = 0;
        for (int i = leftInclusive; i <= rightInclusive; i++) {
            sum = Math.addExact(sum, values[i]);
            lastOperationWork++;
        }
        return sum;
    }

    @Override
    public long getLastOperationWork() {
        return lastOperationWork;
    }
}
