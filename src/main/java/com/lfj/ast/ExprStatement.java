package com.lfj.ast;

import com.lfj.expr.Expr;

public class ExprStatement extends Statement {
    public final Expr expr;
    public ExprStatement(Expr expr){
        this.expr = expr;
    }
}
