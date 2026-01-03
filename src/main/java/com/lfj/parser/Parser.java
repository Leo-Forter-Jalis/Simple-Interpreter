package com.lfj.parser;

import com.lfj.TokenType;
import com.lfj.ast.ExprStatement;
import com.lfj.ast.Function;
import com.lfj.ast.PrintNewLine;
import com.lfj.ast.Statement;
import com.lfj.expr.*;
import com.lfj.lexer.Token;

import java.util.ArrayList;
import java.util.List;

public class Parser{
    private List<Token> tokens;
    private int position = 0;
    public Parser(List<Token> tokens){
        this.tokens = tokens;
    }
    public List<Function> parseProgram(){
        List<Function> functions = new ArrayList<>();
        while (!isAtEnd()){
            functions.add(parseFunction());
        }
        return functions;
    }
    private Function parseFunction(){
        consume(TokenType.FUN, "Expected 'fun'");
        Token fun = consume(TokenType.IDENTIFIER, "Expected fun name");
        consume(TokenType.LPAR, "Expected '('");
        consume(TokenType.RPAR, "Expected ')");
        consume(TokenType.LCYR, "Expected '{");
        List<Statement> statements = parseBlock();
        consume(TokenType.RCYR, "Expected '}'");
        return new Function(fun.lexeme, statements);
    }
    private List<Statement> parseBlock(){
        List<Statement> statements = new ArrayList<>();
        while(!isAtEnd() && take().type != TokenType.RCYR){
            statements.add(parseStatement());
        }
        return statements;
    }
    private Statement parseStatement(){
        if(check(TokenType.PRINTLN)){
            return parsePrintln();
        }
        Expr expr = parseExpressions();
        return new ExprStatement(expr);
    }
    private PrintNewLine parsePrintln(){
        consume(TokenType.PRINTLN, "Expected 'println'");
        consume(TokenType.LPAR, "Expected '('");
        Expr expr = parseExpressions();
        consume(TokenType.RPAR, "Expected ')'");
        consume(TokenType.SEMICOLON, "Expected ';'");
        return new PrintNewLine(expr);
    }
    private Expr parseExpressions(){
        return parseAddition();
    }
    private Expr parseAddition(){
        Expr multiplication = parseMultiplication();
        boolean m = match(TokenType.PLUS, TokenType.MINUS);
        if (match(TokenType.PLUS, TokenType.MINUS)){
            Token operation = take();
            consume(operation.type, "Expected plus or minus");
            Expr right = parseMultiplication();
            multiplication = new Binary(multiplication, operation, right);
        }
        return multiplication;
    }
    private Expr parseMultiplication(){
        Expr primary = parsePrimary();
        boolean m = match(TokenType.STAR, TokenType.SLASH);
        if (match(TokenType.STAR, TokenType.SLASH)){
            Token operation = advance();
            Expr right = parsePrimary();
            primary = new Binary(primary, operation, right);
        }
        return primary;
    }
    private Expr parsePrimary(){
        if(check(TokenType.LPAR)){
            consume(TokenType.LPAR, "Expected '('");
            Expr expr = parseExpressions();
            consume(TokenType.RPAR, "Expected ')'");
            return new Grouping(expr);
        }
        if(check(TokenType.DIGIT)){
            Expr literal = new Literal(Integer.parseInt(advance().lexeme));
            return literal;
        }
        if(check(TokenType.STRING)){
            Expr stringLiteral = new StringLiteral(advance().lexeme);
            return stringLiteral;
        }
        if(check(TokenType.IDENTIFIER)){
            Token identifier = advance();
            if(match(TokenType.LPAR)){
                consume(TokenType.LPAR, "Expected '('");
                Expr call = parseFunctionCall(identifier);
                consume(TokenType.SEMICOLON, "Expected ';'");
                return call;
            }
            Expr variable = new Variable(identifier);
            return variable;
        }
        throw error(take(), "Expected expression");
    }
    private Expr parseFunctionCall(Token calleeToken){
        List<Expr> arguments = new ArrayList<>();
        if (!check(TokenType.RPAR)){
           do{
               if(check(TokenType.RPAR)) break;
                Expr expr = parseExpressions();
                arguments.add(expr);
           }while (match(TokenType.COMMA));
        }
        Token paren = consume(TokenType.RPAR, "Expected ')'");
        Expr callee = new Variable(calleeToken);
        Expr call = new Call(callee, paren, arguments);
        return call;
    }
    private Expr parseStringLiteral(){
        Token token = consume(TokenType.STRING, "Expected string");
        Expr expr = new StringLiteral(token.lexeme);
        return expr;
    }
    private boolean match(TokenType... types){
        for(TokenType type : types){
            if(check(type)){
                return true;
            }
        }
        return false;
    }
    private Token consume(TokenType type, String message){
        if(check(type)) return advance();
        throw error(peek(), message);
    }
    private boolean check(TokenType type){
        if(isAtEnd()) return false;
        return take().type == type;
    }
    private Token previous(){
        int pos = position;
        return tokens.get(pos--);
    }
    private Token take(){
        return tokens.get(position);
    }
    private Token peek(){
        int pos = position + 1;
        return tokens.get(pos);
    }
    private Token advance(){
        return tokens.get(position++);
    }
    private boolean isAtEnd(){
        return take().type == TokenType.EOF;
    }
    private RuntimeException error(Token token, String message){
        return new RuntimeException(String.format("Error: %s lexeme >> %s position >> %d", message, token.lexeme, position));
    }
}