package com.compilers.edu.ast.dramatic_structure;

import java.util.Map;

import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.util.LocationMaker;
import com.compilers.edu.util.Player;

public record Play(Map<String, Player> cast, Map<Long, Act> script) {

    public Statement statementAt(long loc) {
        Line line = lineAt(loc);
        if (line == null) {
            return null;
        }

        int stmtInt = (int) LocationMaker.statement(loc);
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

        int lineInt = (int) LocationMaker.line(loc);
        if (lineInt > scene.lines().size()) {
            return null;
        }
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

    public long nextStatement(long loc) {
        // TODO: rename this and LocationMaker.withStatement to say Stmt instead of Statement
        long stmt = LocationMaker.statement(loc);

        // Check if next statement exists
        long nextStmt = LocationMaker.withStatement(loc, stmt + 1);
        if (statementAt(nextStmt) != null) {
            return nextStmt;
        }

        long lineLoc = nextLine(loc);
        return LocationMaker.withStatement(lineLoc, 1);
    }

    public long nextLine(long loc) {
        long line  = LocationMaker.line(loc);

        // Check if next line exists
        long nextLine = LocationMaker.withLine(loc, line + 1);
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
