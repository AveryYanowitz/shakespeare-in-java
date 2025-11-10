package com.compilers.edu.util;

public record Location(RomanNumeral act, RomanNumeral scene, RomanNumeral line, RomanNumeral sentence) 
    implements Comparable<Location> {

    @Override
    public final String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(formatNum("Act ", act, "; "));
        sb.append(formatNum("Scene ", scene, "; "));
        sb.append(formatNum("Line ", line, "; "));
        sb.append(formatNum("Sentence ", sentence, ""));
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
        int sentenceCmp = sentence.compareTo(o.sentence);
        if (sentenceCmp != 0) {
            return sentenceCmp;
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
