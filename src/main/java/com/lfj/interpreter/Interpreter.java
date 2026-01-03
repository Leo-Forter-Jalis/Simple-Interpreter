package com.lfj.interpreter;

import com.lfj.ast.ExprStatement;
import com.lfj.ast.Function;
import com.lfj.ast.PrintNewLine;
import com.lfj.ast.Statement;
import com.lfj.expr.*;

import java.util.List;

public class Interpreter implements Expr.Visitor<Object> {
    private Environment environment = new Environment();
    private Environment global = environment;
    public Interpreter(){
    }
    public void interpret(List<Function> functions){
        try {
            for(Function function : functions) {
                global.define(function);
            }
            try{
                Function mainFunction = global.getFunction("main");
                executeFunction(mainFunction);
            }catch (RuntimeException e){
                System.err.println("Fatal error: Main function not found");
                e.printStackTrace();
            }
        }catch (RuntimeException e){
            System.err.println("Runtime error: " + e.getMessage());
        }
    }
    private void executeFunction(Function function){
        Environment environmentFun = new Environment(global);
        environment = environmentFun;
        for(Statement statement : function.body){
            execute(statement);
        }
        environment = global;
    }
    private void execute(Statement statement){
        if(statement instanceof PrintNewLine println) executePrintNewLine(println);
        if(statement instanceof ExprStatement exprStatement) executeExprStatement(exprStatement);
        if(statement instanceof Function function) executeFunction(function);
    }
    private void executePrintNewLine(PrintNewLine println){
        Object value = evaluate(println.argument);
        System.out.println(value);
    }
    private void executeExprStatement(ExprStatement exprStatement){
        evaluate(exprStatement.expr);
    }
    private Object evaluate(Expr expr){
        return expr.accept(this);
    }

    @Override
    public Object visitBinaryExpr(Binary expr) {
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);
        switch (expr.token.type){
            case PLUS -> {
                if(left instanceof String leftS && right instanceof String rightS) return leftS + rightS;
                if(left instanceof Integer leftI && right instanceof Integer rightI) return leftI + rightI;
            }
            case MINUS -> {
                if(left instanceof Integer leftI && right instanceof Integer rightI) return leftI - rightI;
            }
            case STAR -> {
                if(left instanceof Integer leftI && right instanceof Integer rightI) return leftI * rightI;
            }
            case SLASH -> {
                if (left instanceof Integer leftI && right instanceof Integer rightI) return leftI / rightI;
            }
        }
        throw new RuntimeException("Unsupported binary operation > " + expr.token.lexeme);
    }

    @Override
    public Object visitLiteralExpr(Literal expr) {
        return expr.value;
    }

    @Override
    public Object visitStringLiteralExpr(StringLiteral expr) {
        return expr.value;
    }

    @Override
    public Object visitVariableExpr(Variable expr) {
        return environment.get(expr.name);
    }

    @Override
    public Object visitCallExpr(Call expr) {
        if(expr.callee instanceof Variable variable){
            String name = variable.name.lexeme;
            if(variable.name.lexeme.equals("println")){
                if(expr.arguments.size() == 1){
                    Object value = expr.arguments.get(0);
                    System.out.println(stringify(value));
                    return null;
                }
                throw new RuntimeException("'println()' takes exactly one argument");
            }
            try {
                Function function = environment.getFunction(name);
                executeFunction(function);
                return null;
            }catch (RuntimeException e){
                throw new RuntimeException(String.format("Unknown function: %s", name));
            }
        }
        throw new RuntimeException(String.format("Unknown function call: %s", expr.callee instanceof Variable variable ? variable.name.lexeme : expr.callee));
    }

    @Override
    public Object visitGroupingExpr(Grouping expr) {
        return evaluate(expr.expr);
    }

    @Override
    public Object visitUnaryExpr(Unary expr) {
        Object right = evaluate(expr.right);
        switch (expr.operation.type){
            case MINUS -> {
                if(right instanceof Integer rightI) return -rightI;
            }
        }
        throw new RuntimeException("Unsupported unary operation " + expr.operation.lexeme);
    }

    @Override
    public Object visitAssignExpr(Assign expr) {
        Object value = evaluate(expr.value);
        environment.assign(expr.name, value);
        return value;
    }
    private String stringify(Object object){
        if(object == null) return "null";
        if(object instanceof Integer o) return o.toString();
        if(object instanceof String o) return o;
        return object.toString();
    }
}