package com.scheme;

import com.scheme.types.IntegerValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for if, cond, and, or.
 */
public class ConditionalTest {

    @Test
    void testIfTrue() {
        assertThat(eval("(if #t 1 2)")).isEqualTo(new IntegerValue(1));
    }

    @Test
    void testIfFalse() {
        assertThat(eval("(if #f 1 2)")).isEqualTo(new IntegerValue(2));
    }

    @Test
    void testTruthyValues() {
        // Only #f is false; 0, nil, etc. are truthy
        assertThat(eval("(if 0 1 2)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(if '() 1 2)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(if \"\" 1 2)")).isEqualTo(new IntegerValue(1));
        assertThat(eval("(if #f 1 2)")).isEqualTo(new IntegerValue(2));
    }

    @Test
    void testIfWithoutAlternative() {
        assertThat(eval("(if #f 1)").toString()).isEqualTo("()");
    }

    @Test
    void testCond() {
        assertThat(eval("(cond (#f 1) (#t 2) (else 3))")).isEqualTo(new IntegerValue(2));
        assertThat(eval("(cond (#f 1) (#f 2) (else 3))")).isEqualTo(new IntegerValue(3));
        assertThat(eval("(cond ((> 3 2) 'greater) ((< 3 2) 'less))").toString()).isEqualTo("greater");
    }

    @Test
    void testAnd() {
        assertThat(eval("(and #t #t)").toString()).isEqualTo("#t");
        assertThat(eval("(and #t #f)").toString()).isEqualTo("#f");
        assertThat(eval("(and 1 2 3)").toString()).isEqualTo("3"); // returns last truthy value
        assertThat(eval("(and)").toString()).isEqualTo("#t");
    }

    @Test
    void testOr() {
        assertThat(eval("(or #f #f)").toString()).isEqualTo("#f");
        assertThat(eval("(or #f #t)").toString()).isEqualTo("#t");
        assertThat(eval("(or #f 1 2)").toString()).isEqualTo("1"); // returns first truthy value
        assertThat(eval("(or)").toString()).isEqualTo("#f");
    }
}
