package com.compilers.edu.ast.dramatic_structure;

import java.util.Map;

import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.exceptions.InvalidElementException;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;

public record Play(Map<String, Player> cast, Map<RomanNumeral, Act> scriptWithUids) {
    public Statement getElement(Location loc) {
        Act act = scriptWithUids.get(loc.act());
        Scene scene = act.scenes().get(loc.scene());
        Line line = scene.lines().get(loc.line());
        return line.stmts().get(loc.statement());
    }

    public Location nextLine(Location loc) {
        RomanNumeral act   = loc.act();
        RomanNumeral scene = loc.scene();
        RomanNumeral line  = loc.line();
        RomanNumeral ONE = new RomanNumeral(1);

        Location nextLoc = new Location(act, scene, line, ONE);

        // Check if next line exists
        Statement nextLine = getElement(nextLoc);
        if (nextLine != null) {
            return nextLoc;
        }

        // If not, next scene?
        nextLine = getElement(nextLoc.withScene(scene.plusOne()));
        if (nextLine != null) {
            return nextLoc;
        }

        // If not, next act?
        nextLine = getElement(nextLoc.withScene(act.plusOne()));
        if (nextLine != null) {
            return nextLoc;
        }

        // Now we have a problem...
        throw new InvalidElementException("next loc", Location.class, loc);
    }

}
