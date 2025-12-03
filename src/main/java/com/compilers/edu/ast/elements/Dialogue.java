package com.compilers.edu.ast.elements;

/** A command given by an actor. */
public sealed interface Dialogue extends Statement {

    record NumberInStatement() implements Dialogue {}

    record NumberOutStatement() implements Dialogue {}

    record CharInStatement() implements Dialogue {}
    
    record CharOutStatement() implements Dialogue {}

    record SendForthStatement(Expression value) implements Dialogue {}
        
    record ComparisonStatement(Expression left, BoolOp op, Expression right) implements Dialogue {}

    record ConditionalStatement(boolean executeIfTrue, Dialogue thenDo) implements Dialogue {}

    record GoToStatement(long loc) implements Dialogue {}

    record GetTheeStatement(long loc, long numArgs) implements Dialogue {}
    
    record RememberStatement() implements Dialogue {}

    record RecallStatement() implements Dialogue {}

    record AssignStatement(boolean toSelf, Expression value) implements Dialogue {}

}
