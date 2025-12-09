package com.compilers.edu.ast.elements;

import com.compilers.edu.exceptions.AstException;
import com.compilers.edu.interp.Stage;

/** A command given by an actor. */
public sealed interface Dialogue extends Statement {

    record NumberInStatement() implements Dialogue {}

    record NumberOutStatement() implements Dialogue {}

    record CharInStatement() implements Dialogue {}
    
    record CharOutStatement() implements Dialogue {}

    record SendForthStatement(Expression value) implements Dialogue {}
        
    record ComparisonStatement(Expression left, BoolOp op, Expression right) implements Dialogue {}

    record ConditionalStatement(boolean executeIfTrue, Dialogue thenDo) implements Dialogue {}

    record GoToStatement(long loc) implements Dialogue {}

    record GetTheeStatement(long loc, long numArgs) implements Dialogue {
        /**
         * Default record constructor, but throws an AstException if numArgs is larger than MAX_ARGS
         * @param loc The location to get thyself too
         * @param numArgs The number of args to accompany thyself
         */
        public GetTheeStatement(long loc, long numArgs) {
            if (numArgs > Stage.MAX_ARGS) {
                throw new AstException("Cannot have more than "+Stage.MAX_ARGS+" arguments");
            }
            this.loc = loc;
            this.numArgs = numArgs;
        }
    }
    
    record RememberStatement() implements Dialogue {}

    record RecallStatement() implements Dialogue {}

    record AssignStatement(boolean toSelf, Expression value) implements Dialogue {}

}
