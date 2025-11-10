package com.compilers.edu.main;

import java.io.IOException;
import java.util.Map;

import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.build_ast.AstBuilder;
import com.compilers.edu.file_reading.FileUtil;
import com.compilers.edu.util.RomanNumeral;

public class AstMain {
    public static void main(String[] args) throws RecognitionException, IOException {
        CommonTokenStream tokStream = FileUtil.tokensFromInput();
        ShakespeareParser parser = new ShakespeareParser(tokStream);
        Play play = AstBuilder.buildPlay(parser.play());

        IO.println(play.cast());
        IO.println();
        for (var act : play.scriptWithUids().entrySet()) {
            printAct(act.getKey(), act.getValue());
            IO.println("");
        }
    }

    private static void printAct(RomanNumeral num, Act act) {
        IO.println("Act "+num+":");

        for (var entry : act.scenes().entrySet()) {
            IO.println("Scene "+entry.getKey());
            Map<RomanNumeral, Line> lines = entry.getValue().lines();
            for (var lineEntry : lines.entrySet()) {
                IO.print("Line ");
                IO.print(lineEntry.getKey());
                IO.print(": ");
                IO.println(lineEntry.getValue());
            }
            IO.println("");
        }

    }
    
}
