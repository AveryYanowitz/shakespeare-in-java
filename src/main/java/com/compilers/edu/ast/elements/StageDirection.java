package com.compilers.edu.ast.elements;

import java.util.List;

import com.compilers.edu.util.Player;

public sealed interface StageDirection extends Statement {
    void follow();
    
    record Enter(List<Player> entering) implements StageDirection {
        @Override
        public void follow() {
            for (Player player : entering) {
                player.enter();
            }
        }
    }

    record Exit(List<Player> exiting, boolean isExeunt) implements StageDirection {
        @Override
        public void follow() {
            for (Player player : exiting) {
                player.exit();
            }
        }
    }
}
