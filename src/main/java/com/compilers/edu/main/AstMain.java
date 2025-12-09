package com.compilers.edu.main;

import java.io.IOException;
import java.util.List;

import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.build_ast.AstBuilder;
import com.compilers.edu.file_reading.FileUtil;
import com.compilers.edu.locations.RomanNumeral;

public class AstMain {
    public static void main(String[] args) throws RecognitionException, IOException {
        CommonTokenStream tokStream = FileUtil.tokensFromInput();
        ShakespeareParser parser = new ShakespeareParser(tokStream);
        Play play = AstBuilder.buildPlay(parser.play());

        IO.println(play.cast());
        IO.println();
        for (var act : play.script().entrySet()) {
            long actLong = act.getKey();
            printAct(new RomanNumeral(actLong), act.getValue());
            IO.println("");
        }
    }

    private static void printAct(RomanNumeral num, Act act) {
        IO.println("Act "+num+":");

        for (var entry : act.scenes().entrySet()) {
            IO.println("Scene "+entry.getKey());
            List<Line> lines = entry.getValue().lines();

            int i = 1;
            for (var line : lines) {
                IO.print("Line "+i+":");
                IO.println(line);
                i++;
            }
            IO.println("");
        }

    }
    
}
