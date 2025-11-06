package com.compilers.edu.ast.elements;

public sealed interface Expression extends Element {
    int evaluate();

    record LiteralExpression(int value) implements Expression {
        @Override
        public int evaluate() {
            return value;
        }
    }

    record BinaryExpression(int left, Operator op, int right) implements Expression {
        @Override
        public int evaluate() {
            return switch (op) {
                case EXPONENT -> (int) Math.pow(left, right);
                case TIMES -> left * right;
                case DIVIDE -> left / right;
                case MOD -> left % right;
                case PLUS -> left + right;
                case MINUS -> left - right;
            };
        }
    }
}
