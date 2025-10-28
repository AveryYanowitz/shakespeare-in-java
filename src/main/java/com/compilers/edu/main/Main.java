package com.compilers.edu.main;

import java.io.IOException;
import java.util.List;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;
import org.antlr.v4.runtime.tree.Tree;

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
            // prettyPrint(stream, lexer.getVocabulary());

            ShakespeareParser parser = new ShakespeareParser(stream);
            printTreeString(parser.program());
        }
    }

    public static void prettyPrint(CommonTokenStream stream, Vocabulary vocab) {
        List<Token> tokens = stream.getTokens();
        for (Token tk : tokens) {
            String type = vocab.getSymbolicName(tk.getType());
            IO.println(type+" "+tk.getText());
        }
    }

    public static void printTreeString(Tree tree) {
        if (tree != null) {
            StringBuilder sb = new StringBuilder();
            _buildTreeString(sb, "", 0, tree);
            System.out.println(sb.toString());
        } else {
            System.out.println("<>");
        }
    }

    private static void _buildTreeString(StringBuilder sb, String parentPrefix,
                                    int childNum, Tree treeNode) {
        final int TAB = 4;
        Object payload = treeNode.getPayload();

        String nextPrefix = _nextPrefix(parentPrefix, childNum);
        sb.append("[");
        sb.append(nextPrefix);
        sb.append("] ");

        if (payload instanceof Token tk) {
            sb.append(tk.getText());
        } else {
            sb.append(_removeContextSuffix(payload));
        }
        sb.append('\n');

        for (int i = 0; i < treeNode.getChildCount(); i++) {           
            sb.repeat(' ', 1 + TAB*nextPrefix.length());
            Tree child = treeNode.getChild(i);
            _buildTreeString(sb, nextPrefix, i, child);
        }
    }

    private static String _removeContextSuffix(Object payload) {
        if (payload == null) {
            return "null";
        }
        String className = payload.getClass().getSimpleName();
        int occurrence = className.lastIndexOf("Context");
        if (occurrence != -1) {
            return className.substring(0, occurrence);
        }
        return className;
    }

    private static String _nextPrefix(String parentPrefix, int childNum) {
        String next = Integer.toString(childNum);
        if (parentPrefix.isEmpty()) {
            return next;
        }
        return parentPrefix + "." + next;
    }
}
