package com.compilers.edu.ast.dramatic_structure;

import java.util.Map;

import com.compilers.edu.ast.elements.Statement;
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

}
