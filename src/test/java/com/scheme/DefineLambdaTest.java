package com.scheme;

import com.scheme.types.BooleanValue;
import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for define and lambda.
 */
public class DefineLambdaTest {

    @Test
    void testDefineVariable() {
        assertThat(eval("(define x 42)").toString()).isEqualTo("x");
        assertThat(eval("x")).isEqualTo(new IntegerValue(42));
    }

    @Test
    void testDefineFunction() {
        eval("(define (square x) (* x x))");
        assertThat(eval("(square 5)")).isEqualTo(new IntegerValue(25));
        assertThat(eval("(square 3)")).isEqualTo(new IntegerValue(9));
    }

    @Test
    void testLambda() {
        assertThat(eval("((lambda (x) (* x x)) 5)")).isEqualTo(new IntegerValue(25));
        assertThat(eval("((lambda (x y) (+ x y)) 3 4)")).isEqualTo(new IntegerValue(7));
    }

    @Test
    void testLambdaNoArgs() {
        assertThat(eval("((lambda () 42))")).isEqualTo(new IntegerValue(42));
    }

    @Test
    void testLambdaVariadic() {
        // Simple variadic test
        eval("(define f (lambda x x))");
        assertThat(eval("(f 1 2 3)").toString()).isEqualTo("(1 2 3)");
    }

    @Test
    void testMultipleExpressionsInBody() {
        assertThat(eval("((lambda (x) (define y (+ x 1)) (* y y)) 3)")).isEqualTo(new IntegerValue(16));
    }

    @Test
    void testSet() {
        eval("(define x 10)");
        assertThat(eval("x")).isEqualTo(new IntegerValue(10));
        eval("(set! x 20)");
        assertThat(eval("x")).isEqualTo(new IntegerValue(20));
    }
}
