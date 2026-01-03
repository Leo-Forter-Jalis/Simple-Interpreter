package com.lfj.lexer;

import com.lfj.TokenType;

public class Token {
    public final TokenType type;
    public final String lexeme;
    public final int line;
    public final int column;
    public Token(TokenType type, String lexeme, int line, int column){
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
    }
}
