package com.scheme.builtins;

import com.scheme.environment.Environment;
import com.scheme.evaluator.Evaluator;
import com.scheme.types.*;

/**
 * Higher-order functions: map filter reduce
 */
public class HigherOrderBuiltins {

    public static void register(Environment env) {
        env.define("map", new ProcedureValue.BuiltIn("map", args -> {
            Value[] arr = toArray(args);
            if (arr.length < 2) throw new Evaluator.EvalException("map: expects at least 2 arguments");

            Value procVal = arr[0];
            if (!(procVal instanceof ProcedureValue proc)) {
                throw new Evaluator.EvalException("map: first argument must be a procedure");
            }

            // Collect input lists
            java.util.List<Value[]> inputLists = new java.util.ArrayList<>();
            for (int i = 1; i < arr.length; i++) {
                if (!(arr[i] instanceof PairValue) && !(arr[i] instanceof NilValue)) {
                    throw new Evaluator.EvalException("map: argument " + (i + 1) + " must be a list");
                }
                inputLists.add(arr[i] instanceof PairValue ? ((PairValue) arr[i]).toArray() : new Value[0]);
            }

            // Find min length
            int minLen = inputLists.isEmpty() ? 0 :
                    inputLists.stream().mapToInt(l -> l.length).min().orElse(0);

            // Apply proc to each tuple
            Value result = NilValue.INSTANCE;
            Evaluator eval = new Evaluator();
            for (int i = minLen - 1; i >= 0; i--) {
                // Build argument list for proc
                Value argList = NilValue.INSTANCE;
                for (int j = inputLists.size() - 1; j >= 0; j--) {
                    argList = new PairValue(inputLists.get(j)[i], argList);
                }
                Value applied = eval.apply(proc, argList, env);
                result = new PairValue(applied, result);
            }
            return result;
        }));

        env.define("filter", new ProcedureValue.BuiltIn("filter", args -> {
            Value[] arr = toArray(args);
            if (arr.length != 2) throw new Evaluator.EvalException("filter: expects 2 arguments");

            if (!(arr[0] instanceof ProcedureValue proc)) {
                throw new Evaluator.EvalException("filter: first argument must be a procedure");
            }
            if (!(arr[1] instanceof PairValue list) && !(arr[1] instanceof NilValue)) {
                throw new Evaluator.EvalException("filter: second argument must be a list");
            }

            Value[] elems = arr[1] instanceof PairValue ? ((PairValue) arr[1]).toArray() : new Value[0];
            Evaluator eval = new Evaluator();

            Value result = NilValue.INSTANCE;
            for (int i = elems.length - 1; i >= 0; i--) {
                Value testArgs = new PairValue(elems[i], NilValue.INSTANCE);
                Value test = eval.apply(proc, testArgs, env);
                if (test.isTruthy()) {
                    result = new PairValue(elems[i], result);
                }
            }
            return result;
        }));

        env.define("reduce", new ProcedureValue.BuiltIn("reduce", args -> {
            Value[] arr = toArray(args);
            if (arr.length < 2 || arr.length > 3) {
                throw new Evaluator.EvalException("reduce: expects 2 or 3 arguments");
            }

            if (!(arr[0] instanceof ProcedureValue proc)) {
                throw new Evaluator.EvalException("reduce: first argument must be a procedure");
            }
            if (!(arr[1] instanceof PairValue list) && !(arr[1] instanceof NilValue)) {
                throw new Evaluator.EvalException("reduce: second argument must be a list");
            }

            Value[] elems = arr[1] instanceof PairValue ? ((PairValue) arr[1]).toArray() : new Value[0];
            Evaluator eval = new Evaluator();

            if (elems.length == 0) {
                if (arr.length == 3) return arr[2]; // initial value
                throw new Evaluator.EvalException("reduce: empty list with no initial value");
            }

            int startIdx;
            Value acc;
            if (arr.length == 3) {
                acc = arr[2];
                startIdx = 0;
            } else {
                acc = elems[0];
                startIdx = 1;
            }

            for (int i = startIdx; i < elems.length; i++) {
                Value callArgs = PairValue.list(acc, elems[i]);
                acc = eval.apply(proc, callArgs, env);
            }
            return acc;
        }));

    }

    static Value[] toArray(Value v) {
        if (v instanceof NilValue) return new Value[0];
        if (v instanceof PairValue p) return p.toArray();
        return new Value[0];
    }
}
