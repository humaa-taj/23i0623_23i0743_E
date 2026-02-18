/* JFlex specification for 7 token types */

import java.io.*;

%%

%class Yylex
%line
%column
%type Token

%{
    private int commentCount = 0;

    public int getLine() {
        return yyline + 1;   // yyline is 0‑based
    }

    public int getCommentCount() {
        return commentCount;
    }
%}

/* Macros (same as before) */
Digit          = [0-9]
Lower          = [a-z]
Upper          = [A-Z]
Sign           = [+-]?
Identifier     = {Upper}({Lower}|{Digit}|"_")*
Integer        = {Sign}{Digit}+
Float          = {Sign}{Digit}+"."{Digit}{1,6}([eE]{Sign}{Digit}+)?
Boolean        = "true"|"false"
Punctuator     = "("|")"|"{"|"}"|"["|"]"|","|";"|":"
SingleLineComment = "##"[^\n]*
Whitespace     = [ \t\r\n]+

MalformedFloatTooManyDecimals = {Sign}{Digit}+"."{Digit}{7}{Digit}*
MalformedFloatMissingFractional = {Sign}{Digit}+"."
MalformedFloatMissingInteger = {Sign}"."{Digit}+

%%

<YYINITIAL> {

    /* 1. Single‑line comments (skip, but count) */
    {SingleLineComment}   { commentCount++; }

    /* 2. Boolean literals */
    {Boolean}             { return new Token(TokenType.BOOLEAN, yytext(), yyline+1, yycolumn+1); }

    /* 3. Identifiers (with length check) */
    {Identifier}          {
        String lex = yytext();
        if (lex.length() > 31) {
            return new Token(TokenType.ERROR,
                "Identifier too long (max 31 chars): " + lex,
                yyline+1, yycolumn+1);
        }
        return new Token(TokenType.IDENTIFIER, lex, yyline+1, yycolumn+1);
    }

    /* 4. Valid floating‑point literals */
    {Float}               { return new Token(TokenType.FLOAT, yytext(), yyline+1, yycolumn+1); }

    /* 5. Malformed floats (errors) */
    {MalformedFloatTooManyDecimals} {
        return new Token(TokenType.ERROR,
            "Malformed float: too many fractional digits (max 6)",
            yyline+1, yycolumn+1);
    }
    {MalformedFloatMissingFractional} {
        return new Token(TokenType.ERROR,
            "Malformed float: missing digits after decimal point",
            yyline+1, yycolumn+1);
    }
    {MalformedFloatMissingInteger} {
        return new Token(TokenType.ERROR,
            "Malformed float: missing digits before decimal point",
            yyline+1, yycolumn+1);
    }

    /* 6. Integer literals */
    {Integer}             { return new Token(TokenType.INTEGER, yytext(), yyline+1, yycolumn+1); }

    /* 7. Punctuators */
    {Punctuator}          { return new Token(TokenType.PUNCTUATOR, yytext(), yyline+1, yycolumn+1); }

    /* 8. Whitespace (skip) */
    {Whitespace}          { /* ignore */ }

    /* 9. Any other character → error */
    .                     {
        return new Token(TokenType.ERROR,
            "Invalid character: '" + yytext() + "'",
            yyline+1, yycolumn+1);
    }
}