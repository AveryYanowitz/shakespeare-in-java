package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

public sealed interface Expression {
    int evaluate();

    record LiteralExpression(int value) implements Expression {
        @Override
        public int evaluate() {
            return value;
        }
    }

    record BinaryExpression(Tagged<Expression> left, Operator op, Tagged<Expression> right) implements Expression {
        @Override
        public int evaluate() {
            int leftInt = left.item().evaluate();
            int rightInt = right.item().evaluate();

            return switch (op) {
                case EXPONENT -> (int) Math.pow(leftInt, rightInt);
                case TIMES -> leftInt * rightInt;
                case DIVIDE -> leftInt / rightInt;
                case MOD -> leftInt % rightInt;
                case PLUS -> leftInt + rightInt;
                case MINUS -> leftInt - rightInt;
            };
        }
    }

    record PronounExpression(Player speaker, boolean firstPerson) implements Expression {
        @Override
        public int evaluate() {
            return 0;
            
        }

    }

}
