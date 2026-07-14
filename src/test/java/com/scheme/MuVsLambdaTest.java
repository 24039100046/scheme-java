package com.scheme;

import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests comparing dynamic scoping (mu) vs lexical scoping (lambda).
 */
public class MuVsLambdaTest {

    @Test
    void testLambdaLexicalScoping() {
        // lambda captures the environment at definition time
        eval("(define x 10)");
        eval("(define f (lambda (y) (+ x y)))");
        assertThat(eval("(f 5)")).isEqualTo(new IntegerValue(15));

        // Even if we shadow x, lambda still uses the x from definition time
        // (f x) calls f with arg = 100 (inner x), f uses closure's x = 10
        // Result: 10 + 100 = 110 — NOT 15, proving lexical scoping
        assertThat(eval("((lambda (x) (f x)) 100)")).isEqualTo(new IntegerValue(110));
    }

    @Test
    void testMuDynamicScoping() {
        // mu uses the caller's environment
        eval("(define x 10)");
        eval("(define g (mu (y) (+ x y)))");
        assertThat(eval("(g 5)")).isEqualTo(new IntegerValue(15));

        // With mu, x is resolved in the caller's environment
        assertThat(eval("((lambda (x) (g x)) 100)")).isEqualTo(new IntegerValue(200));
    }

    @Test
    void testMuVsLambdaDifference() {
        eval("(define a 1)");
        eval("(define f-lambda (lambda (b) (+ a b)))");
        eval("(define f-mu (mu (b) (+ a b)))");

        // Both work the same at top level
        assertThat(eval("(f-lambda 2)")).isEqualTo(new IntegerValue(3));
        assertThat(eval("(f-mu 2)")).isEqualTo(new IntegerValue(3));

        // But inside a scope where a is shadowed, they differ
        assertThat(eval("(let ((a 100)) (f-lambda 2))")).isEqualTo(new IntegerValue(3));
        assertThat(eval("(let ((a 100)) (f-mu 2))")).isEqualTo(new IntegerValue(102));
    }
}
