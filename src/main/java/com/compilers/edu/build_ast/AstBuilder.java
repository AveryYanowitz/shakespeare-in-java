package com.compilers.edu.build_ast;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.antlr.v4.runtime.tree.TerminalNode;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ShakespeareParser.ActContext;
import com.compilers.edu.ShakespeareParser.BinaryOpExpressionContext;
import com.compilers.edu.ShakespeareParser.CharInputSentenceContext;
import com.compilers.edu.ShakespeareParser.CharOutputSentenceContext;
import com.compilers.edu.ShakespeareParser.ComparisonTestSentenceContext;
import com.compilers.edu.ShakespeareParser.ConstantExpressionContext;
import com.compilers.edu.ShakespeareParser.DialogueLineContext;
import com.compilers.edu.ShakespeareParser.EnterLineContext;
import com.compilers.edu.ShakespeareParser.EqualityTestSentenceContext;
import com.compilers.edu.ShakespeareParser.ExeuntLineContext;
import com.compilers.edu.ShakespeareParser.ExitLineContext;
import com.compilers.edu.ShakespeareParser.FirstPersonContext;
import com.compilers.edu.ShakespeareParser.IfSentenceContext;
import com.compilers.edu.ShakespeareParser.IfSoExpressionContext;
import com.compilers.edu.ShakespeareParser.IntegerContext;
import com.compilers.edu.ShakespeareParser.IntegerInputSentenceContext;
import com.compilers.edu.ShakespeareParser.IntegerOutputSentenceContext;
import com.compilers.edu.ShakespeareParser.LineContext;
import com.compilers.edu.ShakespeareParser.PersonExpressionContext;
import com.compilers.edu.ShakespeareParser.PopSentenceContext;
import com.compilers.edu.ShakespeareParser.PushSentenceContext;
import com.compilers.edu.ShakespeareParser.SceneContext;
import com.compilers.edu.ShakespeareParser.SentenceContext;
import com.compilers.edu.ShakespeareParser.UnaryOpExpressionContext;
import com.compilers.edu.ShakespeareParser.VarAssignmentSentenceContext;
import com.compilers.edu.ShakespeareParser.WordsContext;
import com.compilers.edu.ShakespeareParser.ZeroExpressionContext;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.BinOp;
import com.compilers.edu.ast.elements.Dialogue;
import com.compilers.edu.ast.elements.Expression;
import com.compilers.edu.ast.elements.StageDirection;
import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.ast.elements.UnaryOp;
import com.compilers.edu.exceptions.AstException;
import com.compilers.edu.exceptions.InvalidElementException;
import com.compilers.edu.file_reading.FileUtil;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;
import com.compilers.edu.util.Tagged;

public class AstBuilder {
    private static RomanNumeral actNum, sceneNum, lineNum, sentenceNum;
    private static Map<String, Player> cast;
    private static Map<String, Integer> valenceMap;

    public static Play buildPlay(ShakespeareParser.PlayContext pc) throws IOException {
        valenceMap = new HashMap<>();
        FileUtil.addFromCsv("src/lib/bonus.csv", valenceMap);
        FileUtil.addFromCsv("src/lib/afinn.csv", valenceMap);

        actNum = sceneNum = lineNum = sentenceNum = RomanNumeral.blank();

        cast = new HashMap<>();
        for (var playerDecl : pc.dramatis_personae().character_decl()) {
            String name = playerDecl.words().getText();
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
        actNum = new RomanNumeral(actCtx.act_decl().ROMAN_NUMERAL().getText());

        List<Tagged<Scene>> scenes = new ArrayList<>();
        for (SceneContext sceneCtx : actCtx.scene()) {
            scenes.add(buildScene(sceneCtx));
        }

        Act act = new Act(scenes);

        return _tag(act);
    }

    private static Tagged<Scene> buildScene(SceneContext sceneCtx) throws ParseException {
        sceneNum = new RomanNumeral(sceneCtx.scene_decl().ROMAN_NUMERAL().getText());

        List<Tagged<Line>> lines = new ArrayList<>();
        
        lineNum = new RomanNumeral(1);
        for (LineContext lineCtx : sceneCtx.line()) {
            lines.add(buildLine(lineCtx));
            lineNum = lineNum.plusOne();
        }

        Scene scene = new Scene(lines);
        return _tag(scene);
    }

    private static Tagged<Line> buildLine(LineContext lineCtx) {
        List<Tagged<? extends Statement>> stmts = new ArrayList<>();
        Player speaker = null;
        Location loc = getCurrentLoc();

        sentenceNum = new RomanNumeral(1);
        switch (lineCtx) {
            case DialogueLineContext dlc -> {
                speaker = buildPlayer(dlc.words(), loc, true);

                for (SentenceContext sentence : dlc.sentence()) {
                    stmts.add(buildDialogue(sentence, speaker));
                    sentenceNum = sentenceNum.plusOne();
                }
            }
            case EnterLineContext elc -> {
                List<Player> entering = new ArrayList<>();
                for (WordsContext nameCtx : elc.words()) {
                    Player plyr = buildPlayer(nameCtx, loc, false);
                    entering.add(plyr);
                }
                // speaker stays null
                stmts.add(_tag(new StageDirection.Enter(entering)));
            }
            case ExitLineContext elc -> {
                Player exiting = buildPlayer(elc.words(), loc, true);
                // speaker stays null
                stmts.add(_tag(new StageDirection.Exit(exiting)));
            }
            case ExeuntLineContext _ -> {
                // speaker stays null
                stmts.add(_tag(new StageDirection.Exeunt()));
            }
            default -> throw new InvalidElementException(lineCtx.getText(), LineContext.class);
        };
        sentenceNum = new RomanNumeral(1);

        return _tag(new Line(stmts, speaker), loc);
    }

    private static Tagged<Dialogue> buildDialogue(SentenceContext sentence, Player speaker) {
        Location loc = getCurrentLoc();
        return _tag(switch(sentence) {
            case IntegerInputSentenceContext _ -> new Dialogue.IntInStatement();
            case CharInputSentenceContext _ -> new Dialogue.CharInStatement();
            case IntegerOutputSentenceContext _ -> new Dialogue.IntOutStatement();
            case CharOutputSentenceContext _ -> new Dialogue.CharOutStatement();
            case PushSentenceContext _ -> new Dialogue.RememberStatement();
            case PopSentenceContext _ -> new Dialogue.RecallStatement();
            case VarAssignmentSentenceContext vas -> {
                boolean toSelf = vas.person() instanceof FirstPersonContext;
                Tagged<Expression> value = buildExp(vas.integer());
                yield new Dialogue.AssignStatement(toSelf, value);
            }
            case EqualityTestSentenceContext eqt -> {
                Tagged<Expression> left = buildExp(eqt.integer(0));
                Tagged<Expression> right = buildExp(eqt.integer(1));
                yield new Dialogue.EqualQu(left, right);
            }
            case ComparisonTestSentenceContext alt -> {
                Tagged<Expression> left = buildExp(alt.integer(0));
                Tagged<Expression> right = buildExp(alt.integer(1));

                String adjective = alt.WORD().getText();
                boolean lessThan = valenceOf(adjective) < 0;
                yield new Dialogue.ComparisonQu(left, right, lessThan);
            }
            case IfSentenceContext ifs -> {
                boolean executeIfTrue = ifs.iff() instanceof IfSoExpressionContext;
                Tagged<Dialogue> thenDo = buildDialogue(ifs.sentence(), speaker);
                yield new Dialogue.ConditionalStatement(executeIfTrue, thenDo);
            }
            default -> { // TODO: make this throw an exception once all statements are handled
                IO.println("WARNING: Unexpected statement type "+sentence.getClass().getSimpleName());
                yield null;
            }
        }, loc);
    }

    private static Tagged<Expression> buildExp(IntegerContext integer) {
        return _tag(switch (integer) {
            case BinaryOpExpressionContext aec -> {
                BinOp op = BinOp.convertBinary(aec.binary_op(), getCurrentLoc());
                Tagged<Expression> left = buildExp(aec.integer(0));
                Tagged<Expression> right = buildExp(aec.integer(1));
                yield new Expression.BinaryExpression(left, op, right);
            }
            case UnaryOpExpressionContext aec -> {
                Tagged<Expression> left = buildExp(aec.integer());
                UnaryOp expType = UnaryOp.convertUnary(aec.unary_op(), getCurrentLoc());
                yield new Expression.UnaryExpression(left, expType);
            }
            case PersonExpressionContext pec -> new Expression.PronounExpression(pec.person() instanceof FirstPersonContext);
            case ZeroExpressionContext _ -> new Expression.LiteralExpression(0);
            case ConstantExpressionContext cec -> {
                List<TerminalNode> words = cec.words().WORD();
                words.addAll(0, cec.words().THE());

                String lastWord = words.getLast().getText();
                if (cast.containsKey(lastWord)) {
                    yield new Expression.PlayerExpression(cast.get(lastWord));
                }

                int valence = valenceOf(lastWord);
                int val = evalLiteral(words, valence);
                yield new Expression.LiteralExpression(val);
            }
            default -> null;
        });
    }

    private static Player buildPlayer(WordsContext ctx, Location loc, boolean onstage) {
        String name = ctx.getText();
        Player player = cast.get(name);
        if (player == null) {
            throw new AstException("Undeclared player "+name, loc);
        }
        return player;
    }

    private static int valenceOf(String word) {
        Integer valenceObj = valenceMap.get(word);
        int valenceInt;
        if (valenceObj == null) {
            System.out.println("WARNING: '"+word+"' not found; treating as positive");
            valenceInt = 1;
        } else {
            valenceInt = valenceObj;
        }

        return valenceInt;
    }

    private static int evalLiteral(List<TerminalNode> allWords, int valence) {
        int numAdjectives = allWords.size() - 2; // exclude middle word & determiner
        return (int) (valence * Math.pow(2, numAdjectives));
    }

    // ---- Helper funcs ----
    private static <T> Tagged<T> _tag(T item) {
        return new Tagged<T>(item, getCurrentLoc());
    }

    private static <T> Tagged<T> _tag(T item, Location loc) {
        return new Tagged<T>(item, loc);
    }

    private static Location getCurrentLoc() {
        return new Location(actNum, sceneNum, lineNum, sentenceNum);
    }

}
