package core;

public interface RangeSumAPI {
    int size();
    long getValue(int index);
    void update(int index, long newValue);
    long rangeSum(int leftInclusive, int rightInclusive);
    long getLastOperationWork();
}
