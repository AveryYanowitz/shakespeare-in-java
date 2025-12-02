package com.compilers.edu.interp;

import java.io.IOException;
import java.util.List;

import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.elements.Dialogue;
import com.compilers.edu.ast.elements.Expression;
import com.compilers.edu.ast.elements.Expression.BinaryExpression;
import com.compilers.edu.ast.elements.Expression.FunctionCallExpression;
import com.compilers.edu.ast.elements.Expression.LiteralExpression;
import com.compilers.edu.ast.elements.Expression.PlayerExpression;
import com.compilers.edu.ast.elements.Expression.PronounExpression;
import com.compilers.edu.ast.elements.Expression.UnaryExpression;
import com.compilers.edu.ast.elements.StageDirection;
import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.exceptions.InterpretationException;
import com.compilers.edu.exceptions.StagingException;
import com.compilers.edu.util.Author;
import com.compilers.edu.util.LocationMaker;
import com.compilers.edu.util.Player;

public class Interpreter {
    private final Stage stage;
    private final Play play;
    private boolean globalBool;
    /** The only time AUTHOR can have setVal() or recall() 
     * called on it are in interpretDialogue and function calls:
     * 
     * <p> 1. Procedure calls [should set, recall, step 3]
     * <p> 2. Go-tos [should recall, set, return]
     * <p> 3. ALL cases [should end with recall, set]
     * 
     * <p> -----
     * 
     * <p> 4. Function calls [should set, step 5, recall, recall]
     * <p> 5. Exit-pursued [should set]
     */
    private final Author AUTHOR = Author.INSTANCE;

    public Interpreter(Play play) {
        this.play = play;
        stage = new Stage();
        globalBool = false;
        AUTHOR.setVal(LocationMaker.FIRST);
    }

    public void interpret() throws IOException {
        do {
            interpretScene();
        } while (AUTHOR.getVal() > -1);
    }

    private void interpretScene() {
        long nextLoc = AUTHOR.getVal();

        Player speaker = play.lineAt(nextLoc).speaker();
        Statement stmt = play.statementAt(nextLoc);
        switch (stmt) {
            case Dialogue dialogue        -> interpretDialogue(dialogue, speaker);
            case StageDirection direction -> interpretDirection(direction);
        }
        
    //     int lineIndex = (int) LocationMaker.line(sceneLoc) - 1;
    //     List<Line> lines = scene.lines();
    //     for (; lineIndex < lines.size(); lineIndex++) {
    //         interpretLine(lines.get(lineIndex));
    //     }
    }

    private void interpretLine(Line line) {
        for (var stmt : line.stmts()) {
            switch (stmt) {
                case Dialogue dialogue        -> interpretDialogue(dialogue, line.speaker());
                case StageDirection direction -> interpretDirection(direction);
            }
            if (stmt instanceof Dialogue.GoToStatement) {
                break;
            }
        }
    }

    private void interpretDialogue(Dialogue dialogue, Player speaker) {
        long location = AUTHOR.getVal();
        
        Player partner = stage.getOther(speaker, location);
        switch (dialogue) {
            case Dialogue.GetTheeStatement gth -> {
                AUTHOR.setVal(gth.loc());
                interpretScene();
                AUTHOR.recall();
            }
            case Dialogue.GoToStatement gts -> {
                AUTHOR.recall();
                AUTHOR.setVal(gts.loc());
                return;
            }
            case Dialogue.ConditionalStatement cond -> {
                if (globalBool == cond.executeIfTrue()) {
                    interpretDialogue(cond.thenDo(), speaker);
                }
            }
            case Dialogue.NumberInStatement _ -> {
                long newVal = Long.parseLong(IO.readln("\nEnter number: "));
                partner.setVal(newVal);
            }
            case Dialogue.NumberOutStatement _ -> {
                long val = partner.getVal();
                IO.println(val);
            }
            case Dialogue.CharInStatement _ -> {
                String s = IO.readln("\nEnter character: ");
                partner.setVal(s.charAt(0));
            }
            case Dialogue.CharOutStatement _ -> {
                long intVal = partner.getVal();
                IO.print((char) intVal);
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
            }
            case Dialogue.RememberStatement _ -> {
                partner.remember();
            }
            case Dialogue.RecallStatement _ -> {
                partner.recall();
            }
            case Dialogue.AssignStatement as -> {
                Player target = as.toSelf() ? speaker : partner;
                long value = interpExp(as.value(), speaker);
                target.setVal(value);
            }
        }

        AUTHOR.recall();
        AUTHOR.setVal(play.nextStatement(location));
    }

    private void interpretDirection(StageDirection direction) {
        long location = AUTHOR.getVal();
        switch (direction) {
            case StageDirection.Enter (List<Player> entering) -> {
                for (Player player : entering) {
                    stage.add(player, location);
                }
            }
            case StageDirection.Exit (Player exiting) -> {
                Player player = exiting;
                stage.remove(player, location);
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
            }
            case StageDirection.ExitPursued (Expression returnVal) -> {
                try {
                    AUTHOR.setVal(interpExp(returnVal, null));
                } catch (Exception e) {
                    throw new StagingException("Curtain call without anywhere to go next!", location);
                }
            }
            case StageDirection.Curtains _ -> {
                // try {
                //     AUTHOR.recall();
                // } catch (Exception e) {
                //     throw new StagingException("Curtain call without anywhere to go next!", location);
                // } TODO
            }
        }

        AUTHOR.recall();
        AUTHOR.setVal(play.nextStatement(location));
    }    

    private long interpExp(Expression value, Player speaker) {
        long location = AUTHOR.getVal();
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
                AUTHOR.setVal(fce.loc());

                long oldLine = LocationMaker.line(location);
                location = LocationMaker.withLine(location, 1);
                interpretScene();
                location = LocationMaker.withLine(location, oldLine);

                long returnVal = AUTHOR.getVal();
                AUTHOR.recall(); // remove return value from stack
                AUTHOR.recall(); // remove fce.loc() from stack
                yield returnVal;
            }
        };
    }
}
