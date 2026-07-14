package com.scheme.types;

/**
 * Top-level sealed interface for all Scheme values.
 */
public sealed interface Value
        permits IntegerValue, FloatValue, BooleanValue, SymbolValue,
                StringValue, PairValue, NilValue, ProcedureValue {

    /**
     * Scheme truthiness: only #f is false; everything else is true.
     */
    default boolean isTruthy() {
        return true;
    }
}
