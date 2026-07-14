package com.scheme;

import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for lexical closures (lambda capturing environment).
 */
public class ClosureTest {

    @Test
    void testSimpleClosure() {
        assertThat(eval("(((lambda (x) (lambda (y) (+ x y))) 3) 4)")).isEqualTo(new IntegerValue(7));
    }

    @Test
    void testClosureWithDefine() {
        eval("(define (make-adder n) (lambda (x) (+ x n)))");
        eval("(define add5 (make-adder 5))");
        eval("(define add10 (make-adder 10))");
        assertThat(eval("(add5 3)")).isEqualTo(new IntegerValue(8));
        assertThat(eval("(add10 3)")).isEqualTo(new IntegerValue(13));
    }

    @Test
    void testClosureStateNotShared() {
        eval("(define (make-counter) (let ((count 0)) (lambda () (set! count (+ count 1)) count)))");
        eval("(define c1 (make-counter))");
        eval("(define c2 (make-counter))");
        assertThat(eval("(c1)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(c1)")).isEqualTo(new IntegerValue(2));
        assertThat(eval("(c2)")).isEqualTo(new IntegerValue(1));
    }
}
