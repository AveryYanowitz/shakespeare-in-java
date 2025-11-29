package com.compilers.edu.util;

public record Location(RomanNumeral act, RomanNumeral scene, RomanNumeral line, RomanNumeral statement) 
    implements Comparable<Location> {

    public Location (RomanNumeral act) {
        this(act, RomanNumeral.ONE, RomanNumeral.ONE, RomanNumeral.ONE);
    }

    public Location (RomanNumeral act, RomanNumeral scene) {
        this(act, scene, RomanNumeral.ONE, RomanNumeral.ONE);
    }

    public Location (RomanNumeral act, RomanNumeral scene, RomanNumeral line) {
        this(act, scene, line, RomanNumeral.ONE);
    }

    public Location withAct(RomanNumeral newAct) {
        return new Location(newAct, scene, line, statement);
    }

    public Location withScene(RomanNumeral newScene) {
        return new Location(act, newScene, line, statement);
    }

    public Location withLine(RomanNumeral newLine) {
        return new Location(act, scene, newLine, statement);
    }

    public Location withStatement(RomanNumeral newStatement) {
        return new Location(act, scene, line, newStatement);
    }

    public long toLong() {
        // Conceptually, I'm storing this value as a 4-digit base-3999 number, 
        // where each digit is one of the RomanNumerals. I'm relying on javac
        // constant folding to make the exponentiation here a little faster,
        // but I don't think it's a big deal either way.

        long total = statement.longVal();
        final long BASE = RomanNumeral.MAX_VALUE + 1;

        total += (line.longVal())  * BASE;
        total += (scene.longVal()) * Math.powExact(BASE, 2);
        total += (act.longVal())   * Math.powExact(BASE, 3);

        return total;
    }

    public static Location fromLong(long l) {
        final long BASE = RomanNumeral.MAX_VALUE + 1;
        RomanNumeral stmt = new RomanNumeral(l % BASE);
        l /= BASE;

        RomanNumeral line = new RomanNumeral(l % BASE);
        l /= BASE;

        RomanNumeral scene = new RomanNumeral(l % BASE);
        l /= BASE;

        RomanNumeral act = new RomanNumeral(l % BASE);
        l /= BASE;
        
        return new Location(act, scene, line, stmt);
    }

    @Override
    public final String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(formatNum("Act ", act));
        sb.append(formatNum("; Scene ", scene));
        sb.append(formatNum("; Line ", line));
        sb.append(formatNum("; Statement ", statement));
        return sb.toString();
    }

    private static String formatNum(String prefix, RomanNumeral numeral) {
        if (numeral.stringVal().isEmpty()) {
            return "";
        }
        return prefix + numeral.stringVal();
    }

    @Override
    public int compareTo(Location o) {
        int statementCmp = statement.compareTo(o.statement);
        if (statementCmp != 0) {
            return statementCmp;
        }

        int lineCmp = line.compareTo(o.line);
        if (lineCmp != 0) {
            return lineCmp;
        }

        int sceneCmp = scene.compareTo(o.scene);
        if (sceneCmp != 0) {
            return sceneCmp;
        }

        return act.compareTo(o.act);
    }

}
