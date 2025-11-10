package com.compilers.edu.main;

import java.util.List;

import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;
import org.antlr.v4.runtime.tree.Tree;

import com.compilers.edu.ShakespeareLexer;
import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.file_reading.FileUtil;

public class LexParseMain {
    /* TODO: Because of how modes work in ANTLR, the tokens "Act" and "Scene" can't
    occur outside of act/scene declarations, including in comments, which may be
    worth fixing eventually. */
    
    public static void main(String[] args) {
        CommonTokenStream tokStream = FileUtil.tokensFromInput();
        // prettyPrint(tokStream);
        ShakespeareParser parser = new ShakespeareParser(tokStream);
        printTreeString(parser.play());
    }

    public static void prettyPrint(CommonTokenStream stream) {
        List<Token> tokens = stream.getTokens();
        Vocabulary vocab = ShakespeareLexer.VOCABULARY;
        for (Token tk : tokens) {
            String type = vocab.getSymbolicName(tk.getType());
            IO.println(type+" "+tk.getText());
        }
    }

    public static void printTreeString(Tree tree) {
        if (tree != null) {
            Vocabulary vocab = ShakespeareLexer.VOCABULARY;
            StringBuilder sb = new StringBuilder();
            _buildTreeString(sb, 0, 0, tree, vocab);
            IO.println(sb.toString());
        } else {
            IO.println("<>");
        }
    }

    private static void _buildTreeString(StringBuilder sb, int depth, int childNum, Tree treeNode, Vocabulary vocab) {
        final int TAB = 4;
        Object payload = treeNode.getPayload();

        sb.append("[ ] ");

        _addNodeToSb(sb, payload, vocab);
        sb.append('\n');

        for (int i = 0; i < treeNode.getChildCount(); i++) {           
            sb.repeat(' ', 1 + TAB*depth);
            Tree child = treeNode.getChild(i);
            _buildTreeString(sb, depth + 1, i, child, vocab);
        }
    }

    private static void _addNodeToSb(StringBuilder sb, Object payload, Vocabulary vocab) {
        switch (payload) {
            case null -> {
                sb.append("null");
            }
            case Token tk -> {
                int type = tk.getType();
                sb.append(vocab.getDisplayName(type));
                sb.append(" ");
                sb.append(tk.getText());
            }
            case RuleContext rc -> {
                String className = rc.getClass().getSimpleName();
                int occurrence = className.lastIndexOf("Context");
                if (occurrence != -1) {
                    className = className.substring(0, occurrence);
                }
                sb.append(className);
            }
            default -> {
                throw new UnsupportedOperationException(payload.getClass().getSimpleName());
            }
        }
    }

}
