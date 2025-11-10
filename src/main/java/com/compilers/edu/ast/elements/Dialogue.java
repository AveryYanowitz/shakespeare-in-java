package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Tagged;

/** A command given by an actor. */
public sealed interface Dialogue extends Statement {

    record IntInStatement() implements Dialogue {}

    record IntOutStatement() implements Dialogue {}

    record CharInStatement() implements Dialogue {}
    
    record CharOutStatement() implements Dialogue {}

    record EqualQu(Tagged<Expression> left, Tagged<Expression> right) implements Dialogue {}
        
    record ComparisonQu(Tagged<Expression> left, Tagged<Expression> right, boolean lessThan) implements Dialogue {}

    record ConditionalStatement(boolean executeIfTrue, Tagged<Dialogue> thenDo) implements Dialogue {}
    
    record RememberStatement() implements Dialogue {}

    record RecallStatement() implements Dialogue {}

    record AssignStatement(boolean toSelf, Tagged<Expression> value) implements Dialogue {}

}
