package com.lfj.expr;

public abstract class Expr {
    public interface Visitor<R>{
        R visitBinaryExpr(Binary expr);
        R visitLiteralExpr(Literal expr);
        R visitStringLiteralExpr(StringLiteral expr);
        R visitVariableExpr(Variable expr);
        R visitCallExpr(Call expr);
        R visitGroupingExpr(Grouping expr);
        R visitUnaryExpr(Unary expr);
        R visitAssignExpr(Assign expr);
    }
    public abstract <R>R accept(Visitor<R> visitor);
}
