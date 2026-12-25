final class RangeSumSupport {
    private RangeSumSupport() {
    }

    static long[] copyValues(long[] initialValues) {
        if (initialValues == null) {
            throw new IllegalArgumentException("Initial values must not be null.");
        }
        return initialValues.clone();
    }

    static void checkIndex(int index, int size) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " is outside [0, " + (size - 1) + "].");
        }
    }

    static void checkRange(int leftInclusive, int rightInclusive, int size) {
        if (leftInclusive < 0 || rightInclusive < leftInclusive || rightInclusive >= size) {
            throw new IndexOutOfBoundsException(
                    "Invalid inclusive range [" + leftInclusive + ", " + rightInclusive
                            + "] for size " + size + ".");
        }
    }
}
