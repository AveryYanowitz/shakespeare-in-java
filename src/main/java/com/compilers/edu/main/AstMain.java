package com.compilers.edu.main;

import java.io.IOException;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.compilers.edu.ShakespeareLexer;
import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.build_ast.AstBuilder;

public class AstMain {
    private static final String DIRBASE = "src/main/resources/";
    public static void main(String[] args) throws IOException {
        String[] files = (args.length > 0) ?
                            args
                            : new String[]{"full.spl"};

        for (String file : files) {
            CharStream in = CharStreams.fromFileName(DIRBASE + file);
            ShakespeareLexer lexer = new ShakespeareLexer(in);
            CommonTokenStream stream = new CommonTokenStream(lexer);
            stream.fill();
            ShakespeareParser parser = new ShakespeareParser(stream);
            
            Play play = AstBuilder.buildPlay(parser.play());
            System.out.println(play.cast());
            System.out.println();
            for (var act : play.script()) {
                printAct(act.item());
            }
        }

    }

    private static void printAct(Act act) {
        System.out.println("Act "+act.numeral()+":");

        for (var tag : act.scenes()) {
            Scene s = tag.item();
            for (var ltag : s.lines()) {
                System.out.println(ltag.item());
            }
        }

    }
    
}
