package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

/** A command given by an actor. */
public sealed interface Dialogue extends Statement {
    void execute(Player target);

    record IntInStatement() implements Dialogue {
        @Override
        public void execute(Player target) {
            int i = Integer.parseInt(IO.readln("Input an integer: "));
            target.setVal(i);
        }
    }

    record IntOutStatement() implements Dialogue {
        @Override
        public void execute(Player target) {
            IO.println(target.getVal());
        }
    }

    record CharInStatement() implements Dialogue {
        @Override
        public void execute(Player target) {
            char ch = IO.readln("Input a char: ").charAt(0);
            target.setVal((int) ch);
        }
    }
    
    record CharOutStatement() implements Dialogue {
        @Override
        public void execute(Player target) {
            IO.println((char) target.getVal());
        }
    }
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

    record PushStatement() implements Dialogue {
        @Override
        public void execute(Player target) {
            target.remember();
        }
    }

    record PopStatement() implements Dialogue {
        @Override
        public void execute(Player target) {
            target.recall();
        }
    }

    record AssignStatement(boolean toSelf, Tagged<Expression> value) implements Dialogue {
        @Override
        public void execute(Player target) {
            int i = value.item().evaluate();
            target.setVal(i);
        }
    }

}
