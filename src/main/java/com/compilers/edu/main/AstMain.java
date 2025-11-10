package com.compilers.edu.main;

import java.io.IOException;

import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.build_ast.AstBuilder;
import com.compilers.edu.file_reading.FileUtil;
import com.compilers.edu.util.Tagged;

public class AstMain {
    public static void main(String[] args) throws RecognitionException, IOException {
        CommonTokenStream tokStream = FileUtil.tokensFromInput();
        ShakespeareParser parser = new ShakespeareParser(tokStream);
        Play play = AstBuilder.buildPlay(parser.play());

        IO.println(play.cast());
        IO.println();
        for (var act : play.script()) {
            printAct(act);
        }
    }

    private static void printAct(Tagged<Act> act) {
        IO.println("Act "+act.loc().act()+":");

        for (var sceneTag : act.item().scenes()) {
            Scene s = sceneTag.item();
            for (var ltag : s.lines()) {
                IO.println(ltag.item());
            }
        }

    }
    
}
