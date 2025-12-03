package com.compilers.edu.interp;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EmptyStackException;
import java.util.List;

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
import com.compilers.edu.util.Locator;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.StageCrew;

public class Interpreter {
    private final Stage stage;
    private final Play play;
    private final Deque<Boolean> boolStack;
    /** The only time AUTHOR can have setVal() or recall() 
     * called on it are in interpretDialogue, interpretStageDirection,
     * and function calls:
     * 
     * <p> 1. Procedure calls [should set, recall, step 3]
     * <p> 2. Go-tos [should recall, set, return]
     * <p> 3. ALL dialogue [should end with recall, set]
     * <p> 4. Function calls [should set, step 5, recall]
     * <p> 5. Exit-pursued [should recall, set, return]
     * <p> 6. ALL stage directions [should end with recall, set]
     */
    private final StageCrew AUTHOR       = StageCrew.AUTHOR;
    private final StageCrew GREEK_CHORUS = StageCrew.GREEK_CHORUS;

    public Interpreter(Play play) {
        this.play = play;
        stage = new Stage();
        boolStack = new ArrayDeque<>();
        AUTHOR.setVal(Locator.FIRST);
    }

    public void interpret() throws IOException {
        long authorVal;
        do {
            interpretUntilReturn();
            authorVal = AUTHOR.getVal();
        } while (authorVal > -1);
    }

    private void interpretUntilReturn() {
        boolean isReturnStmt;
        do {            
            long thisLoc = AUTHOR.getVal();    
            if (thisLoc == -1) {
                break;
            }
            
            Player speaker = play.lineAt(thisLoc).speaker();
            Statement stmt = play.stmtAt(thisLoc);

            isReturnStmt = switch (stmt) {
                case Dialogue dialogue        -> interpretDialogue(dialogue, speaker);
                case StageDirection direction -> interpretDirection(direction);
            };

        } while (!isReturnStmt && AUTHOR.size() > 0);
    }

    private boolean interpretDialogue(Dialogue dialogue, Player speaker) {
        long location = AUTHOR.getVal();
        
        Player partner = stage.getOther(speaker, location);
        switch (dialogue) {
            case Dialogue.GetTheeStatement gth -> {
                AUTHOR.setVal(gth.loc());
                interpretUntilReturn();
                AUTHOR.recall();
            }
            case Dialogue.GoToStatement gts -> {
                AUTHOR.replaceTop(gts.loc());
                return false;
            }
            case Dialogue.ConditionalStatement cond -> {
                boolean bool = boolStack.pop();
                if (bool == cond.executeIfTrue()) {
                    return interpretDialogue(cond.thenDo(), speaker);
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

                boolean result = switch(cmp.op()) {
                    case EQ -> leftVal == rightVal;
                    case NEQ -> leftVal != rightVal;
                    case LT -> leftVal < rightVal;
                    case GT -> leftVal > rightVal;
                    case LTE -> leftVal <= rightVal;
                    case GTE -> leftVal >= rightVal;
                };
                boolStack.push(result);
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
            case Dialogue.SendForthStatement _ -> throw new UnsupportedOperationException(); // TODO
        }

        long nextLoc = play.nextStmt(location);
        AUTHOR.replaceTop(nextLoc);
        return false;
    }

    private boolean interpretDirection(StageDirection direction) {
        long location = AUTHOR.getVal();
        boolean isReturnStmt = false;
        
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
            case StageDirection.Exeunt _ -> stage.removeAll();
            case StageDirection.Curtains _ -> isReturnStmt = true;
            case StageDirection.ExitPursued (Expression returnVal) -> {
                try {
                    AUTHOR.replaceTop(interpExp(returnVal, null));
                    return true;
                } catch (EmptyStackException e) {
                    throw new StagingException("Exiting while pursued, with nowhere to go next!", location);
                }
            }
        }

        AUTHOR.replaceTop(play.nextStmt(location));
        return isReturnStmt;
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

                interpretUntilReturn();

                long returnVal = AUTHOR.getVal();
                AUTHOR.recall(); // remove return value from stack
                yield returnVal;
            }
        };
    }
}
