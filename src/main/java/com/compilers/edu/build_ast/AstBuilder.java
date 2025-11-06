package com.compilers.edu.build_ast;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ShakespeareParser.ActContext;
import com.compilers.edu.ShakespeareParser.DialogueLineContext;
import com.compilers.edu.ShakespeareParser.EnterLineContext;
import com.compilers.edu.ShakespeareParser.ExeuntLineContext;
import com.compilers.edu.ShakespeareParser.ExitLineContext;
import com.compilers.edu.ShakespeareParser.LineContext;
import com.compilers.edu.ShakespeareParser.SceneContext;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;
import com.github.fracpete.romannumerals4j.RomanNumeralFormat;

public class AstBuilder {
    private static RomanNumeralFormat _formatter;
    private static String actNum, sceneNum;
    private static int lineNum, sentenceNum;
    private static Set<Player> cast;

    public static Play buildPlay(ShakespeareParser.PlayContext pc) {
        _formatter = new RomanNumeralFormat();
        actNum = sceneNum = "";
        lineNum = sentenceNum = 1;

        cast = new TreeSet<>();
        for (var playerDecl : pc.dramatis_personae().character_decl()) {
            String name = playerDecl.phrase(0).getText();
            try {
                cast.add(new Player(name));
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
        return _tag(switch (lineCtx) {
            case DialogueLineContext lns -> {
                yield null;
            }
            case EnterLineContext ens -> {
                Player speaker = null;
                yield null;
            }
            case ExitLineContext exs -> {
                Player speaker = null;
                yield null;
            }
            case ExeuntLineContext xnts -> {
                Player speaker = null;
                yield null;
            }
            default -> throw new UnsupportedOperationException("Unimplemented statement type");
        });
    }

    // ---- Helper funcs ----
    private static <T> Tagged<T> _tag(T item) {
        String lineStr = _formatter.format(lineNum);
        String sentenceStr = _formatter.format(sentenceNum);
        Location loc = new Location(actNum, sceneNum, lineStr, sentenceStr);
        return new Tagged<T>(item, loc);
    }

}
