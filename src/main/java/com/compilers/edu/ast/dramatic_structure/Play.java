package com.compilers.edu.ast.dramatic_structure;

import java.util.Map;

import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;

public record Play(Map<String, Player> cast, Map<RomanNumeral, Act> script) {

    public Line lineAt(Location loc) {
        Scene scene = sceneAt(loc);
        if (scene == null) {
            return null;
        }
        return scene.lines().get((int) loc.line().longVal() - 1);
    }

    public Scene sceneAt(Location loc) {
        Act act = script.get(loc.act());
        if (act == null) {
            return null;
        }
        return act.scenes().get(loc.scene());
    }

    public Location nextLine(Location loc) {
        // Check if next line exists
        Location nextLine = loc.withLine(loc.line().plusOne());
        if (lineAt(loc) != null) {
            return nextLine;
        }
        return nextScene(loc);
    }

    public Location nextScene(Location loc) {
        RomanNumeral act   = loc.act();
        RomanNumeral scene = loc.scene();

        // Check if next scene exists
        Location nextScene = new Location(act, scene.plusOne());
        if (sceneAt(nextScene) != null) {
            return nextScene;
        }

        // If not, next act?
        Location nextAct = new Location(act.plusOne());
        if (sceneAt(nextAct) != null) {
            return nextAct;
        }

        // Guess there's nothing...
        return null;
    }

}
