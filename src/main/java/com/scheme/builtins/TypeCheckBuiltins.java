package com.scheme.builtins;

import com.scheme.types.*;

/**
 * Type predicate procedures: number? symbol? boolean? string? pair? null? list? procedure?
 */
public class TypeCheckBuiltins {

    public static void register(com.scheme.environment.Environment env) {
        env.define("number?", wrap(v -> v instanceof IntegerValue || v instanceof FloatValue));
        env.define("symbol?", wrap(v -> v instanceof SymbolValue));
        env.define("boolean?", wrap(v -> v instanceof BooleanValue));
        env.define("string?", wrap(v -> v instanceof StringValue));
        env.define("pair?", wrap(v -> v instanceof PairValue));
        env.define("null?", wrap(v -> v instanceof NilValue));
        env.define("list?", wrap(TypeCheckBuiltins::isList));
        env.define("procedure?", wrap(v -> v instanceof ProcedureValue));
        env.define("integer?", wrap(v -> v instanceof IntegerValue));
        env.define("float?", wrap(v -> v instanceof FloatValue));
        env.define("zero?", wrap(v -> {
            if (v instanceof IntegerValue iv) return iv.value() == 0;
            if (v instanceof FloatValue fv) return fv.value() == 0.0;
            return false;
        }));
    }

    private static boolean isList(Value v) {
        Value current = v;
        while (current instanceof PairValue p) {
            current = p.cdr();
        }
        return current instanceof NilValue;
    }

    private static ProcedureValue.BuiltIn wrap(java.util.function.Predicate<Value> pred) {
        return new ProcedureValue.BuiltIn("type-check", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1) throw new RuntimeException("type predicate expects 1 argument");
            return BooleanValue.of(pred.test(arr[0]));
        });
    }
}
