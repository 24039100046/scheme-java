package com.scheme.lexer;

import java.util.ArrayList;
import java.util.List;

/**
 * Lexer: transforms Scheme source code into a list of Tokens.
 */
public class Lexer {
    private final String source;
    private int pos;
    private final int length;

    public Lexer(String source) {
        this.source = source;
        this.pos = 0;
        this.length = source.length();
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        Token token;
        while ((token = nextToken()).type() != Token.TokenType.EOF) {
            tokens.add(token);
        }
        tokens.add(token); // EOF
        return tokens;
    }

    private Token nextToken() {
        skipWhitespaceAndComments();

        if (pos >= length) {
            return Token.eof();
        }

        char c = source.charAt(pos);

        return switch (c) {
            case '(' -> { pos++; yield Token.lparen(); }
            case ')' -> { pos++; yield Token.rparen(); }
            case '\'' -> { pos++; yield Token.quote(); }
            case '`' -> { pos++; yield Token.quasiquote(); }
            case ',' -> {
                pos++;
                if (pos < length && source.charAt(pos) == '@') {
                    pos++;
                    yield Token.unquoteSplicing();
                }
                yield Token.unquote();
            }
            case '"' -> readString();
            case '#' -> readBooleanOrChar();
            case '.' -> {
                if (pos + 1 < length && Character.isDigit(source.charAt(pos + 1))) {
                    yield readNumber();
                }
                // standalone dot (for improper lists)
                pos++;
                yield Token.dot();
            }
            default -> {
                if (c == '-' || c == '+' || Character.isDigit(c)) {
                    yield readNumber();
                }
                yield readSymbol();
            }
        };
    }

    private void skipWhitespaceAndComments() {
        while (pos < length) {
            char c = source.charAt(pos);
            if (Character.isWhitespace(c)) {
                pos++;
            } else if (c == ';') {
                // line comment
                while (pos < length && source.charAt(pos) != '\n') {
                    pos++;
                }
            } else {
                break;
            }
        }
    }

    private Token readString() {
        pos++; // skip opening "
        StringBuilder sb = new StringBuilder();
        while (pos < length) {
            char c = source.charAt(pos);
            if (c == '"') {
                pos++; // skip closing "
                return Token.string(sb.toString());
            }
            if (c == '\\' && pos + 1 < length) {
                pos++;
                char next = source.charAt(pos);
                sb.append(switch (next) {
                    case 'n' -> '\n';
                    case 't' -> '\t';
                    case '\\' -> '\\';
                    case '"' -> '"';
                    default -> next;
                });
            } else {
                sb.append(c);
            }
            pos++;
        }
        throw new LexerException("Unterminated string literal");
    }

    private Token readBooleanOrChar() {
        pos++; // skip #
        if (pos >= length) {
            throw new LexerException("Unexpected end after #");
        }
        char c = source.charAt(pos);
        if (c == 't' || c == 'T') {
            pos++;
            return Token.boolToken("#t");
        }
        if (c == 'f' || c == 'F') {
            pos++;
            return Token.boolToken("#f");
        }
        throw new LexerException("Unknown #-literal: #" + c);
    }

    private Token readNumber() {
        int start = pos;
        boolean hasDot = false;

        if (pos < length) {
            char c = source.charAt(pos);
            if (c == '-' || c == '+') {
                pos++;
            }
        }

        while (pos < length) {
            char c = source.charAt(pos);
            if (Character.isDigit(c)) {
                pos++;
            } else if (c == '.' && !hasDot) {
                hasDot = true;
                pos++;
            } else {
                break;
            }
        }

        String numStr = source.substring(start, pos);
        // Check if it's actually a symbol starting with - or +
        if (numStr.equals("-") || numStr.equals("+")) {
            pos = start; // backtrack so readSymbol reads this character
            return readSymbol();
        }
        return Token.number(numStr);
    }

    private Token readSymbol() {
        StringBuilder sb = new StringBuilder();
        while (pos < length) {
            char c = source.charAt(pos);
            if (Character.isWhitespace(c) || c == '(' || c == ')' || c == '"'
                    || c == '\'' || c == '`' || c == ',' || c == ';' || c == '#') {
                break;
            }
            sb.append(c);
            pos++;
        }
        if (sb.length() == 0) {
            throw new LexerException("Empty symbol at position " + pos);
        }
        return Token.symbol(sb.toString());
    }

    public static class LexerException extends RuntimeException {
        public LexerException(String message) {
            super("Lexer error: " + message);
        }
    }
}
