package com.lfj.expr;

public class Grouping extends Expr {
    public final Expr expr;
    public Grouping(Expr expr){
        this.expr = expr;
    }
    @Override
    public <R>R accept(Visitor<R> visitor){
        return visitor.visitGroupingExpr(this);
    }
}
