package com.scheme;

import com.scheme.evaluator.Evaluator;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests for error handling.
 */
public class ErrorHandlingTest {

    @Test
    void testNonFunctionCall() {
        assertThatThrownBy(() -> eval("(1 2 3)"))
                .isInstanceOf(Evaluator.EvalException.class)
                .hasMessageContaining("Not a procedure");
    }

    @Test
    void testWrongArgCount() {
        eval("(define (f x) x)");
        assertThatThrownBy(() -> eval("(f 1 2)"))
                .isInstanceOf(Evaluator.EvalException.class)
                .hasMessageContaining("Too many arguments");
    }

    @Test
    void testCarOnNonPair() {
        assertThatThrownBy(() -> eval("(car 1)"))
                .isInstanceOf(Evaluator.EvalException.class)
                .hasMessageContaining("expected pair");
    }

    @Test
    void testCdrOnNonPair() {
        assertThatThrownBy(() -> eval("(cdr 'symbol)"))
                .isInstanceOf(Evaluator.EvalException.class)
                .hasMessageContaining("expected pair");
    }

    @Test
    void testDivisionByZero() {
        assertThatThrownBy(() -> eval("(/ 1 0)"))
                .isInstanceOf(Evaluator.EvalException.class)
                .hasMessageContaining("division by zero");
    }

    @Test
    void testUnboundVariable() {
        assertThatThrownBy(() -> eval("undefined-variable"))
                .isInstanceOf(com.scheme.environment.Environment.EnvironmentException.class)
                .hasMessageContaining("Unbound variable");
    }

    @Test
    void testTypeErrorInArithmetic() {
        assertThatThrownBy(() -> eval("(+ 1 'symbol)"))
                .isInstanceOf(Evaluator.EvalException.class);
    }

    @Test
    void testDefineBadSyntax() {
        assertThatThrownBy(() -> eval("(define)"))
                .isInstanceOf(Evaluator.EvalException.class);
    }

    @Test
    void testIfBadSyntax() {
        assertThatThrownBy(() -> eval("(if)"))
                .isInstanceOf(Evaluator.EvalException.class)
                .hasMessageContaining("bad syntax");
    }
}
