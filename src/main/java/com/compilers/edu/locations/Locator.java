package com.compilers.edu.locations;

public class Locator {
    public static final long BASE = RomanNumeral.MAX_VALUE + 1;
    public static final long FIRST = make(1, 1, 1, 1);

    /**
     * Convert the given numbers into a 4-digit number in base 4000, 
        where each digit is one of the RomanNumerals. (It has to be a `long`
        because `int` isn't big enough.)

     * @param act The act
     * @param scene The scene
     * @param line The line
     * @param statement The statement
     * @return A long representing the combined location
     */
    public static long make(long act, long scene, long line, long statement) {
        
        long total = statement;
        total += line  * BASE               ;
        total += scene * BASE * BASE        ;
        total += act   * BASE * BASE * BASE ;

        return total;
    }

    /**
     * Generate the location of the first Statement of the first Line of the first Scene of the given Act.
     * 
     * Equivalent to calling `make(act, 1, 1, 1)`.
     * @param act The act
     * @return The location
     */
    public static long fromAct(long act) {
        return make(act, 1, 1, 1);
    }

    /**
     * Generate the location of the first Statement of the first Line of the given Scene.
     * 
     * Equivalent to calling `make(act, scene, 1, 1)`.
     * @param act The act
     * @param scene The scene
     * @return The location
     */
    public static long fromScene(long act, long scene) {
        return make(act, scene, 1, 1);
    }

    /**
     * Generate the location of the first Statement of the given Line.
     * 
     * Equivalent to calling `make(act, scene, line, 1)`.
     * @param act The act
     * @param scene The scene
     * @param line The line
     * @return The location
     */
    public static long fromLine(long act, long scene, long line) {
        return make(act, scene, line, 1);
    }

    /**
     * Replace the act in the original location with the new one
     * @param original The location to modify
     * @param newAct The new act
     * @return The new location
     */
    public static long withAct(long original, long newAct) {
        if (original < 1) {
            return -1;
        }

        long stmt = original % BASE;
        original /= BASE;
        long line = original % BASE;
        original /= BASE;
        long scene = original % BASE;
        original /= BASE;

        return make(newAct, scene, line, stmt);
    }

    /**
     * Replace the scene in the original location with the new one
     * @param original The location to modify
     * @param newScene The new scene
     * @return The new location
     */
    public static long withScene(long original, long newScene) {
        if (original < 1) {
            return -1;
        }

        long stmt = original % BASE;
        original /= BASE;
        long line = original % BASE;
        original /= BASE;
        original /= BASE;
        long act = original % BASE;

        return make(act, newScene, line, stmt);
    }

    /**
     * Replace the line in the original location with the new one
     * @param original The location to modify
     * @param newLine The new line
     * @return The new location
     */
    public static long withLine(long original, long newLine) {
        if (original < 1) {
            return -1;
        }

        long stmt = original % BASE;
        original /= BASE;
        original /= BASE;
        long scene = original % BASE;
        original /= BASE;
        long act = original % BASE;

        return make(act, scene, newLine, stmt);
    }

    /**
     * Replace the statement in the original location with the new one
     * @param original The location to modify
     * @param newStatement The new statement
     * @return The new location
     */
    public static long withStatement(long original, long newStatement) {
        if (original < 1) {
            return -1;
        }
        
        original /= BASE;
        long line = original % BASE;
        original /= BASE;
        long scene = original % BASE;
        original /= BASE;
        long act = original % BASE;

        return make(act, scene, line, newStatement);
    }

    /**
     * @param l The location to check
     * @return The statement of that location
     */
    public static long stmt(long l) {
        return l % BASE;
    }

    /**
     * @param l The location to check
     * @return The line of that location
     */
    public static long line(long l) {
        l /= BASE;
        return l % BASE;
    }

    /**
     * @param l The location to check
     * @return The scene of that location
     */
    public static long scene(long l) {
        l /= BASE;
        l /= BASE;
        return l % BASE;
    }

    /**
     * @param l The location to check
     * @return The act of that location
     */
    public static long act(long l) {
        l /= BASE;
        l /= BASE;
        l /= BASE;
        return l % BASE;
    }

    /**
     * Verify if the given locations are in the same act and scene
     * @param loc1 The first location
     * @param loc2 The second location
     * @return True if the act and scene are the same, or false otherwise
     */
    public static boolean sameScene(long loc1, long loc2) {
        long act1 = act(loc1);
        long act2 = act(loc2);
        if (act1 != act2) {
            return false;
        }

        long scene1 = scene(loc1);
        long scene2 = scene(loc2);
        return scene1 == scene2;
    }

    /**
     * Format a location into a human-readable String version (with Roman numerals!)
     * @param l The location
     * @return A pretty string
     */
    public static final String toString(long l) {
        if (l < FIRST) {
            return Long.toString(l);
        }
        RomanNumeral stmt = new RomanNumeral(l % BASE);
        l /= BASE;
        RomanNumeral line = new RomanNumeral(l % BASE);
        l /= BASE;
        RomanNumeral scene = new RomanNumeral(l % BASE);
        l /= BASE;
        RomanNumeral act = new RomanNumeral(l % BASE);

        StringBuilder sb = new StringBuilder();
        sb.append(formatNum("Act ", act));
        sb.append(formatNum("; Scene ", scene));
        sb.append(formatNum("; Line ", line));
        sb.append(formatNum("; Statement ", stmt));
        return sb.toString();
    }

    private static String formatNum(String prefix, RomanNumeral numeral) {
        if (numeral.stringVal().isEmpty()) {
            return "";
        }
        return prefix + numeral.stringVal();
    }

}
