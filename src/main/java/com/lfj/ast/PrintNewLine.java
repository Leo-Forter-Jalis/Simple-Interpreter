package com.lfj.ast;

import com.lfj.expr.Expr;

public class PrintNewLine extends Statement {
    public final Expr argument;
    public PrintNewLine(Expr argument){
        this.argument = argument;
    }
}
