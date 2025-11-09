package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

public sealed interface Expression {

    record LiteralExpression(byte value) implements Expression {}

    record UnaryExpression(Tagged<Expression> operand, UnaryOp op) implements Expression {}

    record BinaryExpression(Tagged<Expression> left, BinOp op, Tagged<Expression> right) implements Expression {}

    record PronounExpression(boolean firstPerson) implements Expression {}

    record PlayerExpression(Player player) implements Expression {}

}
