package com.compilers.edu.build_ast;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ShakespeareParser.ActContext;
import com.compilers.edu.ShakespeareParser.DialogueLineContext;
import com.compilers.edu.ShakespeareParser.EnterLineContext;
import com.compilers.edu.ShakespeareParser.ExeuntLineContext;
import com.compilers.edu.ShakespeareParser.ExitLineContext;
import com.compilers.edu.ShakespeareParser.LineContext;
import com.compilers.edu.ShakespeareParser.PhraseContext;
import com.compilers.edu.ShakespeareParser.SceneContext;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.Sentence;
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
        List<Tagged<Sentence>> stmts = new ArrayList<>();
        Player speaker = null;
        Location loc = getCurrentLoc();

        switch (lineCtx) {
            case DialogueLineContext lns -> {
                
            }
            case EnterLineContext ens -> {
                List<Player> entering = new ArrayList<>();
                for (PhraseContext nameCtx : ens.phrase()) {                    
                    String name = nameCtx.getText();
                    Player player = cast.get(name);
                    if (player == null) {
                        throw new AstException("Undeclared player "+name, loc);
                    }
                    if (!player.isOnstage()) {
                        throw new AstException("Player "+name+" is not onstage");
                    }
                    entering.add(player);
                }
                // speaker stays null
                stmts.add(_tag(new Sentence.Enter(entering)));
            }
            case ExitLineContext exs -> {
                String name = exs.phrase().getText();
                Player player = cast.get(name);
                if (player == null) {
                    throw new AstException("Undeclared player "+name, loc);
                }
                if (!player.isOnstage()) {
                    throw new AstException("Player "+name+" is not onstage");
                }

                Sentence.Exit exit = new Sentence.Exit(List.of(player));

                // speaker stays null
                stmts.add(_tag(exit));
            }
            case ExeuntLineContext xnts -> {
                List<Player> leaving = new ArrayList<>(cast.values());
                leaving.removeIf(player -> !player.isOnstage());
                Sentence.Exit exeunt = new Sentence.Exit(leaving);

                // speaker stays null
                stmts.add(_tag(exeunt));
            }
            default -> throw new UnsupportedOperationException("Unimplemented statement type");
        };

        
        return _tag(new Line(stmts, speaker), loc);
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
