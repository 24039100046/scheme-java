package com.scheme.builtins;

import com.scheme.evaluator.Evaluator;
import com.scheme.types.*;

import static com.scheme.builtins.ArithmeticBuiltins.toArray;
import static com.scheme.builtins.ArithmeticBuiltins.toDouble;

/**
 * Comparison operators: = &lt; &gt; &lt;= &gt;=
 */
public class ComparisonBuiltins {

    public static void register(com.scheme.environment.Environment env) {
        env.define("=", new ProcedureValue.BuiltIn("=", args -> {
            Value[] arr = toArray(args);
            if (arr.length < 2) throw new Evaluator.EvalException("=: needs at least 2 arguments");
            double first = toDouble(arr[0], "=");
            for (int i = 1; i < arr.length; i++) {
                if (toDouble(arr[i], "=") != first) return BooleanValue.of(false);
            }
            return BooleanValue.of(true);
        }));

        env.define("<", new ProcedureValue.BuiltIn("<", args -> {
            Value[] arr = toArray(args);
            if (arr.length < 2) throw new Evaluator.EvalException("<: needs at least 2 arguments");
            for (int i = 0; i < arr.length - 1; i++) {
                if (!(toDouble(arr[i], "<") < toDouble(arr[i + 1], "<")))
                    return BooleanValue.of(false);
            }
            return BooleanValue.of(true);
        }));

        env.define(">", new ProcedureValue.BuiltIn(">", args -> {
            Value[] arr = toArray(args);
            if (arr.length < 2) throw new Evaluator.EvalException(">: needs at least 2 arguments");
            for (int i = 0; i < arr.length - 1; i++) {
                if (!(toDouble(arr[i], ">") > toDouble(arr[i + 1], ">")))
                    return BooleanValue.of(false);
            }
            return BooleanValue.of(true);
        }));

        env.define("<=", new ProcedureValue.BuiltIn("<=", args -> {
            Value[] arr = toArray(args);
            if (arr.length < 2) throw new Evaluator.EvalException("<=: needs at least 2 arguments");
            for (int i = 0; i < arr.length - 1; i++) {
                if (!(toDouble(arr[i], "<=") <= toDouble(arr[i + 1], "<=")))
                    return BooleanValue.of(false);
            }
            return BooleanValue.of(true);
        }));

        env.define(">=", new ProcedureValue.BuiltIn(">=", args -> {
            Value[] arr = toArray(args);
            if (arr.length < 2) throw new Evaluator.EvalException(">=: needs at least 2 arguments");
            for (int i = 0; i < arr.length - 1; i++) {
                if (!(toDouble(arr[i], ">=") >= toDouble(arr[i + 1], ">=")))
                    return BooleanValue.of(false);
            }
            return BooleanValue.of(true);
        }));
    }
}
