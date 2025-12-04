package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Player;

public sealed interface Expression {

    record LiteralExpression(long value) implements Expression {}

    record UnaryExpression(Expression operand, UnaryOp op) implements Expression {}

    record BinaryExpression(Expression left, BinOp op, Expression right) implements Expression {}

    record PronounExpression(boolean firstPerson) implements Expression {}

    record PlayerExpression(Player player) implements Expression {}

    record FunctionCallExpression(long loc, long numArgs) implements Expression {}

    record EnsembleMemberExpression(int ordinal) implements Expression {}

}
