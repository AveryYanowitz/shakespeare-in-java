package com.compilers.edu.build_ast;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.antlr.v4.runtime.tree.TerminalNode;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ShakespeareParser.ActContext;
import com.compilers.edu.ShakespeareParser.BinaryOpExpressionContext;
import com.compilers.edu.ShakespeareParser.CharInputSentenceContext;
import com.compilers.edu.ShakespeareParser.CharOutputSentenceContext;
import com.compilers.edu.ShakespeareParser.ComparisonTestSentenceContext;
import com.compilers.edu.ShakespeareParser.ConstantExpressionContext;
import com.compilers.edu.ShakespeareParser.CurtainsLineContext;
import com.compilers.edu.ShakespeareParser.DialogueLineContext;
import com.compilers.edu.ShakespeareParser.EnterLineContext;
import com.compilers.edu.ShakespeareParser.EqualityTestSentenceContext;
import com.compilers.edu.ShakespeareParser.ExeuntLineContext;
import com.compilers.edu.ShakespeareParser.ExitLineContext;
import com.compilers.edu.ShakespeareParser.ExitPursuedLineContext;
import com.compilers.edu.ShakespeareParser.FirstPersonContext;
import com.compilers.edu.ShakespeareParser.GetTheeActSentenceContext;
import com.compilers.edu.ShakespeareParser.GetTheeSceneSentenceContext;
import com.compilers.edu.ShakespeareParser.GotoActSentenceContext;
import com.compilers.edu.ShakespeareParser.GotoSceneSentenceContext;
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
import com.compilers.edu.ast.elements.BoolOp;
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

public class AstBuilder {
    private static RomanNumeral actNum, sceneNum, lineNum, statementNum;
    private static Map<String, Player> cast;
    private static Map<String, Integer> valenceMap;
    private static Set<String> determiners;

    public static Play buildPlay(ShakespeareParser.PlayContext pc) throws IOException {
        valenceMap = new HashMap<>();
        determiners = Set.of("the", "an", "a", "your", "thy", "my", "his", "her", "their", "that", "those", "this", "these");
        FileUtil.addFromCsv("src/lib/bonus.csv", valenceMap);
        FileUtil.addFromCsv("src/lib/afinn.csv", valenceMap);

        actNum = RomanNumeral.ONE;
        lineNum = RomanNumeral.ONE;
        sceneNum = RomanNumeral.ONE;
        statementNum = RomanNumeral.ONE;

        cast = new HashMap<>();
        for (var playerDecl : pc.dramatis_personae().character_decl()) {
            String name = playerDecl.words().getText();
            try {
                cast.put(name, new Player(name));
            } catch (IllegalArgumentException e) {
                throw new AstException(e.getMessage());
            }
        }

        Map<RomanNumeral, Act> acts = new HashMap<>();

        for (ActContext actCtx : pc.act()) {
            try {
                Act act = buildAct(actCtx);
                acts.put(actNum, act);
                actNum = actNum.plusOne();
            } catch (ParseException e) {
                throw new AstException(e.getMessage());
            }
        }

        return new Play(cast, acts);
    }

    private static Act buildAct(ActContext actCtx) throws ParseException {
        String numeralTxt = actCtx.act_decl().ROMAN_NUMERAL().getText();
        verify(actNum, numeralTxt, "Act");

        Map<RomanNumeral, Scene> scenes = new HashMap<>();
        sceneNum = RomanNumeral.ONE;
        for (SceneContext sceneCtx : actCtx.scene()) {
            Scene scene = buildScene(sceneCtx);
            scenes.put(sceneNum,scene );
            sceneNum = sceneNum.plusOne();
        }

        return new Act(scenes);
    }

    private static Scene buildScene(SceneContext sceneCtx) throws ParseException {
        String numeralTxt = sceneCtx.scene_decl().ROMAN_NUMERAL().getText();
        verify(sceneNum, numeralTxt,"Scene");

        List<Line> lines = new ArrayList<>();
        
        lineNum = RomanNumeral.ONE;
        for (LineContext lineCtx : sceneCtx.line()) {
            lines.add(buildLine(lineCtx));
            lineNum = lineNum.plusOne();
        }
        lineNum = RomanNumeral.blank();
        return new Scene(lines);
    }

    private static Line buildLine(LineContext lineCtx) {
        List<Statement> stmts = new ArrayList<>();
        Player speaker = null;
        Location loc = getCurrentLoc();

        statementNum = RomanNumeral.ONE;
        switch (lineCtx) {
            case DialogueLineContext dlc -> {
                speaker = buildPlayer(dlc.words(), loc, true);
                for (SentenceContext sentence : dlc.sentence()) {
                    stmts.add(buildDialogue(sentence, speaker));
                    statementNum = statementNum.plusOne();
                }
            }
            case EnterLineContext elc -> {
                List<Player> entering = new ArrayList<>();
                for (WordsContext nameCtx : elc.words()) {
                    Player plyr = buildPlayer(nameCtx, loc, false);
                    entering.add(plyr);
                }
                stmts.add(new StageDirection.Enter(entering)); // speaker stays null
            }
            case ExitLineContext elc -> {
                Player exiting = buildPlayer(elc.words(), loc, true);
                stmts.add(new StageDirection.Exit(exiting)); // speaker stays null
            }
            case ExitPursuedLineContext eplc -> {
                Expression retExp = buildExp(eplc.integer(), loc);
                stmts.add(new StageDirection.ExitPursued(retExp)); // speaker stays null
            }
            case ExeuntLineContext _ ->
                stmts.add(new StageDirection.Exeunt()); // speaker stays null
            
            case CurtainsLineContext _ ->
                stmts.add(new StageDirection.Curtains()); // speaker stays null
            
            default -> throw new InvalidElementException(lineCtx.getText(), LineContext.class);
        };

        statementNum = RomanNumeral.blank();
        return new Line(stmts, speaker);
    }

    private static Dialogue buildDialogue(SentenceContext sentence, Player speaker) {
        return switch(sentence) {
            case IntegerInputSentenceContext _ -> new Dialogue.NumberInStatement();
            case CharInputSentenceContext _ -> new Dialogue.CharInStatement();
            case IntegerOutputSentenceContext _ -> new Dialogue.NumberOutStatement();
            case CharOutputSentenceContext _ -> new Dialogue.CharOutStatement();
            case PushSentenceContext _ -> new Dialogue.RememberStatement();
            case PopSentenceContext _ -> new Dialogue.RecallStatement();
            case VarAssignmentSentenceContext vas -> {
                boolean toSelf = vas.person() instanceof FirstPersonContext;
                Expression value = buildExp(vas.integer(), getCurrentLoc());
                yield new Dialogue.AssignStatement(toSelf, value);
            }
            case EqualityTestSentenceContext eqt -> {
                Expression left = buildExp(eqt.integer(0), getCurrentLoc());
                Expression right = buildExp(eqt.integer(1), getCurrentLoc());

                BoolOp op = BoolOp.EQ;
                if (eqt.NOT() != null) {
                    op = BoolOp.NEQ;
                }
                yield new Dialogue.ComparisonStatement(left, op, right);
            }
            case ComparisonTestSentenceContext alt -> {
                Expression left = buildExp(alt.integer(0), getCurrentLoc());
                Expression right = buildExp(alt.integer(1), getCurrentLoc());

                String adjective = alt.WORD().getText();
                boolean lessThan = valenceOf(adjective) < 0;
                boolean isNegated = (alt.NOT() != null);

                BoolOp op = BoolOp.getOp(lessThan, isNegated);
                yield new Dialogue.ComparisonStatement(left, op, right);
            }
            case IfSentenceContext ifs -> {
                boolean executeIfTrue = ifs.iff() instanceof IfSoExpressionContext;
                Dialogue thenDo = buildDialogue(ifs.sentence(), speaker);
                yield new Dialogue.ConditionalStatement(executeIfTrue, thenDo);
            }
            case GotoActSentenceContext gta -> {
                String numString = gta.ROMAN_NUMERAL().getText();
                try {
                    RomanNumeral actNum = new RomanNumeral(numString);
                    Location loc = new Location(actNum, RomanNumeral.ONE, RomanNumeral.ONE, RomanNumeral.ONE);
                    yield new Dialogue.GoToStatement(loc);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case GotoSceneSentenceContext gts -> {
                String numString = gts.ROMAN_NUMERAL().getText();
                try {
                    RomanNumeral sceneNum = new RomanNumeral(numString);
                    Location loc = new Location(actNum, sceneNum, RomanNumeral.ONE, RomanNumeral.ONE);
                    yield new Dialogue.GoToStatement(loc);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case GetTheeActSentenceContext gta -> {
                String numString = gta.ROMAN_NUMERAL().getText();
                try {
                    RomanNumeral actNum = new RomanNumeral(numString);
                    Location loc = new Location(actNum, RomanNumeral.ONE, RomanNumeral.ONE, RomanNumeral.ONE);
                    yield new Dialogue.GetTheeStatement(loc);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case GetTheeSceneSentenceContext gts -> {
                String numString = gts.ROMAN_NUMERAL().getText();
                try {
                    RomanNumeral sceneNum = new RomanNumeral(numString);
                    Location loc = new Location(actNum, sceneNum, RomanNumeral.ONE, RomanNumeral.ONE);
                    yield new Dialogue.GetTheeStatement(loc);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            default -> {
                String sentenceType = sentence.getClass().getSimpleName();
                throw new InvalidElementException(sentenceType, Dialogue.class);
            }
        };
    }

    private static Expression buildExp(IntegerContext integer, Location loc) {
        return switch (integer) {
            case BinaryOpExpressionContext aec -> {
                BinOp op = BinOp.convertBinary(aec.binary_op(), loc);
                Expression left = buildExp(aec.integer(0), loc);
                Expression right = buildExp(aec.integer(1), loc);
                yield new Expression.BinaryExpression(left, op, right);
            }
            case UnaryOpExpressionContext aec -> {
                Expression left = buildExp(aec.integer(), loc);
                UnaryOp expType = UnaryOp.convertUnary(aec.unary_op(), loc);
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
                long val = evalLiteral(words, valence);
                yield new Expression.LiteralExpression(val);
            }
            default -> null;
        };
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
        if (valenceObj == null) {
            IO.println("WARNING: '"+word+"' not found; treating as positive");
            return 1;
        } else {
            return valenceObj;
        }
    }

    private static long evalLiteral(List<TerminalNode> allWords, int valence) {
        long numAdjectives = allWords.size() - 1; // exclude final word (since that determined valence)
        for (TerminalNode terminalNode : allWords) {
            String txt = terminalNode.getText().toLowerCase();
            if (determiners.contains(txt)) {
                numAdjectives--; // determiners aren't adjectives, and thus shouldn't be counted
            }
        }
        return (long) (valence * Math.pow(2, numAdjectives));
    }

    private static Location getCurrentLoc() {
        return new Location(actNum, sceneNum, lineNum, statementNum);
    }

    private static void verify(RomanNumeral expected, String actual, String whatAmIVerifying) {
        if (!expected.stringVal().equals(actual)) {
            throw new AstException("Expected "+whatAmIVerifying+" numeral "+expected+" but found "+actual);
        }
    }

}
