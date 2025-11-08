package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Tagged;

public sealed interface Expression {

    record LiteralExpression(int value) implements Expression {}

    record ExponentExpression(double exp) implements Expression {}

    record BinaryExpression(Tagged<Expression> left, Operator op, Tagged<Expression> right) implements Expression {}

    record PronounExpression(boolean firstPerson) implements Expression {}

}
