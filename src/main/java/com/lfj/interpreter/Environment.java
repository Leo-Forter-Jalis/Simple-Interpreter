package com.lfj.interpreter;

import com.lfj.ast.Function;
import com.lfj.lexer.Token;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    private Environment enclosing;
    private Map<String, Object> values = new HashMap<>();
    private Map<String, Function> functions = new HashMap<>();
    public Environment(){
        this(null);
    }
    public Environment(Environment enclosing){
        this.enclosing = enclosing;
    }
    public void define(Function function){
        functions.put(function.name, function);
    }
    public void define(String name, Object value){
        values.put(name, value);
    }
    public Object get(Token token){
        if(values.containsKey(token.lexeme)) return values.get(token.lexeme);
        if(enclosing != null) return enclosing.get(token);
        throw new RuntimeException(String.format("Undefined variable '%s' at position %d:%d", token.lexeme, token.line, token.column));
    }
    public Function getFunction(String name){
        if(functions.containsKey(name)) return functions.get(name);
        if(enclosing != null) return enclosing.getFunction(name);
        throw new RuntimeException(String.format("Undefined function '%s'", name));
    }
    public void assign(Token name, Object value){
        if(values.containsKey(name.lexeme)){
            values.put(name.lexeme, value);
            return;
        }
        if(enclosing != null){
            enclosing.assign(name, value);
            return;
        }
        throw new RuntimeException(String.format("Undefined variable '%s' at position %d:%d", name.lexeme, name.line, name.column));
    }
}
