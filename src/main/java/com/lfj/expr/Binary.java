package com.lfj.expr;

import com.lfj.lexer.Token;

public class Binary extends Expr {
    public final Expr left;
    public final Token token;
    public final Expr right;
    public Binary(Expr left, Token token, Expr right){
        this.left = left;
        this.token = token;
        this.right = right;
    }
    @Override
    public <R>R accept(Visitor<R> visitor){
        return visitor.visitBinaryExpr(this);
    }
}
