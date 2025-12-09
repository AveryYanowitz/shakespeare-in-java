package com.compilers.edu.ast.elements;

import java.util.List;

import com.compilers.edu.interp.Player;

public sealed interface StageDirection extends Statement {    
    record Enter(List<Player> entering) implements StageDirection {}

    record Exit(Player exiting) implements StageDirection {}

    record ExitPursued(Expression returnVal) implements StageDirection {}

    record Exeunt() implements StageDirection {}

    record Curtains() implements StageDirection {}
}
