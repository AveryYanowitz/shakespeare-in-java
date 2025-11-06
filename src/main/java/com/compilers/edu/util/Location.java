package com.compilers.edu.util;

public record Location(int actNumber, int sceneNumber, int lineNumber, int sentenceNum) {
    @Override
    public final String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(intToString("Act", actNumber, "; "));
        sb.append(intToString("Scene", sceneNumber, "; "));
        sb.append(intToString("Line", lineNumber, "; "));
        sb.append(intToString("Sentence", sentenceNum, "; "));
        return sb.toString();
    }

    private static String intToString(String prefix, int i, String suffix) {
        if (i == -1) {
            return "";
        }
        return prefix + " " + i + suffix;
    }

}
