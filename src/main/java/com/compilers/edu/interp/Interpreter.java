package com.compilers.edu.interp;

import java.io.IOException;
import java.util.List;

import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.Dialogue;
import com.compilers.edu.ast.elements.Expression;
import com.compilers.edu.ast.elements.Expression.BinaryExpression;
import com.compilers.edu.ast.elements.Expression.FunctionCallExpression;
import com.compilers.edu.ast.elements.Expression.LiteralExpression;
import com.compilers.edu.ast.elements.Expression.PlayerExpression;
import com.compilers.edu.ast.elements.Expression.PronounExpression;
import com.compilers.edu.ast.elements.Expression.UnaryExpression;
import com.compilers.edu.ast.elements.StageDirection;
import com.compilers.edu.exceptions.InterpretationException;
import com.compilers.edu.exceptions.StagingException;
import com.compilers.edu.util.Author;
import com.compilers.edu.util.LocationMaker;
import com.compilers.edu.util.Player;

public class Interpreter {
    private final Stage stage;
    private final Play play;
    private boolean globalBool;
    private long location;
    private final Author AUTHOR = Author.INSTANCE;

    public Interpreter(Play play) {
        this.play = play;
        stage = new Stage();
        globalBool = false;
        location = LocationMaker.FIRST;
    }

    public void interpret() throws IOException {
        do {
            location = interpretScene(location);
        } while (location > -1);
    }

    private long interpretScene(long sceneLoc) {
        Scene scene = play.sceneAt(sceneLoc);
        long lineNum = LocationMaker.line(location);
        List<Line> lines = scene.lines();
        for (int i = (int) lineNum - 1; i < lines.size(); i++) {
            Line line = lines.get(i);
            location = LocationMaker.withLine(location, i + 1);
            AUTHOR.saveUpdates();
            long nextLoc = interpretLine(line);
            if (nextLoc != -1) {
                return nextLoc;
            }
        }
        return play.nextScene(location);
    }

    private long interpretLine(Line line) {
        long stmtNum = LocationMaker.statement(location);
        for (var stmt : line.stmts()) {
            location = LocationMaker.withStatement(location, stmtNum);
            AUTHOR.saveUpdates();
            long goTo = switch (stmt) {
                case Dialogue dialogue        -> interpretDialogue(dialogue, line.speaker());
                case StageDirection direction -> interpretDirection(direction);
            };
            if (goTo != -1) {
                return goTo;
            } 
            stmtNum++;
        }
        return -1;
    }

    private long interpretDialogue(Dialogue dialogue, Player speaker) {
        Player partner = stage.getOther(speaker, location);
        return switch (dialogue) {
            case Dialogue.ConditionalStatement cond -> {
                if (globalBool == cond.executeIfTrue()) {
                    yield interpretDialogue(cond.thenDo(), speaker);
                }
                yield -1;
            }
            case Dialogue.GoToStatement gts -> {
                yield gts.loc();
            }
            case Dialogue.GetTheeStatement gt -> {
                AUTHOR.setVal(play.nextLine(location));
                yield gt.loc();
            }
            // ---- All other cases yield -1 ----
            case Dialogue.NumberInStatement _ -> {
                long newVal = Long.parseLong(IO.readln("\nEnter number: "));
                partner.setVal(newVal);
                yield -1;
            }
            case Dialogue.NumberOutStatement _ -> {
                long val = partner.getVal();
                IO.println(val);
                yield -1;
            }
            case Dialogue.CharInStatement _ -> {
                String s = IO.readln("\nEnter character: ");
                partner.setVal(s.charAt(0));
                yield -1;
            }
            case Dialogue.CharOutStatement _ -> {
                long intVal = partner.getVal();
                IO.print((char) intVal);
                yield -1;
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
                yield -1;
            }
            case Dialogue.RememberStatement _ -> {
                partner.remember();
                yield -1;
            }
            case Dialogue.RecallStatement _ -> {
                partner.recall();
                yield -1;
            }
            case Dialogue.AssignStatement as -> {
                Player target = as.toSelf() ? speaker : partner;
                long value = interpExp(as.value(), speaker);
                target.setVal(value);
                yield -1;
            }
        };
    }

    private long interpExp(Expression value, Player speaker) {
        return switch (value) {
            case LiteralExpression lit -> lit.value();
            case UnaryExpression une -> {
                long operand = interpExp(une.operand(), speaker);
                yield switch (une.op()) {
                    case SQUARE -> operand * operand;
                    case ROOT -> (long) Math.sqrt(operand);
                    case CUBE -> (long) Math.pow(operand, 3);
                    case TWICE -> operand * 2;
                    case THRICE -> operand * 3;
                    case SPAWN -> interpExp(une.operand(), speaker);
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
                if (speaker == null) {
                    throw new InterpretationException("Pronoun was null", location);
                }
                if (prn.firstPerson()) {
                    yield speaker.getVal();
                }
                yield stage.getOther(speaker, location).getVal();
            }
            case PlayerExpression plr -> plr.player().getVal();
            case FunctionCallExpression fce -> {
                AUTHOR.setVal(location);

                long oldLine = LocationMaker.line(location);
                location = LocationMaker.withLine(location, 1);
                interpretScene(fce.loc());
                location = LocationMaker.withLine(location, oldLine);

                long returnVal = AUTHOR.getVal();
                AUTHOR.recall();
                yield returnVal;
            }
        };
    }

    private long interpretDirection(StageDirection direction) {
        return switch (direction) {
            case StageDirection.Enter (List<Player> entering) -> {
                for (Player player : entering) {
                    stage.add(player, location);
                }
                yield -1;
            }
            case StageDirection.Exit (Player exiting) -> {
                Player player = exiting;
                stage.remove(player, location);
                yield -1;
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
                yield -1;
            }
            case StageDirection.ExitPursued (Expression returnVal) -> {
                try {
                    long retLoc = AUTHOR.getVal();
                    AUTHOR.recall();
                    AUTHOR.setVal(interpExp(returnVal, null));
                    yield retLoc;
                } catch (Exception e) {
                    throw new StagingException("Curtain call without anywhere to go next!", location);
                }
            }
            case StageDirection.Curtains _ -> {
                try {
                    long retLoc = AUTHOR.getVal();
                    AUTHOR.recall();
                    yield retLoc;
                } catch (Exception e) {
                    throw new StagingException("Curtain call without anywhere to go next!", location);
                }
            }
        };
    }    
}
