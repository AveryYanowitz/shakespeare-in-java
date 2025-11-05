package com.compilers.edu.ast;

public sealed interface Question extends Element {
    record EqualsQuestion(Expression left, Expression right, Statement ifTrue, boolean inversed) implements Question {}
    record AtLeastQuestion(Expression left, Expression right, Statement ifTrue, boolean inversed) implements Question {}
}