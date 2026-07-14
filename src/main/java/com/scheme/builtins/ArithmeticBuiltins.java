package com.scheme.builtins;

import com.scheme.evaluator.Evaluator;
import com.scheme.types.*;

/**
 * Arithmetic operators: + - * / abs quotient modulo remainder expt
 */
public class ArithmeticBuiltins {

    public static void register(com.scheme.environment.Environment env) {
        env.define("+", new ProcedureValue.BuiltIn("+", args -> {
            double sumD = 0;
            long sumI = 0;
            boolean hasFloat = false;
            Value current = args;
            while (current instanceof PairValue p) {
                Value v = p.car();
                if (v instanceof FloatValue fv) {
                    sumD += fv.value();
                    hasFloat = true;
                } else if (v instanceof IntegerValue iv) {
                    if (hasFloat) sumD += iv.value();
                    else sumI += iv.value();
                } else {
                    throw new Evaluator.EvalException("+: expected number, got " + v);
                }
                current = p.cdr();
            }
            return hasFloat ? new FloatValue(sumD + sumI) : new IntegerValue(sumI);
        }));

        env.define("-", new ProcedureValue.BuiltIn("-", args -> {
            Value[] arr = toArray(args);
            if (arr.length == 0) throw new Evaluator.EvalException("-: needs at least 1 argument");
            if (arr.length == 1) {
                return negate(arr[0]);
            }
            return accumulateBinary(arr, (a, b) -> subtract(a, b));
        }));

        env.define("*", new ProcedureValue.BuiltIn("*", args -> {
            double prodD = 1;
            long prodI = 1;
            boolean hasFloat = false;
            Value current = args;
            while (current instanceof PairValue p) {
                Value v = p.car();
                if (v instanceof FloatValue fv) {
                    prodD *= fv.value();
                    hasFloat = true;
                } else if (v instanceof IntegerValue iv) {
                    if (hasFloat) prodD *= iv.value();
                    else prodI *= iv.value();
                } else {
                    throw new Evaluator.EvalException("*: expected number, got " + v);
                }
                current = p.cdr();
            }
            return hasFloat ? new FloatValue(prodD * prodI) : new IntegerValue(prodI);
        }));

        env.define("/", new ProcedureValue.BuiltIn("/", args -> {
            Value[] arr = toArray(args);
            if (arr.length == 0) throw new Evaluator.EvalException("/: needs at least 1 argument");
            if (arr.length == 1) {
                return divide(new IntegerValue(1), arr[0]);
            }
            return accumulateBinary(arr, (a, b) -> divide(a, b));
        }));

        env.define("abs", new ProcedureValue.BuiltIn("abs", args -> {
            Value[] arr = toArray(args);
            if (arr.length != 1) throw new Evaluator.EvalException("abs: expects 1 argument");
            Value v = arr[0];
            if (v instanceof IntegerValue iv) return new IntegerValue(Math.abs(iv.value()));
            if (v instanceof FloatValue fv) return new FloatValue(Math.abs(fv.value()));
            throw new Evaluator.EvalException("abs: expected number");
        }));

        env.define("quotient", new ProcedureValue.BuiltIn("quotient", args -> {
            Value[] arr = toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("quotient: expects 2 arguments");
            long a = toInt(arr[0], "quotient");
            long b = toInt(arr[1], "quotient");
            if (b == 0) throw new Evaluator.EvalException("quotient: division by zero");
            return new IntegerValue(a / b);
        }));

        env.define("modulo", new ProcedureValue.BuiltIn("modulo", args -> {
            Value[] arr = toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("modulo: expects 2 arguments");
            long a = toInt(arr[0], "modulo");
            long b = toInt(arr[1], "modulo");
            if (b == 0) throw new Evaluator.EvalException("modulo: division by zero");
            long result = a % b;
            if (result < 0 && b > 0) result += b;
            if (result > 0 && b < 0) result += b;
            return new IntegerValue(result);
        }));

        env.define("remainder", new ProcedureValue.BuiltIn("remainder", args -> {
            Value[] arr = toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("remainder: expects 2 arguments");
            long a = toInt(arr[0], "remainder");
            long b = toInt(arr[1], "remainder");
            if (b == 0) throw new Evaluator.EvalException("remainder: division by zero");
            return new IntegerValue(a % b);
        }));

        env.define("expt", new ProcedureValue.BuiltIn("expt", args -> {
            Value[] arr = toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("expt: expects 2 arguments");
            double base = toDouble(arr[0], "expt");
            double exp = toDouble(arr[1], "expt");
            return new FloatValue(Math.pow(base, exp));
        }));
    }

    static Value[] toArray(Value v) {
        if (v instanceof NilValue) return new Value[0];
        if (v instanceof PairValue p) return p.toArray();
        return new Value[0];
    }

    private static Value negate(Value v) {
        if (v instanceof IntegerValue iv) return new IntegerValue(-iv.value());
        if (v instanceof FloatValue fv) return new FloatValue(-fv.value());
        throw new Evaluator.EvalException("expected number, got " + v);
    }

    private static Value subtract(Value a, Value b) {
        if (a instanceof FloatValue || b instanceof FloatValue) {
            return new FloatValue(toDouble(a, "-") - toDouble(b, "-"));
        }
        return new IntegerValue(toInt(a, "-") - toInt(b, "-"));
    }

    private static Value divide(Value a, Value b) {
        double da = toDouble(a, "/");
        double db = toDouble(b, "/");
        if (db == 0) throw new Evaluator.EvalException("/: division by zero");
        double result = da / db;
        if (result == (long) result) return new IntegerValue((long) result);
        return new FloatValue(result);
    }

    @FunctionalInterface
    private interface BinaryOp { Value apply(Value a, Value b); }

    private static Value accumulateBinary(Value[] arr, BinaryOp op) {
        Value result = arr[0];
        for (int i = 1; i < arr.length; i++) {
            result = op.apply(result, arr[i]);
        }
        return result;
    }

    static long toInt(Value v, String op) {
        if (v instanceof IntegerValue iv) return iv.value();
        if (v instanceof FloatValue fv) return (long) fv.value();
        throw new Evaluator.EvalException(op + ": expected number, got " + v);
    }

    static double toDouble(Value v, String op) {
        if (v instanceof IntegerValue iv) return iv.value();
        if (v instanceof FloatValue fv) return fv.value();
        throw new Evaluator.EvalException(op + ": expected number, got " + v);
    }
}
