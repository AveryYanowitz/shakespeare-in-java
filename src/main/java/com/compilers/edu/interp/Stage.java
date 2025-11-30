package com.compilers.edu.interp;

import com.compilers.edu.exceptions.StagingException;
import com.compilers.edu.util.Author;
import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;

public class Stage {
    private Player[] onstage;
    private final int STAGE_SIZE;

    public Stage() {
        onstage = new Player[3];
        STAGE_SIZE = onstage.length - 1; // Exclude author
        onstage[STAGE_SIZE] = Author.INSTANCE;
    }

    public Player getOther(Player speaker, Location loc) {
        return getOther(speaker, true, loc);
    }

    public Player getOther(Player speaker, boolean throwIfNone, Location loc) {
        if (!speaker.isOnstage()) {
            throw new StagingException(speaker, "not onstage", loc);
        }
        Player p1 = onstage[0];
        Player p2 = onstage[1];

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

    public void remove(Player player, Location loc) {
        int i = findIndex(player);
        if (i < 0 || i > STAGE_SIZE) {
            throw new StagingException(player, "not onstage", loc);
        }
        if (i == STAGE_SIZE) {
            throw new StagingException("Cannot remove author from stage", loc);
        }

        onstage[i] = null;
        player.exit();
    }

    public void removeAll() {
        for (int i = 0; i < STAGE_SIZE; i++) {
            Player p = onstage[i];
            if (p != null) {
                p.exit();
            }
            onstage[i] = null;
        }
    }

    public void add(Player player, Location loc) {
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

    public int numOnstage() {
        int count = 0;
        for (Player player : onstage) {
            count += (player == null) ? 0 : 1;
        }
        return count;
    }

    private int findIndex(Player player) {
        for (int i = 0; i < STAGE_SIZE; i++) { // exclude author
            if (onstage[i] == player) {
                return i;
            }
        }
        return -1;
    }

}
