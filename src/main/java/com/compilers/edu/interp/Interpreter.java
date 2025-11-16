package com.compilers.edu.interp;

import java.io.IOException;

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
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;

public class Interpreter {
    private final Stage stage;
    private final Play play;
    private boolean globalBool;
    private Location location;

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
        RomanNumeral lineNum = RomanNumeral.ONE;
        for (var line : scene.lines()) {
            location = location.withLine(lineNum);
            Location nextLoc = interpretLine(line);
            if (nextLoc != null) {
                return nextLoc;
            }
            lineNum = lineNum.plusOne();
        }
        return play.nextScene(location);
    }

    private Location interpretLine(Line line) {
        RomanNumeral sceneNum = RomanNumeral.ONE;
        for (var stmt : line.stmts()) {
            location = location.withStatement(sceneNum);
            switch (stmt) {
                case Dialogue dialogue -> {
                    Location goTo = interpretDialogue(dialogue, line.speaker());
                    if (goTo != null) {
                        return goTo;
                    }
                }
                case StageDirection direction -> {
                    interpretDirection(direction);
                }
            };
            sceneNum = sceneNum.plusOne();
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
            // ---- All other cases yield null ----
            case Dialogue.IntInStatement _ -> {
                int newVal = Integer.parseInt(IO.readln("\nEnter integer: "));
                partner.setVal(newVal);
                yield null;
            }
            case Dialogue.IntOutStatement _ -> {
                int val = partner.getVal();
                IO.println(val);
                yield null;
            }
            case Dialogue.CharInStatement _ -> {
                String s = IO.readln("\nEnter character: ");
                partner.setVal(s.charAt(0));
                yield null;
            }
            case Dialogue.CharOutStatement _ -> {
                int intVal = partner.getVal();
                IO.print((char) intVal);
                yield null;
            }
            case Dialogue.ComparisonStatement cmp -> {
                int leftVal = interpExp(cmp.left(), speaker);
                int rightVal = interpExp(cmp.right(), speaker);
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
                int value = interpExp(as.value(), speaker);
                target.setVal(value);
                yield null;
            }
            default -> throw new UnsupportedOperationException();
        };
    }

    private int interpExp(Expression value, Player speaker) {
        return switch (value) {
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
                yield stage.getOther(speaker, location).getVal();
            }
            case PlayerExpression plr -> plr.player().getVal();
        };
    }

    private void interpretDirection(StageDirection direction) {
        switch (direction) {
            case StageDirection.Enter enter -> {
                for (Player player : enter.entering()) {
                    stage.add(player, location);
                }
            }
            case StageDirection.Exit exit -> {
                Player player = exit.exiting();
                stage.remove(player, location);
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
            }
            default -> throw new UnsupportedOperationException();
        }
    }    
}
