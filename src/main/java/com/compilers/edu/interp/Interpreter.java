package com.compilers.edu.interp;

import java.io.IOException;

import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.Dialogue;
import com.compilers.edu.ast.elements.Expression;
import com.compilers.edu.ast.elements.Expression.BinaryExpression;
import com.compilers.edu.ast.elements.Expression.LiteralExpression;
import com.compilers.edu.ast.elements.Expression.PlayerExpression;
import com.compilers.edu.ast.elements.Expression.PronounExpression;
import com.compilers.edu.ast.elements.Expression.UnaryExpression;
import com.compilers.edu.ast.elements.StageDirection;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

public class Interpreter {
    private static Stage stage;

    public static void interpretPlay(Play play) throws IOException {
        stage = new Stage();
        
        for (Tagged<Act> taggedAct : play.script()) {
            Act act = taggedAct.item();
            for (Tagged<Scene> taggedScene : act.scenes()) {
                interpretScene(taggedScene);
            }
        }

    }

    private static void interpretScene(Tagged<Scene> tag) {
        // Location loc = tag.loc(); // TODO: improve error handling so that loc is useful
        Scene scene = tag.item();

        for (Tagged<Line> lineTag : scene.lines()) {
            Line line = lineTag.item();
            for (var statement : line.stmts()) {
                switch (statement.item()) {
                    case null -> { // TODO: remove this once i figure out go-tos
                        IO.println(statement);
                    }
                    case Dialogue dialogue -> {
                        interpretDialogue(dialogue, line.speaker());
                    }
                    case StageDirection direction -> {
                        interpretDirection(direction);
                    }
                }
            }
        }

    }

    private static void interpretDialogue(Dialogue dialogue, Player speaker) {
        Player partner = stage.getOther(speaker);
        switch (dialogue) {
            case Dialogue.IntInStatement _ -> {
                int newVal = Integer.parseInt(IO.readln("Enter integer: "));
                partner.setVal(newVal);
            }
            case Dialogue.IntOutStatement _ -> {
                int val = partner.getVal();
                IO.print(val);
            }
            case Dialogue.CharInStatement _ -> {
                String s = IO.readln("Enter character: ");
                partner.setVal(s.charAt(0));
            }
            case Dialogue.CharOutStatement _ -> {
                int intVal = partner.getVal();
                char charVal = unsignedCharCast(intVal);
                IO.print(charVal);
            }
            case Dialogue.RememberStatement _ -> {
                partner.remember();
            }
            case Dialogue.RecallStatement _ -> {
                partner.recall();
            }
            case Dialogue.AssignStatement as -> {
                Player target = as.toSelf() ? speaker : partner;
                int value = interpExp(as.value(), speaker);
                target.setVal(value);
            }
        }
    }

    private static int interpExp(Tagged<Expression> value, Player speaker) {
        return switch (value.item()) {
            case LiteralExpression lit -> lit.value();
            case UnaryExpression une -> {
                int operand = interpExp(une.operand(), speaker);
                yield switch (une.op()) {
                    case SQUARE -> operand * operand; // this is what Math.pow does anyway, may as well skip the call
                    case ROOT -> (int) Math.sqrt(operand);
                    case CUBE -> (int) Math.pow(operand, 3);
                    case TWICE -> operand * 2;
                    case THRICE -> operand * 3;
                };
            }
            case BinaryExpression bin -> {
                int left = interpExp(bin.left(), speaker);
                int right = interpExp(bin.right(), speaker);
                yield switch (bin.op()) {
                    case DIVIDE -> left / right;
                    case MINUS -> left - right;
                    case MOD -> left % right;
                    case PLUS -> left + right;
                    case TIMES -> left * right;
                };
            }
            case PronounExpression prn -> {
                if (prn.firstPerson()) {
                    yield speaker.getVal();
                }
                yield stage.getOther(speaker).getVal();
            }
            case PlayerExpression plr -> plr.player().getVal();
        };
    }

    private static void interpretDirection(StageDirection direction) {
        switch (direction) {
            case StageDirection.Enter enter -> {
                for (Player player : enter.entering()) {
                    stage.add(player);
                    // IO.println("Entering "+player.getName());
                }
            }
            case StageDirection.Exit exit -> {
                Player player = exit.exiting();
                stage.remove(player);
                // IO.println("Exiting "+player.getName());
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
            }
        }
    }

    private static char unsignedCharCast(int i) {
        if (i > 0) {
            return (char) i;
        }
        int first8Bits = i & 0b11111111;
        char ch = (char) first8Bits;
        return ch;
    }
}
