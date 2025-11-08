package com.compilers.edu.build_ast;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ShakespeareParser.ActContext;
import com.compilers.edu.ShakespeareParser.BinaryOpExpressionContext;
import com.compilers.edu.ShakespeareParser.CharInputSentenceContext;
import com.compilers.edu.ShakespeareParser.CharOutputSentenceContext;
import com.compilers.edu.ShakespeareParser.ConstantExpressionContext;
import com.compilers.edu.ShakespeareParser.CubeExpressionContext;
import com.compilers.edu.ShakespeareParser.DialogueLineContext;
import com.compilers.edu.ShakespeareParser.EnterLineContext;
import com.compilers.edu.ShakespeareParser.ExeuntLineContext;
import com.compilers.edu.ShakespeareParser.ExitLineContext;
import com.compilers.edu.ShakespeareParser.FirstPersonContext;
import com.compilers.edu.ShakespeareParser.IntegerContext;
import com.compilers.edu.ShakespeareParser.IntegerInputSentenceContext;
import com.compilers.edu.ShakespeareParser.IntegerOutputSentenceContext;
import com.compilers.edu.ShakespeareParser.LineContext;
import com.compilers.edu.ShakespeareParser.PersonExpressionContext;
import com.compilers.edu.ShakespeareParser.PhraseContext;
import com.compilers.edu.ShakespeareParser.PopSentenceContext;
import com.compilers.edu.ShakespeareParser.PushSentenceContext;
import com.compilers.edu.ShakespeareParser.RootExpressionContext;
import com.compilers.edu.ShakespeareParser.SceneContext;
import com.compilers.edu.ShakespeareParser.SentenceContext;
import com.compilers.edu.ShakespeareParser.SquareExpressionContext;
import com.compilers.edu.ShakespeareParser.UnaryOpExpressionContext;
import com.compilers.edu.ShakespeareParser.VarAssignmentSentenceContext;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.Dialogue;
import com.compilers.edu.ast.elements.Expression;
import com.compilers.edu.ast.elements.Operator;
import com.compilers.edu.ast.elements.StageDirection;
import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;
import com.github.fracpete.romannumerals4j.RomanNumeralFormat;

public class AstBuilder {
    private static RomanNumeralFormat _formatter;
    private static String actNum, sceneNum;
    private static int lineNum, sentenceNum;
    private static Map<String, Player> cast;

    public static Play buildPlay(ShakespeareParser.PlayContext pc) {
        _formatter = new RomanNumeralFormat();
        actNum = sceneNum = "";
        lineNum = sentenceNum = 1;

        cast = new HashMap<>();
        for (var playerDecl : pc.dramatis_personae().character_decl()) {
            String name = playerDecl.phrase(0).getText();
            try {
                cast.put(name, new Player(name));
            } catch (IllegalArgumentException e) {
                throw new AstException(e.getMessage());
            }
        }

        List<Tagged<Act>> acts = new ArrayList<>();
        for (ActContext actCtx : pc.act()) {
            try {
                acts.add(buildAct(actCtx));
            } catch (ParseException e) {
                throw new AstException(e.getMessage());
            }
        }

        return new Play(cast, acts);
    }

    private static Tagged<Act> buildAct(ActContext actCtx) throws ParseException {
        actNum = actCtx.act_decl().ROMAN_NUMERAL().getText();

        List<Tagged<Scene>> scenes = new ArrayList<>();
        for (SceneContext sceneCtx : actCtx.scene()) {
            scenes.add(buildScene(sceneCtx));
        }

        Act act = new Act(actNum, scenes);

        return _tag(act);
    }

    private static Tagged<Scene> buildScene(SceneContext sceneCtx) throws ParseException {
        sceneNum = sceneCtx.scene_decl().ROMAN_NUMERAL().getText();

        List<Tagged<Line>> lines = new ArrayList<>();
        
        lineNum = 1;
        for (LineContext lineCtx : sceneCtx.line()) {
            lines.add(buildLine(lineCtx));
            lineNum++;
        }

        Scene scene = new Scene(sceneNum, lines);
        return _tag(scene);
    }

    private static Tagged<Line> buildLine(LineContext lineCtx) {
        List<Tagged<? extends Statement>> stmts = new ArrayList<>();
        Player speaker = null;
        Location loc = getCurrentLoc();

        switch (lineCtx) {
            case DialogueLineContext lns -> {
                speaker = buildPlayer(lns.phrase(), loc, true);

                sentenceNum = 1;
                for (SentenceContext sentence : lns.sentence()) {
                    stmts.add(buildDialogue(sentence, speaker));
                    sentenceNum++;
                }
            }
            case EnterLineContext ens -> {
                List<Player> entering = new ArrayList<>();
                for (PhraseContext nameCtx : ens.phrase()) {
                    Player plyr = buildPlayer(nameCtx, loc, false);
                    entering.add(plyr);
                }
                // speaker stays null
                stmts.add(_tag(new StageDirection.Enter(entering)));
            }
            case ExitLineContext exs -> {
                Player exiting = buildPlayer(exs.phrase(), loc, true);
                StageDirection.Exit exit = new StageDirection.Exit(List.of(exiting), false);

                // speaker stays null
                stmts.add(_tag(exit));            
            }
            case ExeuntLineContext _ -> {
                List<Player> leaving = new ArrayList<>(cast.values());
                StageDirection.Exit exeunt = new StageDirection.Exit(leaving, true);

                // speaker stays null
                stmts.add(_tag(exeunt));
            }
            default -> throw new UnsupportedOperationException("Unexpected line type "+lineCtx.getClass().getSimpleName());
        };

        return _tag(new Line(stmts, speaker), loc);
    }

    private static Tagged<Dialogue> buildDialogue(SentenceContext sentence, Player speaker) {
        Location loc = getCurrentLoc();
        return _tag(switch(sentence) {
            case IntegerInputSentenceContext _ -> new Dialogue.IntInStatement();
            case CharInputSentenceContext _ -> new Dialogue.CharInStatement();
            case IntegerOutputSentenceContext _ -> new Dialogue.IntOutStatement();
            case CharOutputSentenceContext _ -> new Dialogue.CharOutStatement();
            case PushSentenceContext _ -> new Dialogue.PushStatement();
            case PopSentenceContext _ -> new Dialogue.PopStatement();
            case VarAssignmentSentenceContext vas -> {
                boolean toSelf = vas.person() instanceof FirstPersonContext;
                Tagged<Expression> value = buildExp(vas.integer());
                yield new Dialogue.AssignStatement(toSelf, value);
            }
            default -> { // TODO: make this throw an exception
                IO.println("WARNING: Unexpected statement type "+sentence.getClass().getSimpleName());
                yield null;
            }
        }, loc);
    }

    private static Tagged<Expression> buildExp(IntegerContext integer) {
        return _tag(switch (integer) {
            case BinaryOpExpressionContext aec -> {
                Operator op = Operator.convertOp(aec.binary_op());
                Tagged<Expression> left = buildExp(aec.integer(0));
                Tagged<Expression> right = buildExp(aec.integer(0));
                yield new Expression.BinaryExpression(left, op, right);
            }
            case UnaryOpExpressionContext aec -> {
                Tagged<Expression> left = buildExp(aec.integer());
                double power = switch(aec.unary_op()) {
                    case SquareExpressionContext _ -> 2;
                    case CubeExpressionContext _ -> 3;
                    case RootExpressionContext _ -> 0.5;
                    default -> throw new UnsupportedOperationException();
                };
                Tagged<Expression> powerExp = _tag(new Expression.ExponentExpression(power));
                yield new Expression.BinaryExpression(left, Operator.EXPONENT, powerExp);
            }
            case PersonExpressionContext pec -> new Expression.PronounExpression(pec.person() instanceof FirstPersonContext);
            case ConstantExpressionContext cec -> {
                String text = cec.getText();
                int length = text.split(" ").length; // TODO: Add valence
                yield new Expression.LiteralExpression(length);
            }
            default -> null;
        });
    }

    private static Player buildPlayer(PhraseContext ctx, Location loc, boolean onstage) {
        String name = ctx.getText();
        Player player = cast.get(name);
        if (player == null) {
            throw new AstException("Undeclared player "+name, loc);
        }
        return player;
    }

    // ---- Helper funcs ----
    private static <T> Tagged<T> _tag(T item) {
        return new Tagged<T>(item, getCurrentLoc());
    }

    private static <T> Tagged<T> _tag(T item, Location loc) {
        return new Tagged<T>(item, loc);
    }

    private static Location getCurrentLoc() {
        String lineStr = _formatter.format(lineNum);
        String sentenceStr = _formatter.format(sentenceNum);
        return new Location(actNum, sceneNum, lineStr, sentenceStr);
    }

}
