package com.compilers.edu.ast.dramatic_structure;

import java.util.Map;

import com.compilers.edu.util.LocationMaker;
import com.compilers.edu.util.Player;

public record Play(Map<String, Player> cast, Map<Long, Act> script) {

    public Line lineAt(long loc) {
        Scene scene = sceneAt(loc);
        if (scene == null) {
            return null;
        }

        int lineInt = (int) LocationMaker.line(loc);
        return scene.lines().get(lineInt - 1);
    }

    public Scene sceneAt(long loc) {
        Act act = script.get(LocationMaker.act(loc));
        if (act == null) {
            return null;
        }

        long scene = LocationMaker.scene(loc);
        return act.scenes().get(scene);
    }

    public long nextLine(long loc) {
        long act   = LocationMaker.act(loc);
        long scene = LocationMaker.scene(loc);
        long line  = LocationMaker.line(loc);

        // Check if next line exists
        long nextLine = LocationMaker.fromLine(act, scene, line + 1);
        if (lineAt(nextLine) != null) {
            return nextLine;
        }
        return nextScene(loc);
    }

    public long nextScene(long loc) {
        long act   = LocationMaker.act(loc);
        long scene = LocationMaker.scene(loc);

        // Check if next scene exists
        long nextScene = LocationMaker.fromScene(act, scene + 1);
        if (sceneAt(nextScene) != null) {
            return nextScene;
        }

        // If not, next act?
        long nextAct = LocationMaker.fromAct(act + 1);
        if (sceneAt(nextAct) != null) {
            return nextAct;
        }

        // Guess there's nothing...
        return -1;
    }

}
