package com.scheme;

import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for recursive functions.
 */
public class RecursionTest {

    @Test
    void testFactorial() {
        eval("(define (fact n) (if (<= n 1) 1 (* n (fact (- n 1)))))");
        assertThat(eval("(fact 0)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(fact 1)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(fact 5)")).isEqualTo(new IntegerValue(120));
        assertThat(eval("(fact 6)")).isEqualTo(new IntegerValue(720));
    }

    @Test
    void testFibonacci() {
        eval("(define (fib n) (if (< n 2) n (+ (fib (- n 1)) (fib (- n 2)))))");
        assertThat(eval("(fib 0)")).isEqualTo(new IntegerValue(0));
        assertThat(eval("(fib 1)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(fib 2)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(fib 3)")).isEqualTo(new IntegerValue(2));
        assertThat(eval("(fib 5)")).isEqualTo(new IntegerValue(5));
        assertThat(eval("(fib 10)")).isEqualTo(new IntegerValue(55));
    }

    @Test
    void testTailRecursiveLength() {
        eval("(define (my-length lst) (if (null? lst) 0 (+ 1 (my-length (cdr lst)))))");
        assertThat(eval("(my-length '(1 2 3 4 5))")).isEqualTo(new IntegerValue(5));
        assertThat(eval("(my-length '())")).isEqualTo(new IntegerValue(0));
    }

    @Test
    void testRecursiveSum() {
        eval("(define (sum-list lst) (if (null? lst) 0 (+ (car lst) (sum-list (cdr lst)))))");
        assertThat(eval("(sum-list '(1 2 3 4 5))")).isEqualTo(new IntegerValue(15));
    }
}
