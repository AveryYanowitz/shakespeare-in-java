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

    @Override
    public final String toString() {
        StringBuilder sb = new StringBuilder();
        // TODO: remove the final ';' if sentence.toString().isEmpty()
        sb.append(formatNum("Act ", act, "; "));
        sb.append(formatNum("Scene ", scene, "; "));
        sb.append(formatNum("Line ", line, "; "));
        sb.append(formatNum("Statement ", statement, ""));
        return sb.toString();
    }

    private static String formatNum(String prefix, RomanNumeral numeral, String suffix) {
        if (numeral.stringVal().isEmpty()) {
            return "";
        }
        return prefix + numeral.stringVal() + suffix;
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
