package com.compilers.edu.interp;

import java.io.IOException;
import java.util.Map;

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
import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;

public class Interpreter {
    private static Stage stage;
    private static Play play;
    private static boolean globalBool;

    public static void interpretPlay(Play playToInterpret) throws IOException {
        stage = new Stage();
        play = playToInterpret;
        globalBool = false;

        Map<RomanNumeral, Act> script = play.scriptWithUids();
        for (var entry : script.entrySet()) {
            Location currentLoc = Location.blank().withAct(entry.getKey());
            interpretAct(currentLoc, entry.getValue());
        }
    }

    private static void interpretAct(Location loc, Act act) {
        for (var entry : act.scenes().entrySet()) {
            Location sceneLoc = loc.withScene(entry.getKey());
            interpretScene(sceneLoc, entry.getValue());
        }        
    }

    private static void interpretScene(Location loc, Scene tag) {
        Scene scene = tag;
        for (var lineEntry : scene.lines().entrySet()) {
            Location lineLoc = loc.withLine(lineEntry.getKey());
            Line line = lineEntry.getValue();
            for (var stmtEntry : line.stmts().entrySet()) {
                Location entryLoc = lineLoc.withStatement(stmtEntry.getKey());
                Statement stmt = stmtEntry.getValue();

                switch (stmt) {
                    case null -> { // TODO: remove this once I figure out go-tos
                        IO.println(stmt);
                    }
                    case Dialogue dialogue -> {
                        interpretDialogue(dialogue, entryLoc, line.speaker());
                    }
                    case StageDirection direction -> {
                        interpretDirection(direction, entryLoc);
                    }
                }
            }
        }
    }

    private static void interpretDialogue(Dialogue dialogue, Location loc, Player speaker) {
        Player partner = stage.getOther(speaker, loc);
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
                IO.print((char) intVal);
            }
            case Dialogue.ComparisonStatement cmp -> {
                int leftVal = interpExp(loc, cmp.left(), speaker);
                int rightVal = interpExp(loc, cmp.right(), speaker);
                globalBool = switch(cmp.op()) {
                    case EQ -> leftVal == rightVal;
                    case NEQ -> leftVal != rightVal;
                    case LT -> leftVal < rightVal;
                    case GT -> leftVal > rightVal;
                    case LTE -> leftVal <= rightVal;
                    case GTE -> leftVal >= rightVal;
                };
            }
            case Dialogue.ConditionalStatement cond -> {
                if (globalBool == cond.executeIfTrue()) {
                    interpretDialogue(cond.thenDo(), loc, speaker);
                }
            }
            case Dialogue.GoToStatement gts -> {
                throw new UnsupportedOperationException();
            }
            case Dialogue.RememberStatement _ -> {
                partner.remember();
            }
            case Dialogue.RecallStatement _ -> {
                partner.recall();
            }
            case Dialogue.AssignStatement as -> {
                Player target = as.toSelf() ? speaker : partner;
                int value = interpExp(loc, as.value(), speaker);
                target.setVal(value);
            }
        }
    }

    private static int interpExp(Location loc, Expression value, Player speaker) {
        return switch (value) {
            case LiteralExpression lit -> lit.value();
            case UnaryExpression une -> {
                int operand = interpExp(loc, une.operand(), speaker);
                yield switch (une.op()) {
                    case SQUARE -> operand * operand; // this is what Math.pow does anyway, may as well skip the call
                    case ROOT -> (int) Math.sqrt(operand);
                    case CUBE -> (int) Math.pow(operand, 3);
                    case TWICE -> operand * 2;
                    case THRICE -> operand * 3;
                };
            }
            case BinaryExpression bin -> {
                int left = interpExp(loc, bin.left(), speaker);
                int right = interpExp(loc, bin.right(), speaker);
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
                yield stage.getOther(speaker, loc).getVal();
            }
            case PlayerExpression plr -> plr.player().getVal();
        };
    }

    private static void interpretDirection(StageDirection direction, Location loc) {
        switch (direction) {
            case StageDirection.Enter enter -> {
                for (Player player : enter.entering()) {
                    stage.add(player, loc);
                }
            }
            case StageDirection.Exit exit -> {
                Player player = exit.exiting();
                stage.remove(player, loc);
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
            }
        }
    }    
}
