package com.scheme.parser;

import com.scheme.lexer.Token;
import com.scheme.types.*;

import java.util.List;

/**
 * Recursive-descent parser that converts a Token stream into a Value AST
 * represented as nested Pair linked lists.
 */
public class Parser {
    private final List<Token> tokens;
    private int pos;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
    }

    /**
     * Parse a single expression from the current position.
     */
    public Value parseExpression() {
        Token token = peek();

        return switch (token.type()) {
            case LPAREN -> parseList();
            case QUOTE -> {
                advance();
                Value exp = parseExpression();
                yield PairValue.list(new SymbolValue("quote"), exp);
            }
            case QUASIQUOTE -> {
                advance();
                Value exp = parseExpression();
                yield PairValue.list(new SymbolValue("quasiquote"), exp);
            }
            case UNQUOTE -> {
                advance();
                Value exp = parseExpression();
                yield PairValue.list(new SymbolValue("unquote"), exp);
            }
            case UNQUOTE_SPLICING -> {
                advance();
                Value exp = parseExpression();
                yield PairValue.list(new SymbolValue("unquote-splicing"), exp);
            }
            case NUMBER -> {
                advance();
                yield parseNumber(token.literal());
            }
            case STRING -> {
                advance();
                yield new StringValue(token.literal());
            }
            case BOOLEAN -> {
                advance();
                yield BooleanValue.of(token.literal().equalsIgnoreCase("#t"));
            }
            case SYMBOL -> {
                advance();
                yield new SymbolValue(token.literal());
            }
            case DOT -> throw new ParserException("Unexpected dot");
            case EOF -> throw new ParserException("Unexpected EOF");
            default -> throw new ParserException("Unexpected token: " + token);
        };
    }

    /**
     * Parse a list: ( expr* [. expr] )
     */
    private Value parseList() {
        Token open = advance(); // consume '('
        expect(Token.TokenType.LPAREN, open);

        // Empty list
        if (peek().type() == Token.TokenType.RPAREN) {
            advance();
            return NilValue.INSTANCE;
        }

        // Collect all elements first
        java.util.ArrayList<Value> elements = new java.util.ArrayList<>();

        while (peek().type() != Token.TokenType.RPAREN && peek().type() != Token.TokenType.DOT) {
            if (peek().type() == Token.TokenType.EOF) {
                throw new ParserException("Unterminated list");
            }
            elements.add(parseExpression());
        }

        // Check for dotted pair
        if (peek().type() == Token.TokenType.DOT) {
            advance(); // consume '.'
            Value tail = parseExpression();
            expect(Token.TokenType.RPAREN, advance());
            // Build right-to-left
            Value result = tail;
            for (int i = elements.size() - 1; i >= 0; i--) {
                result = new PairValue(elements.get(i), result);
            }
            return result;
        }

        advance(); // consume ')'

        // Build proper list right-to-left
        Value result = NilValue.INSTANCE;
        for (int i = elements.size() - 1; i >= 0; i--) {
            result = new PairValue(elements.get(i), result);
        }
        return result;
    }

    /**
     * Parse all expressions until EOF. Returns a list of expressions.
     */
    public List<Value> parseAll() {
        java.util.ArrayList<Value> exprs = new java.util.ArrayList<>();
        while (peek().type() != Token.TokenType.EOF) {
            exprs.add(parseExpression());
        }
        return exprs;
    }

    /**
     * Parse a single expression. Returns nil if EOF.
     */
    public Value parseOne() {
        if (peek().type() == Token.TokenType.EOF) {
            return null;
        }
        return parseExpression();
    }

    private Value parseNumber(String literal) {
        try {
            if (literal.contains(".")) {
                return new FloatValue(Double.parseDouble(literal));
            }
            return new IntegerValue(Long.parseLong(literal));
        } catch (NumberFormatException e) {
            throw new ParserException("Invalid number: " + literal);
        }
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private Token advance() {
        return tokens.get(pos++);
    }

    private void expect(Token.TokenType expected, Token actual) {
        if (actual.type() != expected) {
            throw new ParserException("Expected " + expected + " but got " + actual);
        }
    }

    public static class ParserException extends RuntimeException {
        public ParserException(String message) {
            super("Parser error: " + message);
        }
    }
}
