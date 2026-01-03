package com.lfj;

import com.lfj.ast.Function;
import com.lfj.interpreter.Interpreter;
import com.lfj.lexer.Lexer;
import com.lfj.lexer.Token;
import com.lfj.parser.Parser;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Main {
    void main() {
        String source = "";
        try (FileInputStream fis = new FileInputStream(new File("script", "main.txt"))) {
            byte[] bytes = fis.readAllBytes();
            source = new String(bytes, StandardCharsets.UTF_8);
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }

        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.tokenize();
        System.out.printf("Source example : \n%s\n\n", source);
        System.out.printf("%-20s %-30s %-10s\n", "TOKEN TYPE", "LEXEME", "POSITION");

        System.out.println("-".repeat(75));
        int i = 0;
        for(Token token : tokens){
            System.out.printf("%d. %-20s %-30s %d:%d\n", i, token.type, token.lexeme, token.line, token.column);
            i++;
        }
        //System.out.printf("\nParser test:\n\n");
        Parser parser = new Parser(tokens);
        List<Function> program = parser.parseProgram();
        //for(Function function : program){
        //    System.out.printf("name >> '%s', body >> '%s'\n", function.name, function.body.toArray().toString());
        //}
        Interpreter interpreter = new Interpreter();
        interpreter.interpret(program);
    }
}