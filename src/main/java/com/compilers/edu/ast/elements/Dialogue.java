package com.compilers.edu.ast.elements;

/** A command given by an actor. */
public sealed interface Dialogue extends Statement {

    record IntInStatement() implements Dialogue {}

    record IntOutStatement() implements Dialogue {}

    record CharInStatement() implements Dialogue {}
    
    record CharOutStatement() implements Dialogue {}

    record EqualQu(Expression left, Expression right) implements Dialogue {}
        
    record ComparisonQu(Expression left, Expression right, boolean lessThan) implements Dialogue {}

    record ConditionalStatement(boolean executeIfTrue, Dialogue thenDo) implements Dialogue {}
    
    record RememberStatement() implements Dialogue {}

    record RecallStatement() implements Dialogue {}

    record AssignStatement(boolean toSelf, Expression value) implements Dialogue {}

}
