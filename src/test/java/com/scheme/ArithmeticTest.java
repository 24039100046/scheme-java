package com.scheme;

import com.scheme.types.FloatValue;
import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for basic arithmetic operations.
 */
public class ArithmeticTest {

    @Test
    void testAddition() {
        assertThat(eval("(+ 1 2)")).isEqualTo(new IntegerValue(3));
        assertThat(eval("(+ 1 2 3 4)")).isEqualTo(new IntegerValue(10));
        assertThat(eval("(+)")).isEqualTo(new IntegerValue(0));
        assertThat(eval("(+ 1)")).isEqualTo(new IntegerValue(1));
    }

    @Test
    void testSubtraction() {
        assertThat(eval("(- 10 3)")).isEqualTo(new IntegerValue(7));
        assertThat(eval("(- 10 3 2)")).isEqualTo(new IntegerValue(5));
        assertThat(eval("(- 5)")).isEqualTo(new IntegerValue(-5));
    }

    @Test
    void testMultiplication() {
        assertThat(eval("(* 2 3)")).isEqualTo(new IntegerValue(6));
        assertThat(eval("(* 2 3 4)")).isEqualTo(new IntegerValue(24));
        assertThat(eval("(*)")).isEqualTo(new IntegerValue(1));
    }

    @Test
    void testDivision() {
        assertThat(eval("(/ 10 2)")).isEqualTo(new IntegerValue(5));
        assertThat(eval("(/ 1 3)")).isEqualTo(new FloatValue(1.0 / 3.0));
        assertThat(eval("(/ 10)")).isEqualTo(new FloatValue(0.1));
    }

    @Test
    void testAbs() {
        assertThat(eval("(abs -5)")).isEqualTo(new IntegerValue(5));
        assertThat(eval("(abs 3)")).isEqualTo(new IntegerValue(3));
        assertThat(eval("(abs -3.5)")).isEqualTo(new FloatValue(3.5));
    }

    @Test
    void testQuotientRemainderModulo() {
        assertThat(eval("(quotient 10 3)")).isEqualTo(new IntegerValue(3));
        assertThat(eval("(remainder 10 3)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(modulo 10 3)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(modulo -10 3)")).isEqualTo(new IntegerValue(2));
    }

    @Test
    void testExpt() {
        assertThat(eval("(expt 2 3)")).isEqualTo(new FloatValue(8.0));
        assertThat(eval("(expt 2 0)")).isEqualTo(new FloatValue(1.0));
    }

    @Test
    void testFloatArithmetic() {
        assertThat(eval("(+ 1.5 2.5)")).isEqualTo(new FloatValue(4.0));
        assertThat(eval("(* 2.0 3)")).isEqualTo(new FloatValue(6.0));
    }

    @Test
    void testComparison() {
        assertThat(eval("(= 1 1)").toString()).isEqualTo("#t");
        assertThat(eval("(= 1 2)").toString()).isEqualTo("#f");
        assertThat(eval("(< 1 2 3)").toString()).isEqualTo("#t");
        assertThat(eval("(< 3 2 1)").toString()).isEqualTo("#f");
        assertThat(eval("(> 3 2 1)").toString()).isEqualTo("#t");
        assertThat(eval("(<= 1 1 2)").toString()).isEqualTo("#t");
        assertThat(eval("(>= 5 5 3)").toString()).isEqualTo("#t");
    }
}
