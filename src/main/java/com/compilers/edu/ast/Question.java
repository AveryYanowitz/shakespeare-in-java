package com.compilers.edu.ast;

import com.compilers.edu.util.Tagged;

public sealed interface Question extends Element {
    record EqualsQ(Tagged<Expression> left, Tagged<Expression> right, Tagged<Statement> ifTrue) implements Question {}
    record GreaterQ(Tagged<Expression> left, Tagged<Expression> right, Tagged<Statement> ifTrue) implements Question {}
    
    record NotEqualsQ(Tagged<Expression> left, Tagged<Expression> right, Tagged<Statement> ifTrue) implements Question {}
    record LessQ(Tagged<Expression> left, Tagged<Expression> right, Tagged<Statement> ifTrue) implements Question {}
}