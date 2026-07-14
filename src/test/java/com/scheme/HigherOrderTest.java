package com.scheme;

import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for higher-order functions: map, filter, reduce.
 */
public class HigherOrderTest {

    @Test
    void testMap() {
        eval("(define (square x) (* x x))");
        assertThat(eval("(map square '(1 2 3 4))").toString()).isEqualTo("(1 4 9 16)");
    }

    @Test
    void testMapWithLambda() {
        assertThat(eval("(map (lambda (x) (* x 2)) '(1 2 3))").toString()).isEqualTo("(2 4 6)");
    }

    @Test
    void testFilter() {
        eval("(define (even? x) (= (remainder x 2) 0))");
        assertThat(eval("(filter even? '(1 2 3 4 5 6))").toString()).isEqualTo("(2 4 6)");
    }

    @Test
    void testFilterWithLambda() {
        assertThat(eval("(filter (lambda (x) (> x 3)) '(1 2 3 4 5))").toString()).isEqualTo("(4 5)");
    }

    @Test
    void testReduce() {
        assertThat(eval("(reduce + '(1 2 3 4))")).isEqualTo(new IntegerValue(10));
        assertThat(eval("(reduce * '(1 2 3 4 5))")).isEqualTo(new IntegerValue(120));
    }

    @Test
    void testReduceWithInitial() {
        assertThat(eval("(reduce + '(1 2 3) 10)")).isEqualTo(new IntegerValue(16));
    }
}
