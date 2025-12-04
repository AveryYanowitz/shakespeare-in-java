package com.compilers.edu.interp;

import com.compilers.edu.exceptions.StagingException;
import com.compilers.edu.util.Actor;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.StageCrew;

public class Stage {
    private final Actor[] onstage;
    private Actor[] ensemble;
    private final int STAGE_SIZE;

    public Stage() {
        onstage = new Actor[4];
        ensemble = genEnsemble(10);
        STAGE_SIZE = 2; // Exclude StageCrew
        onstage[2] = StageCrew.AUTHOR;
        onstage[3] = StageCrew.GREEK_CHORUS;
    }

    public Player getOther(Player speaker, long loc) {
        return getOther(speaker, true, loc);
    }

    public Player getOther(Player speaker, boolean throwIfNone, long loc) {
        if (!speaker.onstage()) {
            throw new StagingException(speaker, "speaking from offstage", loc);
        }
        Player p1 = (Player) onstage[0];
        Player p2 = (Player) onstage[1];

        Player target = null;
        if (p1 == speaker) {
            target = p2;
        }
        if (p2 == speaker) {
            target = p1;
        }
        if (target == null && throwIfNone) {
            throw new StagingException(speaker, "alone onstage", loc);
        }
        return target;
    }

    public void remove(Player player, long loc) {
        int i = findIndex(player);
        if (i < 0 || i > STAGE_SIZE) {
            throw new StagingException(player, "not onstage", loc);
        }
        if (i == STAGE_SIZE) {
            throw new StagingException(player, "cannot leave stage", loc);
        }

        onstage[i] = null;
        player.exit();
    }

    public void removeAll() {
        for (int i = 0; i < STAGE_SIZE; i++) {
            Player p = (Player) onstage[i];
            if (p != null) {
                p.exit();
            }
            onstage[i] = null;
        }
    }

    public void add(Player player, long loc) {
        int i = findIndex(player);
        if (i != -1) {
            throw new StagingException(player, "is already onstage", loc);
        }

        if (onstage[0] == null) {
            onstage[0] = player;
            player.enter();
        } else if (onstage[1] == null) {
            onstage[1] = player;
            player.enter();
        } else {
            throw new StagingException("Stage already full", loc);
        }
    }

    public void enterEnsemble(long size) {
        for (int i = 0; i < size; i++) {
            long startVal = StageCrew.GREEK_CHORUS.pop();
            ensemble[i].push(startVal);
        }
    }

    public void exitEnsemble(long size) {
        for (int i = 0; i < size; i++) {
            ensemble[i].pop();
        }
    }

    public long ensembleValue(int index) {
        return ensemble[index].peek();
    }

    private int findIndex(Player player) {
        for (int i = 0; i < STAGE_SIZE; i++) { // exclude author
            if (onstage[i] == player) {
                return i;
            }
        }
        return -1;
    }

    private static Actor[] genEnsemble(int len) {
        Actor[] ensemble = new Actor[len];
        for (int i = 0; i < len; i++) {
            ensemble[i] = new StageCrew("Ensemble Member "+(i + 1));
        }
        return ensemble;
    }

}
