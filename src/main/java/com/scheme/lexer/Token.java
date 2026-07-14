package com.scheme.lexer;

/**
 * Token types produced by the Lexer.
 */
public record Token(TokenType type, String literal) {

    public enum TokenType {
        // Delimiters
        LPAREN, RPAREN,
        // Quote forms
        QUOTE,          // '
        QUASIQUOTE,     // `
        UNQUOTE,        // ,
        UNQUOTE_SPLICING, // ,@
        // Values
        NUMBER,
        STRING,
        SYMBOL,
        BOOLEAN,
        // Special
        DOT,
        EOF
    }

    public static Token lparen()   { return new Token(TokenType.LPAREN, "("); }
    public static Token rparen()   { return new Token(TokenType.RPAREN, ")"); }
    public static Token quote()    { return new Token(TokenType.QUOTE, "'"); }
    public static Token quasiquote(){ return new Token(TokenType.QUASIQUOTE, "`"); }
    public static Token unquote()  { return new Token(TokenType.UNQUOTE, ","); }
    public static Token unquoteSplicing() { return new Token(TokenType.UNQUOTE_SPLICING, ",@"); }
    public static Token dot()      { return new Token(TokenType.DOT, "."); }
    public static Token eof()      { return new Token(TokenType.EOF, ""); }

    public static Token number(String lit)  { return new Token(TokenType.NUMBER, lit); }
    public static Token string(String lit)  { return new Token(TokenType.STRING, lit); }
    public static Token symbol(String lit)  { return new Token(TokenType.SYMBOL, lit); }
    public static Token boolToken(String lit) { return new Token(TokenType.BOOLEAN, lit); }

    @Override
    public String toString() {
        return type + (literal.isEmpty() ? "" : "[" + literal + "]");
    }
}
