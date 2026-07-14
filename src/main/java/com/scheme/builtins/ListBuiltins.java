package com.scheme.builtins;

import com.scheme.evaluator.Evaluator;
import com.scheme.types.*;

/**
 * List operations: cons car cdr list append length set-car! set-cdr!
 */
public class ListBuiltins {

    public static void register(com.scheme.environment.Environment env) {
        env.define("cons", new ProcedureValue.BuiltIn("cons", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("cons: expects 2 arguments");
            return new PairValue(arr[0], arr[1]);
        }));

        env.define("car", new ProcedureValue.BuiltIn("car", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1) throw new Evaluator.EvalException("car: expects 1 argument");
            if (!(arr[0] instanceof PairValue p)) throw new Evaluator.EvalException("car: expected pair");
            return p.car();
        }));

        env.define("cdr", new ProcedureValue.BuiltIn("cdr", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1) throw new Evaluator.EvalException("cdr: expects 1 argument");
            if (!(arr[0] instanceof PairValue p)) throw new Evaluator.EvalException("cdr: expected pair");
            return p.cdr();
        }));

        env.define("list", new ProcedureValue.BuiltIn("list", args -> {
            return args; // args is already a proper list of evaluated arguments
        }));

        env.define("append", new ProcedureValue.BuiltIn("append", args -> {
            if (args instanceof NilValue) return NilValue.INSTANCE;
            Value[] lists = ArithmeticBuiltins.toArray(args);
            Value result = NilValue.INSTANCE;
            for (int i = lists.length - 1; i >= 0; i--) {
                result = appendTwo(lists[i], result);
            }
            return result;
        }));

        env.define("length", new ProcedureValue.BuiltIn("length", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1) throw new Evaluator.EvalException("length: expects 1 argument");
            if (!isList(arr[0])) throw new Evaluator.EvalException("length: expected list");
            int len = 0;
            Value current = arr[0];
            while (current instanceof PairValue p) {
                len++;
                current = p.cdr();
            }
            return new IntegerValue(len);
        }));

        env.define("set-car!", new ProcedureValue.BuiltIn("set-car!", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("set-car!: expects 2 arguments");
            if (!(arr[0] instanceof PairValue p)) throw new Evaluator.EvalException("set-car!: expected pair");
            p.setCar(arr[1]);
            return NilValue.INSTANCE;
        }));

        env.define("set-cdr!", new ProcedureValue.BuiltIn("set-cdr!", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("set-cdr!: expects 2 arguments");
            if (!(arr[0] instanceof PairValue p)) throw new Evaluator.EvalException("set-cdr!: expected pair");
            p.setCdr(arr[1]);
            return NilValue.INSTANCE;
        }));
    }

    private static Value appendTwo(Value a, Value b) {
        if (a instanceof NilValue) return b;
        if (!(a instanceof PairValue ap)) {
            throw new Evaluator.EvalException("append: expected list");
        }
        Value[] elems = ap.toArray();
        Value result = b;
        for (int i = elems.length - 1; i >= 0; i--) {
            result = new PairValue(elems[i], result);
        }
        return result;
    }

    private static boolean isList(Value v) {
        Value current = v;
        while (current instanceof PairValue p) {
            current = p.cdr();
        }
        return current instanceof NilValue;
    }
}
