package com.scheme;

import com.scheme.environment.Environment;
import com.scheme.evaluator.Evaluator;
import com.scheme.lexer.Lexer;
import com.scheme.parser.Parser;
import com.scheme.types.*;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;

/**
 * Helper for running tests: parses and evaluates Scheme expressions.
 */
public class TestHelper {
    static final Environment globalEnv;
    static final Evaluator evaluator;

    static {
        globalEnv = new Environment();
        com.scheme.builtins.BuiltInRegistry.registerAll(globalEnv);
        evaluator = new Evaluator();
    }

    static Value eval(String source) {
        Lexer lexer = new Lexer(source);
        Parser parser = new Parser(lexer.tokenize());
        Value expr = parser.parseExpression();
        return evaluator.eval(expr, globalEnv);
    }
}
