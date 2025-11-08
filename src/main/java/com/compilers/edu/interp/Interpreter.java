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
    private static Stage stage;

    public static void interpretPlay(Play play) {
        stage = new Stage();
        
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
                        interpretDialogue(dialogue, line.speaker());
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
                Player target = stage.getOther(speaker);
                if (target == null) {
                    throw new RuntimeException(speaker.getName()+" is the only player onstage!");
                }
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
                    stage.add(player);
                    System.out.println("Entering "+player.getName());
                }
            }
            case StageDirection.Exit exit -> {
                Player player = exit.exiting();
                stage.remove(player);
                System.out.println("Exiting "+player.getName());
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
            }
        }
    }
}
