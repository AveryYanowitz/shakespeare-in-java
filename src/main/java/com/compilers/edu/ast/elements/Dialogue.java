package com.compilers.edu.ast.elements;

import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

/** A command given by an actor. */
public sealed interface Dialogue extends Statement {
    void execute(Player... targets);

    record IntInStatement() implements Dialogue {
        @Override
        public void execute(Player... targets) {
            if (targets.length != 1) {
                throw new RuntimeException("Cannot input on multiple players");
            }
            int i = Integer.parseInt(IO.readln("Input an integer: "));
            targets[0].setVal(i);
        }
    }

    record IntOutStatement() implements Dialogue {
        @Override
        public void execute(Player... targets) {
            if (targets.length != 1) {
                throw new RuntimeException("Cannot output on multiple players");
            }
            IO.println(targets[0].getVal());
        }
    }

    record CharInStatement() implements Dialogue {
        @Override
        public void execute(Player... targets) {
            if (targets.length != 1) {
                throw new RuntimeException("Cannot input on multiple players");
            }
            char ch = IO.readln("Input a char: ").charAt(0);
            targets[0].setVal((int) ch);
        }
    }
    
    record CharOutStatement() implements Dialogue {
        @Override
        public void execute(Player... targets) {
            if (targets.length != 1) {
                throw new RuntimeException("Cannot output on multiple players");
            }
            IO.println((char) targets[0].getVal());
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
        public void execute(Player... targets) {
            if (targets.length != 1) {
                throw new RuntimeException("Cannot push on multiple players");
            }            
            targets[0].remember();
        }
    }

    record PopStatement() implements Dialogue {
        @Override
        public void execute(Player... targets) {
            if (targets.length != 1) {
                throw new RuntimeException("Cannot pop on multiple players");
            }            
            targets[0].recall();
        }
    }

    record AssignStatement(Tagged<Expression> value) implements Dialogue {
        @Override
        public void execute(Player... targets) {
            if (targets.length != 1) {
                throw new RuntimeException("Cannot assign to multiple players");
            }            
            int i = value.item().evaluate();
            targets[0].setVal(i);
        }
    }
    
}
