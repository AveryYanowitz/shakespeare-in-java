package com.compilers.edu.build_ast;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.compilers.edu.ShakespeareParser;
import com.compilers.edu.ShakespeareParser.ActContext;
import com.compilers.edu.ShakespeareParser.SceneContext;
import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.Element;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;
import com.github.fracpete.romannumerals4j.RomanNumeralFormat;

public class AstBuilder {
    private static Map<Tagged<Element>, Location> _elemLocMap;
    private static RomanNumeralFormat _formatter;


    public static Play buildPlay(ShakespeareParser.PlayContext pc) {
        _elemLocMap = new HashMap<>();
        _formatter = new RomanNumeralFormat();

        List<Player> cast = new ArrayList<>();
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
        String numeralText = actCtx.act_decl().ROMAN_NUMERAL().getText();
        int actNum = _formatter.parse(numeralText).intValue();

        List<Tagged<Scene>> scenes = new ArrayList<>();
        for (SceneContext sceneCtx : actCtx.scene()) {
            scenes.add(buildScene(sceneCtx));
        }

        Act act = new Act(actNum, scenes);

        return _tag(act, actNum, -1, -1, -1);

    }

    private static Tagged<Scene> buildScene(SceneContext sceneCtx) throws ParseException {
        String numeralText = sceneCtx.scene_decl().ROMAN_NUMERAL().getText();
        int actNum = _formatter.parse(numeralText).intValue();



        // return new Scene();
        return null; // TODO: fix
    }



    // ---- Helper funcs ----
    private static <T> Tagged<T> _tag(T item, int act, int scene, int line, int sentence) {
        Location loc = new Location(act, scene, line, sentence);
        return new Tagged<T>(item, loc);
    }

}
