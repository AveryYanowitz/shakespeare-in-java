package com.compilers.edu.interp;

import com.compilers.edu.exceptions.StagingException;

public class Stage {
    private final Actor[] onstage;
    private Actor[] ensemble;
    
    public static final int STAGE_SIZE = 2; // Exclude Author and Greek Chorus
    public static final int MAX_ARGS = 16;

    public Stage() {
        onstage = new Actor[STAGE_SIZE + 2];
        onstage[2] = StageCrew.AUTHOR;
        onstage[3] = StageCrew.GREEK_CHORUS;

        ensemble = genEnsemble();
    }

    /**
     * Get the other player on the stage. Verifies if the speaker is onstage first.
     * @param speaker The first player
     * @param loc The location (for exception handling)
     * @return The other player
     */
    public Player getOther(Player speaker, long loc) {
        return getOther(speaker, true, loc);
    }

    /**
     * Get the other player on the stage. Verifies if the speaker is onstage first.
     * @param speaker The first player
     * @param loc The location (for exception handling)
     * @param throwIfNone Whether to throw an exception (instead of returning null) if the speaker is alone
     * @return The other player, or null if the speaker is alone on stage and throwIfNone is false
     */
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

    /**
     * Remove the given player from the stage, or throw an exception if they're already offstage
     * @param player The player to remove
     * @param loc The location (for exception handling)
     */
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

    /** Exit all players on stage (if any) */
    public void removeAll() {
        for (int i = 0; i < STAGE_SIZE; i++) {
            Player p = (Player) onstage[i];
            if (p != null) {
                p.exit();
            }
            onstage[i] = null;
        }
    }

    /**
     * Add the given player to the stage, or throw an exception if they're already onstage.
     * @param player The player to add
     * @param loc The location (for exception handling)
     */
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

    /**
     * Enter a new function
     * @param size The number of arguments in the entered function
     */
    public void enterEnsemble(long size) {
        for (int i = 0; i < size; i++) {
            long startVal = StageCrew.GREEK_CHORUS.pop();
            ensemble[i].push(startVal);
        }
    }

    /**
     * Exit a function
     * @param size The number of arguments in the exited function
     */
    public void exitEnsemble(long size) {
        for (int i = 0; i < size; i++) {
            ensemble[i].pop();
        }
    }

    /**
     * Get the value of the index-th ensemble member
     * @param index The index of the ensemble member to check
     * @return The value of the ensemble member at that index
     */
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

    private static Actor[] genEnsemble() {
        Actor[] ensemble = new Actor[MAX_ARGS];
        for (int i = 0; i < MAX_ARGS; i++) {
            ensemble[i] = new StageCrew("Ensemble Member "+(i + 1));
        }
        return ensemble;
    }

}
