package com.compilers.edu.ast.elements;

import java.util.List;

import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

/** A command given by an actor. */
public sealed interface Sentence extends Element {
    void execute(); // TODO: decide how I feel about this

    record IntInStatement(Player target) implements Sentence {
        @Override
        public void execute() {
            int i = Integer.parseInt(IO.readln("Input an integer: "));

            target.pop();
            target.push(i);
        }
    }

    record IntOutStatement(Player target) implements Sentence {
        @Override
        public void execute() {
            IO.println(target.peek());
        }
    }

    record CharInStatement(Player target) implements Sentence {
        @Override
        public void execute() {
            char ch = IO.readln("Input a char: ").charAt(0);

            target.pop();
            target.push((int) ch);
        }
    }
    
    record CharOutStatement(Player target) implements Sentence {

        @Override
        public void execute() {
            int pk = target.peek();
            IO.println((char) pk);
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
    record Enter(List<Player> players) implements Sentence {
        @Override
        public void execute() {
            for (Player player : players) {
                player.enter();
            }
        }
    }

    record Exit(List<Player> players) implements Sentence {
        @Override
        public void execute() {
            for (Player player : players) {
                player.exit();
            }
        }
    }

    record PushStatement(Player target, Tagged<Expression> value) implements Sentence {
        @Override
        public void execute() {
            target.push(value.item().evaluate());
        }
    }

    record PopStatement(Player target) implements Sentence {
        @Override
        public void execute() {
            target.pop();
        }
    }

    record AssignStatement(Player target, Tagged<Expression> value) implements Sentence {
        @Override
        public void execute() {
            int i = value.item().evaluate();
            target.pop();
            target.push(i);
        }
    }
    
}
