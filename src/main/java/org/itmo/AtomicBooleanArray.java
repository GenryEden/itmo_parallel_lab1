package org.itmo;

import java.util.concurrent.atomic.AtomicLongArray;

public class AtomicBooleanArray {
    private final int size;
    private final AtomicLongArray longArray;
    public AtomicBooleanArray(int size) {
        this.size = size;
        longArray = new AtomicLongArray((size + Long.SIZE - 1) >> 6);
    }

    public void set(int i, boolean v) {
        int arrayPos = i >> 6;
        long mask = 1L << ((long) i % Long.SIZE);
        while (true) {
            long lVal = longArray.get(arrayPos);
            if (v) {
                if (longArray.compareAndSet(arrayPos, lVal, lVal | mask)) {
                    return;
                }
            } else if (longArray.compareAndSet(arrayPos, lVal, lVal & (~mask))) {
                return;
            }
        }
    }

    public boolean get(int i) {
        int arrayPos = i >> 6;
        long mask = 1L << ((long) i % Long.SIZE);
        return (longArray.get(arrayPos) & mask) != 0L;
    }

    public boolean compareAndSet(int i, boolean expected, boolean v) {
        int arrayPos = i >> 6;
        long mask = 1L << ((long) i % Long.SIZE);
        while (true) {
            long lVal = longArray.get(arrayPos);
            boolean boolVal = (longArray.get(arrayPos) & mask) != 0L;
            if (boolVal != expected) {
                return false;
            }
            if (v) {
                if (longArray.compareAndSet(arrayPos, lVal, lVal | mask)) {
                    return true;
                }
            } else if (longArray.compareAndSet(arrayPos, lVal, lVal & (~mask))) {
                return true;
            }
        }
    }

    public int size() {
        return this.size;
    }
}
