package by.it.group510901.derebchinskii.lesson12;

record MapRange(Integer low, boolean includeLow, Integer high, boolean includeHigh, boolean descending) {
    static final MapRange ALL = new MapRange(null, false, null, false, false);

    MapRange {
        if (low != null && high != null && low > high) throw new IllegalArgumentException("Reversed range");
    }

    boolean allows(int key) {
        return (low == null || key > low || includeLow && key == low)
                && (high == null || key < high || includeHigh && key == high);
    }

    void checkEndpoint(int key, boolean inclusive) {
        if (inclusive ? !allows(key) : (low != null && key < low) || (high != null && key > high)) {
            throw new IllegalArgumentException("Endpoint outside map range");
        }
    }
}
