package com.compilers.edu.main;

import java.io.IOException;
import java.util.List;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonToken;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;

import com.compilers.edu.ShakespeareLexer;
import com.compilers.edu.ShakespeareParser;

public class Main {

    private static final String DIRBASE = "src/main/resources/";

    public static void main(String[] args) throws IOException {
        String[] files = (args.length > 0) ?
                            args
                            : new String[]{"test.spl"};

        for (String file : files){
            CharStream in = CharStreams.fromFileName(DIRBASE + file);
            ShakespeareLexer lexer = new ShakespeareLexer(in);
            CommonTokenStream stream = new CommonTokenStream(lexer);
            stream.fill();
            prettyPrint(stream, lexer.getVocabulary());
            // ShakespeareParser parser = new ShakespeareParser(tokens);
            // IO.println(parser.program().toStringTree());
        }
    }

    private static void prettyPrint(CommonTokenStream stream, Vocabulary vocab) {
        List<Token> tokens = stream.getTokens();
        for (Token tk : tokens) {
            String type = vocab.getSymbolicName(tk.getType());
            IO.println(type+" "+tk.getText());
        }
    }
}
