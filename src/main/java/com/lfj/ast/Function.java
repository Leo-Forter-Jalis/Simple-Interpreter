package com.lfj.ast;

import java.util.List;

public class Function extends Statement {
    public final String name;
    public final List<Statement> body;
    public Function(String name, List<Statement> body){
        this.name = name;
        this.body = body;
    }
}
