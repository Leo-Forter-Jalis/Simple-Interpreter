package com.lfj;

public enum TokenType {
    FUN("fun"),
    PRINTLN("println"),

    SEMICOLON(";"),
    COMMA(","),
    LPAR("("),
    RPAR(")"),
    LCYR("{"),
    RCYR("}"),

    PLUS("+"),
    MINUS("-"),
    SLASH("/"),
    STAR("*"),


    IDENTIFIER,
    STRING,
    DIGIT,
    EOF;

    private String name;
    TokenType(){
        this.name = name();
    }
    TokenType(String name){
        this.name = name;
    }
}
