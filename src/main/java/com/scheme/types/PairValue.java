package com.scheme.types;

/**
 * Cons cell / pair. Mutable to support set-car! and set-cdr!.
 */
public final class PairValue implements Value {
    private Value car;
    private Value cdr;

    public PairValue(Value car, Value cdr) {
        this.car = car;
        this.cdr = cdr;
    }

    public Value car() { return car; }
    public Value cdr() { return cdr; }

    public void setCar(Value car) { this.car = car; }
    public void setCdr(Value cdr) { this.cdr = cdr; }

    /**
     * Build a proper list from an array of values.
     */
    public static Value list(Value... values) {
        Value result = NilValue.INSTANCE;
        for (int i = values.length - 1; i >= 0; i--) {
            result = new PairValue(values[i], result);
        }
        return result;
    }

    public int length() {
        int count = 0;
        Value current = this;
        while (current instanceof PairValue p) {
            count++;
            current = p.cdr();
        }
        if (!(current instanceof NilValue)) {
            return -1; // improper list
        }
        return count;
    }

    /**
     * Convert a Pair-based list to a Java array.
     */
    public Value[] toArray() {
        int len = length();
        if (len < 0) {
            throw new RuntimeException("Cannot convert improper list to array");
        }
        Value[] arr = new Value[len];
        Value current = this;
        for (int i = 0; i < len; i++) {
            PairValue p = (PairValue) current;
            arr[i] = p.car();
            current = p.cdr();
        }
        return arr;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("(");
        Value current = this;
        boolean first = true;
        while (current instanceof PairValue p) {
            if (!first) sb.append(" ");
            sb.append(p.car());
            first = false;
            current = p.cdr();
        }
        if (!(current instanceof NilValue)) {
            sb.append(" . ").append(current);
        }
        sb.append(")");
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PairValue other)) return false;
        return car.equals(other.car) && cdr.equals(other.cdr);
    }

    @Override
    public int hashCode() {
        return car.hashCode() * 31 + cdr.hashCode();
    }
}
