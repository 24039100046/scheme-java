package com.scheme.repl;

import com.scheme.environment.Environment;
import com.scheme.evaluator.Evaluator;
import com.scheme.types.NilValue;
import com.scheme.types.Value;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Read-Eval-Print Loop with multi-line support.
 */
public class Repl {
    private final Environment globalEnv;
    private final Evaluator evaluator;

    public Repl(Environment globalEnv) {
        this.globalEnv = globalEnv;
        this.evaluator = new Evaluator();
    }

    public void run() {
        System.out.println("Scheme Interpreter (Java 17)");
        System.out.println("Type 'exit' or Ctrl+D to quit.");
        System.out.println();

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            try {
                String expr = readExpression(reader);
                if (expr == null) break;
                if (expr.isBlank()) continue;

                try {
                    Value result = evaluator.evaluateSource(expr, globalEnv);
                    if (!(result instanceof NilValue) || !expr.contains("\n")) {
                        System.out.println("=> " + result);
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }

            } catch (IOException e) {
                System.out.println("I/O error: " + e.getMessage());
                break;
            }
        }

        System.out.println("Goodbye!");
    }

    /**
     * Read a complete S-expression, handling multi-line input by balancing parens.
     */
    private String readExpression(BufferedReader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        int parenDepth = 0;
        boolean firstLine = true;

        while (true) {
            if (firstLine) {
                System.out.print("> ");
            } else {
                System.out.print("  ");
            }
            firstLine = false;

            String line = reader.readLine();
            if (line == null) return null;

            String trimmed = line.trim();
            if (sb.length() == 0) {
                if (trimmed.equalsIgnoreCase("exit") || trimmed.equalsIgnoreCase("quit")) {
                    return null;
                }
            }

            sb.append(line).append(" ");

            for (char c : line.toCharArray()) {
                if (c == '(') parenDepth++;
                else if (c == ')') parenDepth--;
            }

            if (parenDepth <= 0 && sb.length() > 0) {
                break;
            }
        }

        return sb.toString().trim();
    }
}
