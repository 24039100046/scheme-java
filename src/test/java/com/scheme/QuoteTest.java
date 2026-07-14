package com.scheme;

import com.scheme.types.SymbolValue;
import org.junit.jupiter.api.Test;

import static com.scheme.TestHelper.eval;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for quote, quasiquote, and unquote.
 */
public class QuoteTest {

    @Test
    void testQuoteSymbol() {
        assertThat(eval("(quote x)")).isEqualTo(new SymbolValue("x"));
        assertThat(eval("'x")).isEqualTo(new SymbolValue("x"));
    }

    @Test
    void testQuoteList() {
        assertThat(eval("'(1 2 3)").toString()).isEqualTo("(1 2 3)");
        assertThat(eval("(quote (1 2 3))").toString()).isEqualTo("(1 2 3)");
    }

    @Test
    void testQuoteEmptyList() {
        assertThat(eval("'()").toString()).isEqualTo("()");
    }

    @Test
    void testQuasiquoteLiteral() {
        assertThat(eval("`(1 2 3)").toString()).isEqualTo("(1 2 3)");
    }

    @Test
    void testQuasiquoteWithUnquote() {
        eval("(define x 10)");
        assertThat(eval("`(x is ,x)").toString()).isEqualTo("(x is 10)");
    }

    @Test
    void testQuasiquoteNested() {
        eval("(define x 5)");
        assertThat(eval("`(a ,x b)").toString()).isEqualTo("(a 5 b)");
    }
}
