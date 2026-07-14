package com.scheme.types;

public record IntegerValue(long value) implements Value {
    @Override
    public String toString() {
        return Long.toString(value);
    }
}
