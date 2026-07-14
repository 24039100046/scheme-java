package com.scheme;

import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for let local binding.
 */
public class LetTest {

    @Test
    void testLetBinding() {
        assertThat(eval("(let ((x 3) (y 4)) (+ x y))")).isEqualTo(new IntegerValue(7));
    }

    @Test
    void testLetScoping() {
        // let doesn't leak bindings
        assertThat(eval("(let ((x 5)) (+ x 1))")).isEqualTo(new IntegerValue(6));
    }

    @Test
    void testLetWithOneBinding() {
        assertThat(eval("(let ((x 10)) (* x x))")).isEqualTo(new IntegerValue(100));
    }

    @Test
    void testNestedLet() {
        assertThat(eval("(let ((x 2)) (let ((y 3)) (* x y)))")).isEqualTo(new IntegerValue(6));
    }

    @Test
    void testLetShadowing() {
        eval("(define x 100)");
        assertThat(eval("(let ((x 5)) x)")).isEqualTo(new IntegerValue(5));
        assertThat(eval("x")).isEqualTo(new IntegerValue(100)); // outer x unchanged
    }
}
