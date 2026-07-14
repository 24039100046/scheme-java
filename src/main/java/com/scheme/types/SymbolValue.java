package com.scheme.types;

/**
 * Symbol (case-insensitive; stored lowercase).
 */
public record SymbolValue(String name) implements Value {
    public SymbolValue {
        name = name.toLowerCase();
    }

    @Override
    public String toString() {
        return name;
    }
}
