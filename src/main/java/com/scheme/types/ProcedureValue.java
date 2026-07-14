package com.scheme.types;

import java.util.function.Function;

/**
 * Sealed interface for callable values: built-ins, lambdas (lexical), and mu (dynamic).
 */
public sealed interface ProcedureValue extends Value
        permits ProcedureValue.BuiltIn, ProcedureValue.Lambda, ProcedureValue.Mu {

    /** Built-in procedure implemented in Java. */
    record BuiltIn(String name, Function<Value, Value> impl) implements ProcedureValue {
        public Value apply(Value args) {
            return impl.apply(args);
        }

        @Override
        public String toString() {
            return "#<builtin:" + name + ">";
        }
    }

    /** Lexically-scoped closure (lambda). */
    record Lambda(Value params, Value body, com.scheme.environment.Environment env) implements ProcedureValue {
        @Override
        public String toString() {
            return "#<procedure>";
        }
    }

    /** Dynamically-scoped procedure (mu). */
    record Mu(Value params, Value body) implements ProcedureValue {
        @Override
        public String toString() {
            return "#<procedure:mu>";
        }
    }
}
