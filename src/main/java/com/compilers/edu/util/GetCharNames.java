package com.compilers.edu.util;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GetCharNames {
    private static StringBuilder _html;
    private static int _index;
    
    private final static String CRITICAL_STR = "<p class=\"normalsans\">";

    public static String populate(String dir, String filename) {
        try (FileWriter fw = new FileWriter(dir+"/"+filename)) {
            init();
            fw.write(getDelimitedNames("\n"));
            return "";
        } catch (IOException ioe) {
            return _html.toString();
        }
    }

    private static void init() throws IOException {
        reset();
        
        FileToString fts = new FileToString("allchars.html");
        List<String> lines = fts.getLines();
        for (String l : lines) {
            _html.append(l);
            _html.append("\n");
        }
    }

    public static void reset() {
        _html = new StringBuilder();
        _index = 0;
    }

    public static String getDelimitedNames(String delim) throws IOException {
        init();
        
        Set<String> charNames = getCharNames();
        StringBuilder sb = new StringBuilder();
        for (String name : charNames) {
            // sb.append('\'');
            sb.append(name);
            // sb.append('\'');
            sb.append(delim);
        }
        sb.setLength(sb.length() - delim.length()); // remove last delim
        return sb.toString();
    }

    public static Set<String> getCharNames() {
        String startOfTable = "<table style=\"width: 90%; border-collapse: collapse;\">";

        jumpToNextOccurrence(startOfTable);
        jumpToNextOccurrence("</tr>");
        jumpToNextOccurrence("<tr>");

        Set<String> uniqueNames = new HashSet<>();
        String name;
        while ((name = getCharName()) != null) {
            uniqueNames.add(clean(name));
        }
        return uniqueNames;
    }

    private static void jumpToNextOccurrence(String s) {
        String substr = _html.substring(_index);
        int nextIndex = substr.indexOf(s);
        _index += nextIndex;
    }

    private static String getChunkBefore(String s) {
        int oldIndex = _index;
        jumpToNextOccurrence(s);
        int newIndex = _index;
        _index += s.length();
        return _html.substring(oldIndex, newIndex);
    }

    private static String getCharName() {
        try {
            String tableEntry = getChunkBefore("</p></td></tr>").strip();
            String[] lines = tableEntry.split("\n");
            String nameLine = lines[2];
            
            int nameStartsAt = nameLine.indexOf(CRITICAL_STR) + CRITICAL_STR.length();
            int nameEndsAt = nameLine.indexOf("</p>");
            return nameLine.substring(nameStartsAt, nameEndsAt);
        } catch (IndexOutOfBoundsException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    private static String clean(String s) {
        return s.replaceAll("'", "\\'").trim();
    }
    
}
