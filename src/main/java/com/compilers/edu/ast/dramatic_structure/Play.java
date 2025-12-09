package com.compilers.edu.ast.dramatic_structure;

import java.util.Map;

import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.interp.Player;
import com.compilers.edu.locations.Locator;

public record Play(Map<String, Player> cast, Map<Long, Act> script) {

    public Statement stmtAt(long loc) {
        Line line = lineAt(loc);
        if (line == null) {
            return null;
        }

        int stmtInt = (int) Locator.stmt(loc);
        if (stmtInt > line.stmts().size()) {
            return null;
        }
        return line.stmts().get(stmtInt - 1);
    }

    public Line lineAt(long loc) {
        Scene scene = sceneAt(loc);
        if (scene == null) {
            return null;
        }

        int lineInt = (int) Locator.line(loc);
        if (lineInt > scene.lines().size()) {
            return null;
        }
        return scene.lines().get(lineInt - 1);
    }

    public Scene sceneAt(long loc) {
        Act act = script.get(Locator.act(loc));
        if (act == null) {
            return null;
        }

        long scene = Locator.scene(loc);
        return act.scenes().get(scene);
    }

    public long nextStmt(long loc) {
        long stmt = Locator.stmt(loc);

        // Check if next statement exists
        long nextStmt = Locator.withStatement(loc, stmt + 1);
        if (stmtAt(nextStmt) != null) {
            return nextStmt;
        }

        long lineLoc = nextLine(loc);
        return Locator.withStatement(lineLoc, 1);
    }

    public long nextLine(long loc) {
        long line  = Locator.line(loc);

        // Check if next line exists
        long nextLine = Locator.withLine(loc, line + 1);
        if (lineAt(nextLine) != null) {
            return nextLine;
        }
        return nextScene(loc);
    }

    public long nextScene(long loc) {
        long act   = Locator.act(loc);
        long scene = Locator.scene(loc);

        // Check if next scene exists
        long nextScene = Locator.fromScene(act, scene + 1);
        if (sceneAt(nextScene) != null) {
            return nextScene;
        }

        // If not, next act?
        long nextAct = Locator.fromAct(act + 1);
        if (sceneAt(nextAct) != null) {
            return nextAct;
        }

        // Guess there's nothing...
        return -1;
    }

}
