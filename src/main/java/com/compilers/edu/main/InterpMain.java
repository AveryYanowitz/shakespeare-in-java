package com.compilers.edu.main;

import java.io.IOException;

import org.antlr.v4.runtime.CommonTokenStream;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.build_ast.AstBuilder;
import com.compilers.edu.file_reading.FileUtil;
import com.compilers.edu.interp.Interpreter;

public class InterpMain {
    public static void main(String[] args) throws IOException {
        CommonTokenStream tokStream = FileUtil.tokensFromInput();
        ShakespeareParser parser = new ShakespeareParser(tokStream);
        Play play = AstBuilder.buildPlay(parser.play());

        Interpreter interp = new Interpreter(play);
        interp.interpret();
    }
}
