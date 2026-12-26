package core;

public final class PrefixSumArray implements RangeSumAPI {
    private final long[] values;
    private final long[] prefixSums;
    private long lastOperationWork;

    public PrefixSumArray(long[] initialValues) {
        values = RangeSumSupport.copyValues(initialValues);
        prefixSums = new long[values.length + 1];
        for (int i = 0; i < values.length; i++) {
            prefixSums[i + 1] = Math.addExact(prefixSums[i], values[i]);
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

        long updatedPrefix = prefixSums[index];
        for (int i = index; i < values.length; i++) {
            updatedPrefix = Math.addExact(updatedPrefix, i == index ? newValue : values[i]);
        }

        updatedPrefix = prefixSums[index];
        for (int i = index; i < values.length; i++) {
            updatedPrefix = Math.addExact(updatedPrefix, i == index ? newValue : values[i]);
            prefixSums[i + 1] = updatedPrefix;
        }
        values[index] = newValue;
        lastOperationWork = 2L * (values.length - index);
    }

    @Override
    public long rangeSum(int leftInclusive, int rightInclusive) {
        RangeSumSupport.checkRange(leftInclusive, rightInclusive, values.length);
        lastOperationWork = 2;
        return Math.subtractExact(prefixSums[rightInclusive + 1], prefixSums[leftInclusive]);
    }

    @Override
    public long getLastOperationWork() {
        return lastOperationWork;
    }
}
