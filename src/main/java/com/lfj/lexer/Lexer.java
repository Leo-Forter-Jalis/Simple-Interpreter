package com.lfj.lexer;

import com.lfj.TokenType;

import java.util.*;

public class Lexer {
    private String source;
    private int position = 0;
    private int line = 1;
    private int column = 1;

    private Lexer(){
    }
    public Lexer(String source){
        this.source = source;
    }

    private static Map<String, TokenType> map = new HashMap<>();
    static {
        map.put("fun", TokenType.FUN);
        map.put("println", TokenType.PRINTLN);
    }

    public List<Token> tokenize(){
        List<Token> tokens = new ArrayList<>();
        while (!isAsEnd()){
            char ch = take();
            switch (ch){
                case '\r', '\n' ->{
                    advance();
                    line++;
                    column = 1;
                }
                case ' ', '\t' ->{
                    advance();
                    column++;
                }
                case '(' ->{
                    addToken(tokens, TokenType.LPAR, String.valueOf(ch));
                    advance();
                    column++;
                    break;
                }
                case ')' -> {
                    addToken(tokens, TokenType.RPAR, String.valueOf(ch));
                    advance();
                    column++;
                }
                case '{' -> {
                    addToken(tokens, TokenType.LCYR, String.valueOf(ch));
                    advance();
                    column++;
                }
                case '}' -> {
                    addToken(tokens, TokenType.RCYR, String.valueOf(ch));
                    advance();
                    column++;
                }
                case ';' -> {
                    addToken(tokens, TokenType.SEMICOLON, String.valueOf(ch));
                    advance();
                    column++;
                }
                case '"' -> tokenizeString(tokens);
                case '+' -> {
                    addToken(tokens, TokenType.PLUS, String.valueOf(ch));
                    advance();
                    column++;
                }
                case '-' -> {
                    addToken(tokens, TokenType.MINUS, String.valueOf(ch));
                    advance();
                    column++;
                }
                case '*' -> {
                    addToken(tokens, TokenType.STAR, String.valueOf(ch));
                    advance();
                    column++;
                }
                case '/' -> {
                    addToken(tokens, TokenType.SLASH, String.valueOf(ch));
                    advance();
                    column++;
                }
                default -> {
                    if((Character.isLetter(ch) || ch == '_') && !String.valueOf(ch).matches("1234567890"))
                        tokenizeIdentifier(tokens);
                    else if (Character.isDigit(ch))
                        tokenizeDigit(tokens);
                    else throw new RuntimeException(String.format("Undefined character at %d:%d", line, column));
                }
            }
        }
        addToken(tokens, TokenType.EOF, "EOF");
        return tokens;
    }

    private void tokenizeString(List<Token> tokens){
        int startLine = line;
        int startColumn = column;
        advance();
        column++;

        StringBuilder sb = new StringBuilder();
        char ch = ' ';
        while (!isAsEnd() && (ch = take()) != '"'){
            if(ch == '\n'){
                throw new RuntimeException(String.format("Unterminated string at %d:%d", line, column));
            }
            sb.append(ch);
            advance();
            column++;
        }

        if(isAsEnd()){
            throw new RuntimeException(String.format("ERROR: Unclosed string literal starting at %d:%d", startLine, startColumn));
        }
        advance();
        column++;
        addToken(tokens, TokenType.STRING, sb.toString(), startLine, startColumn);
    }

    private void tokenizeIdentifier(List<Token> tokens){
        int start = position;
        int startLine = line;
        int startColumn = column;
        while(!isAsEnd() && (Character.isLetterOrDigit(take()) || take() == '_' )){
            char ch = advance();
            if(ch == '\n'){
                line++;
                column = 1;
            }else{
                column++;
            }
        }
        String lexeme = source.substring(start, position);
        TokenType type = map.getOrDefault(lexeme, TokenType.IDENTIFIER);
        addToken(tokens, type, lexeme, startLine, startColumn);
    }

    private void tokenizeDigit(List<Token> tokens){
        int start = position;
        int startLine = line;
        int startColumn = column;
        while (!isAsEnd() && Character.isDigit(take())){
            advance();
            column++;
        }
        String lexeme = source.substring(start, position);
        addToken(tokens, TokenType.DIGIT, lexeme, startLine, startColumn);
    }

    private boolean isAsEnd(){
        return position >= source.length();
    }
    private char take(){ return source.charAt(position); }
    private char peek(){ int i = position + 1; return source.charAt(i); }
    private char advance(){ return source.charAt(position++); }
    private void addToken(List<Token> tokens, TokenType type, String lexeme){ addToken(tokens, type, lexeme, this.line, this.column); }
    private void addToken(List<Token> tokens, TokenType type, String lexeme, int line, int column){ tokens.add(new Token(type, lexeme, line, column)); }
}
