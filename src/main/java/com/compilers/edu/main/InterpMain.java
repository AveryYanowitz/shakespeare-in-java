package com.compilers.edu.main;

import java.io.IOException;

import org.antlr.v4.runtime.CommonTokenStream;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.build_ast.AstBuilder;
import com.compilers.edu.file_reading.FileInput;
import com.compilers.edu.interp.Interpreter;

public class InterpMain {
    private static final String DIRBASE = "src/main/resources/";
    public static void main(String[] args) throws IOException {
        String[] files = (args.length > 0) ?
                            args
                            : new String[]{"hello.spl"};

        for (String file : files) {
            CommonTokenStream stream = FileInput.tokensFromFile(DIRBASE, file);
            ShakespeareParser parser = new ShakespeareParser(stream);
            
            Play play = AstBuilder.buildPlay(parser.play());
            Interpreter.interpretPlay(play);
        }    
    }
}
