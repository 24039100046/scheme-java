package com.scheme.types;

public record FloatValue(double value) implements Value {
    @Override
    public String toString() {
        if (value == (long) value) {
            return String.format("%.1f", value);
        }
        return Double.toString(value);
    }
}
