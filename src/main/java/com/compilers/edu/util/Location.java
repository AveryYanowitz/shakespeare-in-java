package com.compilers.edu.util;

public record Location(String actNumeral, String sceneNumeral, String lineNumeral, String sentenceNumeral) {
    @Override
    public final String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(formatNum("Act ", actNumeral, "; "));
        sb.append(formatNum("Scene ", sceneNumeral, "; "));
        sb.append(formatNum("Line ", lineNumeral, "; "));
        sb.append(formatNum("Sentence ", sentenceNumeral, "; "));
        return sb.toString();
    }

    private static String formatNum(String prefix, String numeral, String suffix) {
        if (numeral == "") {
            return "";
        }
        return prefix + numeral + suffix;
    }

}
