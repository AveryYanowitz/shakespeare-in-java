package com.compilers.edu.interp;

import com.compilers.edu.ast.dramatic_structure.Act;
import com.compilers.edu.ast.dramatic_structure.Line;
import com.compilers.edu.ast.dramatic_structure.Play;
import com.compilers.edu.ast.dramatic_structure.Scene;
import com.compilers.edu.ast.elements.Dialogue;
import com.compilers.edu.ast.elements.Expression;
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
                        IO.println(statement);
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
        Player partner = stage.getOther(speaker);
        switch (dialogue) {
            case Dialogue.IntInStatement iis -> {
                int newVal = Integer.parseInt(IO.readln("Enter integer: "));
                partner.setVal(newVal);
            }
            case Dialogue.IntOutStatement ios -> {
                int val = partner.getVal();
                IO.println(val);
            }
            case Dialogue.CharInStatement cis -> {
                String s = IO.readln("Enter character: ");
                partner.setVal(s.charAt(0));
            }
            case Dialogue.CharOutStatement cos -> {
                char charVal = (char) partner.getVal();
                IO.println(charVal);
            }
            case Dialogue.RememberStatement pus -> {
                partner.remember();
            }
            case Dialogue.RecallStatement pos -> {
                partner.recall();
            }
            case Dialogue.AssignStatement as -> {
                Player target = as.toSelf() ? speaker : partner;
                int value = interpretExpression(as.value());
                target.setVal(value);
            }
        }
    }

    private static int interpretExpression(Tagged<Expression> value) {
        return 'c';
    }

    private static void interpretDirection(StageDirection direction) {
        switch (direction) {
            case StageDirection.Enter enter -> {
                for (Player player : enter.entering()) {
                    stage.add(player);
                    IO.println("Entering "+player.getName());
                }
            }
            case StageDirection.Exit exit -> {
                Player player = exit.exiting();
                stage.remove(player);
                IO.println("Exiting "+player.getName());
            }
            case StageDirection.Exeunt _ -> {
                stage.removeAll();
            }
        }
    }
}
