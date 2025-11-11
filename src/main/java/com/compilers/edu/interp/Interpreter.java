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
    private final Stage stage;
    private final Play play;
    private boolean globalBool;

    public Interpreter(Play play) {
        this.play = play;
        stage = new Stage();
        globalBool = false;
    }

    public void interpret() throws IOException {
        Map<RomanNumeral, Act> script = play.scriptWithUids();
        for (var entry : script.entrySet()) {
            Location currentLoc = Location.blank().withAct(entry.getKey());
            interpretAct(currentLoc, entry.getValue());
        }
    }

    private void interpretAct(Location loc, Act act) {
        for (var entry : act.scenes().entrySet()) {
            Location sceneLoc = loc.withScene(entry.getKey());
            interpretScene(sceneLoc, entry.getValue());
        }        
    }

    private void interpretScene(Location loc, Scene tag) {
        Scene scene = tag;
        Location nextLoc = play.nextLine(loc);
        for (var lineEntry : scene.lines().entrySet()) {
            Location lineLoc = loc.withLine(lineEntry.getKey());
            Line line = lineEntry.getValue();
            interpretLine(lineLoc, line);
        }
    }

    private Location interpretLine(Location loc, Line line) {
        for (var stmtEntry : line.stmts().entrySet()) {
            Location entryLoc = loc.withStatement(stmtEntry.getKey());
            Statement stmt = stmtEntry.getValue();            
            switch (stmt) {
                case Dialogue dialogue -> {
                    Location goTo = interpretDialogue(dialogue, entryLoc, line.speaker());
                    if (goTo != null) {
                        return goTo;
                    }
                }
                case StageDirection direction -> {
                    interpretDirection(direction, entryLoc);
                }
            };
        }
        return play.nextLine(loc);
    }

    private Location interpretDialogue(Dialogue dialogue, Location loc, Player speaker) {
        Player partner = stage.getOther(speaker, loc);
        return switch (dialogue) {
            case Dialogue.ConditionalStatement cond -> {
                if (globalBool == cond.executeIfTrue()) {
                    yield interpretDialogue(cond.thenDo(), loc, speaker);
                }
                yield null;
            }
            case Dialogue.GoToStatement gts -> {
                yield gts.loc();
            }
            // ---- All other cases yield null ----
            case Dialogue.IntInStatement _ -> {
                int newVal = Integer.parseInt(IO.readln("Enter integer: "));
                partner.setVal(newVal);
                yield null;
            }
            case Dialogue.IntOutStatement _ -> {
                int val = partner.getVal();
                IO.print(val);
                yield null;
            }
            case Dialogue.CharInStatement _ -> {
                String s = IO.readln("Enter character: ");
                partner.setVal(s.charAt(0));
                yield null;
            }
            case Dialogue.CharOutStatement _ -> {
                int intVal = partner.getVal();
                IO.print((char) intVal);
                yield null;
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
                yield null;
            }
            case Dialogue.RememberStatement _ -> {
                partner.remember();
                yield null;
            }
            case Dialogue.RecallStatement _ -> {
                partner.recall();
                yield null;
            }
            case Dialogue.AssignStatement as -> {
                Player target = as.toSelf() ? speaker : partner;
                int value = interpExp(loc, as.value(), speaker);
                target.setVal(value);
                yield null;
            }
        };
    }

    private int interpExp(Location loc, Expression value, Player speaker) {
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

    private void interpretDirection(StageDirection direction, Location loc) {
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
