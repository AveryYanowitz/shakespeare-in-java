package com.compilers.edu.interp;

import java.io.IOException;
import java.util.List;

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
import com.compilers.edu.exceptions.StagingException;
import com.compilers.edu.util.Author;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;

public class Interpreter {
    private final Stage stage;
    private final Play play;
    private boolean globalBool;
    private Location location;
    private final Author AUTHOR = Author.INSTANCE;

    public Interpreter(Play play) {
        this.play = play;
        stage = new Stage();
        globalBool = false;
        location = new Location(RomanNumeral.ONE);
    }

    public void interpret() throws IOException {
        Scene scene = null;
        do {
            scene = play.sceneAt(location);
            location = interpretScene(scene);
        } while (location != null);
    }

    private Location interpretScene(Scene scene) {
        RomanNumeral lineNum = location.line();
        List<Line> lines = scene.lines();
        for (int i = (int) (lineNum.longVal() - 1); i < lines.size(); i++) {
            Line line = lines.get(i);
            location = location.withLine(lineNum);
            AUTHOR.saveUpdates();
            Location nextLoc = interpretLine(line);
            if (nextLoc != null) {
                return nextLoc;
            }
            lineNum = lineNum.plusOne();
        }
        return play.nextScene(location);
    }

    private Location interpretLine(Line line) {
        RomanNumeral stmtNum = location.statement();
        for (var stmt : line.stmts()) {
            location = location.withStatement(stmtNum);
            AUTHOR.saveUpdates();
            Location goTo = switch (stmt) {
                case Dialogue dialogue        -> interpretDialogue(dialogue, line.speaker());
                case StageDirection direction -> interpretDirection(direction);
            };
            if (goTo != null) {
                return goTo;
            } 
            stmtNum = stmtNum.plusOne();
        }
        return null;
    }

    private Location interpretDialogue(Dialogue dialogue, Player speaker) {
        Player partner = stage.getOther(speaker, location);
        return switch (dialogue) {
            case Dialogue.ConditionalStatement cond -> {
                if (globalBool == cond.executeIfTrue()) {
                    yield interpretDialogue(cond.thenDo(), speaker);
                }
                yield null;
            }
            case Dialogue.GoToStatement gts -> {
                yield gts.loc();
            }
            case Dialogue.GetTheeStatement gt -> {
                AUTHOR.setVal(play.nextLine(location).toLong());
                yield gt.loc();
            }
            // ---- All other cases yield null ----
            case Dialogue.NumberInStatement _ -> {
                long newVal = Long.parseLong(IO.readln("\nEnter number: "));
                partner.setVal(newVal);
                yield null;
            }
            case Dialogue.NumberOutStatement _ -> {
                long val = partner.getVal();
                IO.println(val);
                yield null;
            }
            case Dialogue.CharInStatement _ -> {
                String s = IO.readln("\nEnter character: ");
                partner.setVal(s.charAt(0));
                yield null;
            }
            case Dialogue.CharOutStatement _ -> {
                long intVal = partner.getVal();
                IO.print((char) intVal);
                yield null;
            }
            case Dialogue.ComparisonStatement cmp -> {
                long leftVal = interpExp(cmp.left(), speaker);
                long rightVal = interpExp(cmp.right(), speaker);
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
                long value = interpExp(as.value(), speaker);
                target.setVal(value);
                yield null;
            }
        };
    }

    private long interpExp(Expression value, Player speaker) {
        return switch (value) {
            case LiteralExpression lit -> lit.value();
            case UnaryExpression une -> {
                long operand = interpExp(une.operand(), speaker);
                yield switch (une.op()) {
                    case SQUARE -> operand * operand; // this is what Math.pow does anyway, may as well skip the call
                    case ROOT -> (long) Math.sqrt(operand);
                    case CUBE -> (long) Math.pow(operand, 3);
                    case TWICE -> operand * 2;
                    case THRICE -> operand * 3; 
                };
            }
            case BinaryExpression bin -> {
                long left = interpExp(bin.left(), speaker);
                long right = interpExp(bin.right(), speaker);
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
                yield stage.getOther(speaker, location).getVal();
            }
            case PlayerExpression plr -> plr.player().getVal();
        };
    }

    private Location interpretDirection(StageDirection direction) {
        return switch (direction) {
            case StageDirection.Enter enter -> {
                for (Player player : enter.entering()) {
                    stage.add(player, location);
                }
                yield null;
            }
            case StageDirection.Exit exit -> {
                Player player = exit.exiting();
                stage.remove(player, location);
                yield null;
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
                yield null;
            }
            case StageDirection.Curtains _ -> {
                try {
                    Location retVal = Location.fromLong(AUTHOR.getVal());
                    AUTHOR.recall();
                    yield retVal;
                } catch (Exception e) {
                    throw new StagingException("Curtain call without anywhere to go next!", location);
                }
            }
            default -> throw new UnsupportedOperationException(); // TODO
        };
    }    
}
