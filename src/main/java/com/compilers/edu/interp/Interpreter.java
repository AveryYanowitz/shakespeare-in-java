package com.compilers.edu.interp;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.build_ast.AstBuilder;

public class Interpreter {
    public static void interpret(ShakespeareParser.PlayContext pc) {
        Play play = AstBuilder.buildPlay(pc);
        
    }
}
