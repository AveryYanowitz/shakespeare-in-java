package com.compilers.edu.util;

public class LocationMaker {
    public static final long BASE = RomanNumeral.MAX_VALUE + 1;
    public static final long FIRST = make(1, 1, 1, 1);

    public static long make(long act, long scene, long line, long statement) {
        // Conceptually, I'm storing this value as a 4-digit number in base 4000, 
        // where each digit is one of the RomanNumerals. (It has to be a `long`
        // because `int` isn't big enough.)
        
        long total = statement;
        total += line  * BASE               ;
        total += scene * BASE * BASE        ;
        total += act   * BASE * BASE * BASE ;

        return total;
    }

    public static long fromAct(long act) {
        return make(act, 1, 1, 1);
    }

    public static long fromScene(long act, long scene) {
        return make(act, scene, 1, 1);
    }

    public static long fromLine(long act, long scene, long line) {
        return make(act, scene, line, 1);
    }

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

    public static long statement(long l) {
        return l % BASE;
    }

    public static long line(long l) {
        l /= BASE;
        return l % BASE;
    }

    public static long scene(long l) {
        l /= BASE;
        l /= BASE;
        return l % BASE;
    }

    public static long act(long l) {
        l /= BASE;
        l /= BASE;
        l /= BASE;
        return l % BASE;
    }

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

    public static final String toString(long l) {
        if (l < 0) {
            return "[no location found]";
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
