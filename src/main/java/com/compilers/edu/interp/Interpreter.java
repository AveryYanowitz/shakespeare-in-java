package com.compilers.edu.interp;

import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.Dialogue;
import com.compilers.edu.ast.elements.StageDirection;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

public class Interpreter {
    private static Player[] onstage;

    public static void interpretPlay(Play play) {
        onstage = new Player[2]; // only 2 players can be onstage at once
        
        for (Tagged<Act> taggedAct : play.script()) {
            Act act = taggedAct.item();
            for (Tagged<Scene> taggedScene : act.scenes()) {
                interpretScene(taggedScene);
            }
        }

    }

    private static void interpretScene(Tagged<Scene> tag) {
        Location loc = tag.loc();
        Scene scene = tag.item();

        for (Tagged<Line> lineTag : scene.lines()) {
            Line line = lineTag.item();
            for (var statement : line.stmts()) {
                switch (statement.item()) {
                    case null -> { // TODO: remove this
                        System.out.println(statement);
                    }
                    case Dialogue dialogue -> {
                        Player target = getOtherPlayer(line.speaker());
                    }
                    case StageDirection direction -> {
                        interpretDirection(direction);
                    }
                }
            }
        }

    }

    private static void interpretDialogue(Dialogue dialogue, Player speaker) {
        switch (dialogue) {
            case Dialogue.IntInStatement iis -> {
                // Player target = getOtherPlayer(speaker);
                // if (target == null) {
                //     throw new RuntimeException(speaker.getName()+" is the only player onstage!");
                // }
            }
            case Dialogue.IntOutStatement ios -> {

            }
            case Dialogue.CharInStatement cis -> {

            }
            case Dialogue.CharOutStatement cos -> {

            }
            case Dialogue.PushStatement pus -> {

            }
            case Dialogue.PopStatement pos -> {

            }
            case Dialogue.AssignStatement as -> {

            }
        }
    }

    private static void interpretDirection(StageDirection direction) {
        switch (direction) {
            case StageDirection.Enter enter -> {
                for (Player player : enter.entering()) {
                    addToStage(player);
                    player.enter();
                    // System.out.println("Entering "+player.getName());
                }
            }
            case StageDirection.Exit exit -> {
                Player player = exit.exiting();
                removeFromStage(player);
                player.exit();
                // System.out.println("Exiting "+player.getName());
            }
            case StageDirection.Exeunt _ -> {
                for (int i = 0; i < onstage.length; i++) {
                    Player p = onstage[i];
                    if (p != null) {
                        p.exit();
                        // System.out.println("Exiting "+p.getName());
                    }
                    onstage[i] = null;
                }
            }
        }
    }

    private static Player getOtherPlayer(Player speaker) {
        Player p1 = onstage[0];
        Player p2 = onstage[1];
        if (p1 == speaker) {
            return p2;
        }
        if (p2 == speaker) {
            return p1;
        }
        throw new RuntimeException("Player "+speaker.getName()+" is not on stage");
    }

    private static void removeFromStage(Player player) {
        int i = findIndex(player);
        if (i != -1) {
            onstage[i] = null;
        } else {
            throw new RuntimeException("Player "+player.getName()+" is not onstage!");
        }
    }

    private static void addToStage(Player player) {
        int i = findIndex(player);
        if (i != -1) {
            throw new RuntimeException("Player "+player.getName()+" is already onstage!");
        }

        if (onstage[0] == null) {
            onstage[0] = player;
        } else if (onstage[1] == null) {
            onstage[1] = player;
        } else {
            throw new RuntimeException("Max of 2 players onstage allowed!");
        }
    }

    private static int findIndex(Player player) {
        for (int i = 0; i < onstage.length; i++) {
            if (onstage[i] == player) {
                return i;
            }
        }
        return -1;
    }

    private static int numOnstage() {
        int count = 0;
        for (Player player : onstage) {
            count += (player == null) ? 0 : 1;
        }
        return count;
    }

}
