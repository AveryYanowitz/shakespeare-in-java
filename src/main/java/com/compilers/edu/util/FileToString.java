package com.compilers.edu.util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FileToString {
    private final String _DIR, _FILENAME;
    

    public FileToString(String filename) {
        _DIR = "src/main/resources/";
        _FILENAME = filename;
    }

    public FileToString(String dir, String filename) {
        _DIR = dir;
        _FILENAME = filename;
        
    }

    public List<String> getLines() throws IOException {
        String nextLine;
        List<String> allLines;
        try (BufferedReader BR = new BufferedReader(new FileReader(_DIR + _FILENAME))) {
            allLines = new ArrayList<>();
            while ((nextLine = BR.readLine()) != null) {
                allLines.add(nextLine);
            }
        }
        return allLines;
    }

    public Set<String> getLineSetOrNone() {
        try {
            List<String> lines = getLines();
            return new HashSet<>(lines);
        } catch (IOException e) {
            System.err.println("WARNING: Unable to parse file "+_DIR+_FILENAME);
            System.err.println(e.getMessage());
            return Set.of();
        }
    }
}
