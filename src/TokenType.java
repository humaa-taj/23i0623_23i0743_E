/**
 * TokenType enum
 * Defines the 7 token types for our lexical analyzer
 */
public enum TokenType {
    INTEGER,           // [+-]?[0-9]+
    FLOAT,             // [+-]?[0-9]+\.[0-9]{1,6}([eE][+-]?[0-9]+)?
    IDENTIFIER,        // [A-Z][a-z0-9_]{0,30}
    BOOLEAN,           // true|false
    PUNCTUATOR,        // ( ) { } [ ] , ; :
    SINGLE_LINE_COMMENT, // ##[^\n]*
    WHITESPACE,        // [ \t\r\n]+
    ERROR              // For invalid tokens
}