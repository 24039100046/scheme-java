package com.scheme.builtins;

import com.scheme.evaluator.Evaluator;
import com.scheme.types.*;

/**
 * Math functions: sin cos tan sqrt log exp asin acos atan
 */
public class MathBuiltins {

    public static void register(com.scheme.environment.Environment env) {
        env.define("sin", math1("sin", Math::sin));
        env.define("cos", math1("cos", Math::cos));
        env.define("tan", math1("tan", Math::tan));
        env.define("asin", math1("asin", Math::asin));
        env.define("acos", math1("acos", Math::acos));
        env.define("atan", math1("atan", Math::atan));
        env.define("sqrt", math1("sqrt", Math::sqrt));
        env.define("log", math1("log", Math::log));
        env.define("exp", math1("exp", Math::exp));
        env.define("floor", math1("floor", Math::floor));
        env.define("ceiling", math1("ceiling", Math::ceil));
        env.define("round", math1("round", v -> (double) Math.round(v)));
    }

    private static ProcedureValue.BuiltIn math1(String name, java.util.function.DoubleUnaryOperator op) {
        return new ProcedureValue.BuiltIn(name, args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1) throw new Evaluator.EvalException(name + ": expects 1 argument");
            double x = ArithmeticBuiltins.toDouble(arr[0], name);
            double result = op.applyAsDouble(x);
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new Evaluator.EvalException(name + ": invalid result");
            }
            return new FloatValue(result);
        });
    }
}
