package com.scheme.builtins;

import com.scheme.environment.Environment;
import com.scheme.evaluator.Evaluator;
import com.scheme.types.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * I/O procedures: print display newline error load file->string
 */
public class IOBuiltins {

    private static Environment globalEnv;

    public static void register(Environment env) {
        globalEnv = env;

        env.define("print", new ProcedureValue.BuiltIn("print", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            for (Value v : arr) {
                if (v instanceof StringValue sv) {
                    System.out.print(sv.value());
                } else {
                    System.out.print(v);
                }
            }
            return NilValue.INSTANCE;
        }));

        env.define("display", new ProcedureValue.BuiltIn("display", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1) throw new Evaluator.EvalException("display: expects 1 argument");
            Value v = arr[0];
            if (v instanceof StringValue sv) {
                System.out.print(sv.value());
            } else {
                System.out.print(v);
            }
            return NilValue.INSTANCE;
        }));

        env.define("newline", new ProcedureValue.BuiltIn("newline", args -> {
            System.out.println();
            return NilValue.INSTANCE;
        }));

        env.define("error", new ProcedureValue.BuiltIn("error", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            StringBuilder sb = new StringBuilder("Error");
            for (Value v : arr) {
                sb.append(" ").append(v);
            }
            throw new Evaluator.EvalException(sb.toString());
        }));

        env.define("load", new ProcedureValue.BuiltIn("load", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1 || !(arr[0] instanceof StringValue sv)) {
                throw new Evaluator.EvalException("load: expects a filename string");
            }
            try {
                String content = Files.readString(Path.of(sv.value()));
                Evaluator eval = new Evaluator();
                return eval.evaluateSource(content, globalEnv);
            } catch (IOException e) {
                throw new Evaluator.EvalException("load: cannot open file: " + sv.value());
            }
        }));

        env.define("file->string", new ProcedureValue.BuiltIn("file->string", args -> {
            Value[] arr = ArithmeticBuiltins.toArray(args);
            if (arr.length != 1 || !(arr[0] instanceof StringValue sv)) {
                throw new Evaluator.EvalException("file->string: expects a filename string");
            }
            try {
                return new StringValue(Files.readString(Path.of(sv.value())));
            } catch (IOException e) {
                throw new Evaluator.EvalException("file->string: cannot open file: " + sv.value());
            }
        }));
    }
}
