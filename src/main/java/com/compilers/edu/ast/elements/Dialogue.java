package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Tagged;

/** A command given by an actor. */
public sealed interface Dialogue extends Statement {

    record IntInStatement() implements Dialogue {}

    record IntOutStatement() implements Dialogue {}

    record CharInStatement() implements Dialogue {}
    
    record CharOutStatement() implements Dialogue {}
    /* TODO: figure out how to implement questions (and GOTOs)
        record EqQuestion(Tagged<Expression> left, Tagged<Expression> right, Tagged<Sentence> ifTrue) implements Sentence {
            @Override
            public void execute() {
                int leftVal = left.item().evaluate();
                int rightVal = right.item().evaluate();
                if (leftVal == rightVal) {
                    ifTrue.item().execute();
                }
            }
        }
        
        record GreaterQuestion(Tagged<Expression> left, Tagged<Expression> right, Tagged<Sentence> ifTrue) implements Sentence {
            @Override
            public void execute() {
                int leftVal = left.item().evaluate();
                int rightVal = right.item().evaluate();
                if (leftVal > rightVal) {
                    ifTrue.item().execute();
                }
            }
        }
        
        record NotEqQuestion(Tagged<Expression> left, Tagged<Expression> right, Tagged<Sentence> ifTrue) implements Sentence {
            @Override
            public void execute() {
                int leftVal = left.item().evaluate();
                int rightVal = right.item().evaluate();
                if (leftVal != rightVal) {
                    ifTrue.item().execute();
                }
            }
        }
        
        record LessThanQuestion(Tagged<Expression> left, Tagged<Expression> right, Tagged<Sentence> ifTrue) implements Sentence {
            @Override
            public void execute() {
                int leftVal = left.item().evaluate();
                int rightVal = right.item().evaluate();
                if (leftVal < rightVal) {
                    ifTrue.item().execute();
                }
            }
        }
    */

    record RememberStatement() implements Dialogue {}

    record RecallStatement() implements Dialogue {}

    record AssignStatement(boolean toSelf, Tagged<Expression> value) implements Dialogue {}

}
