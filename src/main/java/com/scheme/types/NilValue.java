package com.scheme.types;

/**
 * The empty list — singleton.
 */
public final class NilValue implements Value {
    public static final NilValue INSTANCE = new NilValue();

    private NilValue() {}

    @Override
    public String toString() {
        return "()";
    }
}
