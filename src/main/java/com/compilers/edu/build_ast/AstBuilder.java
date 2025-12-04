package com.compilers.edu.build_ast;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ShakespeareParser.ActContext;
import com.compilers.edu.ShakespeareParser.ActExpressionContext;
import com.compilers.edu.ShakespeareParser.ArgsContext;
import com.compilers.edu.ShakespeareParser.BinaryOpExpressionContext;
import com.compilers.edu.ShakespeareParser.CharInputSentenceContext;
import com.compilers.edu.ShakespeareParser.CharOutputSentenceContext;
import com.compilers.edu.ShakespeareParser.ComparisonTestSentenceContext;
import com.compilers.edu.ShakespeareParser.ConstantExpressionContext;
import com.compilers.edu.ShakespeareParser.CurtainsLineContext;
import com.compilers.edu.ShakespeareParser.DialogueLineContext;
import com.compilers.edu.ShakespeareParser.EnsembleExpressionContext;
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
import com.compilers.edu.ShakespeareParser.PushArgumentSentenceContext;
import com.compilers.edu.ShakespeareParser.PushSentenceContext;
import com.compilers.edu.ShakespeareParser.SceneContext;
import com.compilers.edu.ShakespeareParser.SceneExpressionContext;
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
import com.compilers.edu.util.Locator;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;

public class AstBuilder {
    private static long actNum, sceneNum, lineNum, statementNum;
    private static Map<String, Player> cast;
    private static Map<String, Integer> valenceMap;
    private static Set<String> determiners;

    public static Play buildPlay(ShakespeareParser.PlayContext pc) throws IOException {
        valenceMap = new HashMap<>();
        determiners = Set.of("the", "an", "a", "your", "thy", "my", "his", "her", "their", "that", "those", "this", "these");
        FileUtil.addFromCsv("src/lib/bonus.csv", valenceMap);
        FileUtil.addFromCsv("src/lib/afinn.csv", valenceMap);

        actNum = 1;
        lineNum = 1;
        sceneNum = 1;
        statementNum = 1;

        cast = new HashMap<>();
        for (var playerDecl : pc.dramatis_personae().character_decl()) {
            String name = joinWithSpaces(playerDecl.words());
            try {
                cast.put(name, new Player(name));
            } catch (IllegalArgumentException e) {
                throw new AstException(e.getMessage());
            }
        }

        Map<Long, Act> acts = new HashMap<>();

        for (ActContext actCtx : pc.act()) {
            try {
                Act act = buildAct(actCtx);
                acts.put(actNum, act);
                actNum++;
            } catch (ParseException e) {
                throw new AstException(e.getMessage());
            }
        }

        return new Play(cast, acts);
    }

    private static Act buildAct(ActContext actCtx) throws ParseException {
        String numeralTxt = actCtx.act_decl().ROMAN_NUMERAL().getText();
        verify(actNum, numeralTxt, "Act");

        Map<Long, Scene> scenes = new HashMap<>();
        sceneNum = 1;
        for (SceneContext sceneCtx : actCtx.scene()) {
            Scene scene = buildScene(sceneCtx);
            scenes.put(sceneNum,scene );
            sceneNum++;
        }

        return new Act(scenes);
    }

    private static Scene buildScene(SceneContext sceneCtx) throws ParseException {
        String numeralTxt = sceneCtx.scene_decl().ROMAN_NUMERAL().getText();
        verify(sceneNum, numeralTxt,"Scene");

        List<Line> lines = new ArrayList<>();
        
        lineNum = 1;
        for (LineContext lineCtx : sceneCtx.line()) {
            lines.add(buildLine(lineCtx));
            lineNum++;
        }
        lineNum = 1;
        return new Scene(lines);
    }

    private static Line buildLine(LineContext lineCtx) {
        List<Statement> stmts = new ArrayList<>();
        Player speaker = null;
        long loc = getCurrentLoc();

        statementNum = 1;
        switch (lineCtx) {
            case DialogueLineContext dlc -> {
                speaker = buildPlayer(dlc.words(), loc, true);
                for (SentenceContext sentence : dlc.sentence()) {
                    stmts.add(buildDialogue(sentence, speaker));
                    statementNum++;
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

        statementNum = 1;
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
                    long actNum = new RomanNumeral(numString).longVal();
                    long loc = Locator.make(actNum, 1, 1, 1);
                    yield new Dialogue.GoToStatement(loc);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case GotoSceneSentenceContext gts -> {
                String numString = gts.ROMAN_NUMERAL().getText();
                try {
                    long sceneNum = new RomanNumeral(numString).longVal();
                    long loc = Locator.make(actNum, sceneNum, 1, 1);
                    yield new Dialogue.GoToStatement(loc);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case GetTheeActSentenceContext gta -> {
                String numString = gta.ROMAN_NUMERAL().getText();
                try {
                    long actNum = new RomanNumeral(numString).longVal();
                    long loc = Locator.make(actNum, 1, 1, 1);

                    long numArgs = numArgs(gta.args());
                    yield new Dialogue.GetTheeStatement(loc, numArgs);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case GetTheeSceneSentenceContext gts -> {
                String numString = gts.ROMAN_NUMERAL().getText();
                try {
                    long sceneNum = new RomanNumeral(numString).longVal();
                    long loc = Locator.make(actNum, sceneNum, 1, 1);
                    
                    long numArgs = numArgs(gts.args());
                    yield new Dialogue.GetTheeStatement(loc, numArgs);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case PushArgumentSentenceContext pasc -> {
                Expression exp = buildExp(pasc.integer(), getCurrentLoc());
                yield new Dialogue.SendForthStatement(exp);
            }
            default -> {
                String sentenceType = sentence.getClass().getSimpleName();
                throw new InvalidElementException(sentenceType, Dialogue.class);
            }
        };
    }

    private static Expression buildExp(IntegerContext integer, long loc) {
        return switch (integer) {
            case ZeroExpressionContext _ -> new Expression.LiteralExpression(0);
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
            case ActExpressionContext acec -> {
                String numString = acec.ROMAN_NUMERAL().getText();
                try {
                    long actLong = new RomanNumeral(numString).longVal();
                    long actLoc = Locator.make(actLong, 1, 1, 1);
                    long numArgs = numArgs(acec.args());
                    yield new Expression.FunctionCallExpression(actLoc, numArgs);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }            
            }
            case SceneExpressionContext sec -> {
                String numString = sec.ROMAN_NUMERAL().getText();
                try {
                    long sceneLong = new RomanNumeral(numString).longVal();
                    long sceneLoc = Locator.make(actNum, sceneLong, 1, 1);
                    long numArgs = numArgs(sec.args());
                    yield new Expression.FunctionCallExpression(sceneLoc, numArgs);
                } catch (ParseException e) {
                    throw new InvalidElementException(numString, RomanNumeral.class);
                }
            }
            case PersonExpressionContext pec -> new Expression.PronounExpression(pec.person() instanceof FirstPersonContext);
            case ConstantExpressionContext cec -> {
                List<TerminalNode> words = cec.words().WORD();
                words.addAll(0, cec.words().THE());

                String asString = joinWithSpaces(cec.words());
                if (cast.containsKey(asString)) {
                    yield new Expression.PlayerExpression(cast.get(asString));
                }
                
                long val = evalLiteral(words);
                yield new Expression.LiteralExpression(val);
            }
            case EnsembleExpressionContext eec -> {
                int index = switch (eec.ORDINAL().getText().toLowerCase()) {
                    case "first"   -> 0;
                    case "second"  -> 1;
                    case "third"   -> 2;
                    case "fourth"  -> 3;
                    case "fifth"   -> 4;
                    case "sixth"   -> 5;
                    case "seventh" -> 6;
                    case "eighth"  -> 7;
                    case "ninth"   -> 8;
                    case "tenth"   -> 9;
                    default -> throw new InvalidElementException(eec.ORDINAL().getText(), Integer.class);
                };
                yield new Expression.EnsembleMemberExpression(index);
            }
            default -> null;
        };
    }

    private static Player buildPlayer(WordsContext ctx, long loc, boolean onstage) {
        String name = joinWithSpaces(ctx);
        Player player = cast.get(name);
        if (player == null) {
            throw new AstException("Undeclared player "+name, loc);
        }
        return player;
    }

    private static long numArgs(ArgsContext args) {
        if (args == null) {
            return 0;
        }
        List<TerminalNode> words = args.words().WORD();
        long numArgs = evalLiteral(words);
        if (numArgs < 0) {
            String longStr = Long.toString(numArgs);
            throw new InvalidElementException(longStr, Long.class, "can't have <0 args");
        }
        return numArgs;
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

    private static long evalLiteral(List<TerminalNode> allWords) {
        String lastWord = allWords.getLast().getText();
        int valence = valenceOf(lastWord);

        long numAdjectives = allWords.size() - 1; // exclude final word (since that determined valence)
        for (TerminalNode terminalNode : allWords) {
            String txt = terminalNode.getText().toLowerCase();
            if (determiners.contains(txt)) {
                numAdjectives--; // determiners aren't adjectives, and thus shouldn't be counted
            }
        }
        return (long) (valence * Math.pow(2, numAdjectives));
    }

    private static long getCurrentLoc() {
        return Locator.make(actNum, sceneNum, lineNum, statementNum);
    }

    private static String joinWithSpaces(WordsContext ctx) {
        Stream<ParseTree> children = ctx.children.stream();
        return children.map(ParseTree::getText)
                .collect(Collectors.joining(" "));
    }

    private static void verify(long expected, String actual, String whatAmIVerifying) {
        try {
            long actualNum = new RomanNumeral(actual).longVal();
            if (expected != actualNum) {
                throw new AstException("Expected "+whatAmIVerifying+" numeral "+expected+" but found "+actual);
            }
        } catch (ParseException e) {
            throw new AstException("Invalid roman numeral "+actual);
        }
    }

}
