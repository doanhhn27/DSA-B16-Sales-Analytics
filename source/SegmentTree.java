
public final class SegmentTree implements RangeSumAPI {
    private final long[] values;
    private final long[] sumTree;
    private final long[] maxTree;
    private long lastOperationWork;

    public SegmentTree(long[] initialValues) {
        values = RangeSumSupport.copyValues(initialValues);
        if (values.length == 0) {
            sumTree = new long[0];
            maxTree = new long[0];
        } else {
            sumTree = new long[values.length * 4];
            maxTree = new long[values.length * 4];
            build(1, 0, values.length - 1);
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
        validateUpdatedSums(1, 0, values.length - 1, index, newValue);
        lastOperationWork = 0;
        updateNode(1, 0, values.length - 1, index, newValue);
        values[index] = newValue;
    }

    @Override
    public long rangeSum(int leftInclusive, int rightInclusive) {
        RangeSumSupport.checkRange(leftInclusive, rightInclusive, values.length);
        lastOperationWork = 0;
        return querySum(1, 0, values.length - 1, leftInclusive, rightInclusive);
    }

    public long rangeMax(int leftInclusive, int rightInclusive) {
        RangeSumSupport.checkRange(leftInclusive, rightInclusive, values.length);
        lastOperationWork = 0;
        return queryMax(1, 0, values.length - 1, leftInclusive, rightInclusive);
    }

    private void build(int node, int start, int end) {
        if (start == end) {
            sumTree[node] = values[start];
            maxTree[node] = values[start];
            return;
        }

        int middle = start + (end - start) / 2;
        build(node * 2, start, middle);
        build(node * 2 + 1, middle + 1, end);
        sumTree[node] = Math.addExact(sumTree[node * 2], sumTree[node * 2 + 1]);
        maxTree[node] = Math.max(maxTree[node * 2], maxTree[node * 2 + 1]);
    }

    private void updateNode(int node, int start, int end, int index, long newValue) {
        lastOperationWork++;
        if (start == end) {
            sumTree[node] = newValue;
            maxTree[node] = newValue;
            return;
        }

        int middle = start + (end - start) / 2;
        if (index <= middle) {
            updateNode(node * 2, start, middle, index, newValue);
        } else {
            updateNode(node * 2 + 1, middle + 1, end, index, newValue);
        }
        sumTree[node] = Math.addExact(sumTree[node * 2], sumTree[node * 2 + 1]);
        maxTree[node] = Math.max(maxTree[node * 2], maxTree[node * 2 + 1]);
    }

    private long querySum(int node, int start, int end, int left, int right) {
        lastOperationWork++;
        if (right < start || end < left) {
            return 0;
        }
        if (left <= start && end <= right) {
            return sumTree[node];
        }

        int middle = start + (end - start) / 2;
        return Math.addExact(
                querySum(node * 2, start, middle, left, right),
                querySum(node * 2 + 1, middle + 1, end, left, right));
    }

    private long queryMax(int node, int start, int end, int left, int right) {
        lastOperationWork++;
        if (right < start || end < left) {
            return Long.MIN_VALUE;
        }
        if (left <= start && end <= right) {
            return maxTree[node];
        }

        int middle = start + (end - start) / 2;
        return Math.max(
                queryMax(node * 2, start, middle, left, right),
                queryMax(node * 2 + 1, middle + 1, end, left, right));
    }

    @Override
    public long getLastOperationWork() {
        return lastOperationWork;
    }

    private long validateUpdatedSums(int node, int start, int end, int index, long newValue) {
        if (start == end) {
            return newValue;
        }

        int middle = start + (end - start) / 2;
        long updatedChildSum;
        long unchangedChildSum;
        if (index <= middle) {
            updatedChildSum = validateUpdatedSums(node * 2, start, middle, index, newValue);
            unchangedChildSum = sumTree[node * 2 + 1];
        } else {
            updatedChildSum =
                    validateUpdatedSums(node * 2 + 1, middle + 1, end, index, newValue);
            unchangedChildSum = sumTree[node * 2];
        }
        return Math.addExact(updatedChildSum, unchangedChildSum);
    }
}
