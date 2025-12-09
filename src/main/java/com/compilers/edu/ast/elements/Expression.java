package com.compilers.edu.ast.elements;

import com.compilers.edu.exceptions.AstException;
import com.compilers.edu.interp.Player;
import com.compilers.edu.interp.Stage;

public sealed interface Expression {

    record LiteralExpression(long value) implements Expression {}

    record UnaryExpression(Expression operand, UnaryOp op) implements Expression {}

    record BinaryExpression(Expression left, BinOp op, Expression right) implements Expression {}

    record PronounExpression(boolean firstPerson) implements Expression {}

    record PlayerExpression(Player player) implements Expression {}

    record FunctionCallExpression(long loc, long numArgs) implements Expression {
        /**
         * Default record constructor, but throws an AstException if numArgs is larger than MAX_ARGS
         * @param loc The location of the callee
         * @param numArgs The number of args it's called with
         */

        public FunctionCallExpression(long loc, long numArgs) {
            if (numArgs > Stage.MAX_ARGS) {
                throw new AstException("Cannot have more than "+Stage.MAX_ARGS+" arguments");
            }
            this.loc = loc;
            this.numArgs = numArgs;
        }
    }

    record EnsembleMemberExpression(int ordinal) implements Expression {}

}
