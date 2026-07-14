package com.scheme;

import com.scheme.builtins.BuiltInRegistry;
import com.scheme.environment.Environment;
import com.scheme.evaluator.Evaluator;
import com.scheme.repl.Repl;
import com.scheme.types.NilValue;
import com.scheme.types.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Main entry point for the Scheme interpreter.
 *
 * Usage:
 *   java -jar scheme.jar              -> start REPL
 *   java -jar scheme.jar script.scm   -> run a .scm file
 */
public class Main {
    public static void main(String[] args) {
        Environment globalEnv = new Environment();
        BuiltInRegistry.registerAll(globalEnv);

        if (args.length >= 1) {
            // File mode: load and execute a .scm file
            runFile(args[0], globalEnv);
        } else {
            // REPL mode
            Repl repl = new Repl(globalEnv);
            repl.run();
        }
    }

    private static void runFile(String filename, Environment globalEnv) {
        try {
            String source = Files.readString(Path.of(filename));
            Evaluator eval = new Evaluator();
            Value result = eval.evaluateSource(source, globalEnv);
            System.out.println("Executed " + filename + " successfully.");
            if (!(result instanceof NilValue)) {
                System.out.println(result);
            }
        } catch (IOException e) {
            System.err.println("Error: cannot read file: " + filename);
            System.err.println("  " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
