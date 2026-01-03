package com.lfj.expr;

import com.lfj.lexer.Token;

public class Unary extends Expr {
    public final Token operation;
    public final Expr right;
    public Unary(Token operation, Expr right){
        this.operation = operation;
        this.right = right;
    }
    @Override
    public <R>R accept(Visitor<R> visitor){
        return visitor.visitUnaryExpr(this);
    }
}
