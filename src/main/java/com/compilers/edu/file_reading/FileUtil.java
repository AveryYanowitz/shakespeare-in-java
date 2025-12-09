package com.compilers.edu.file_reading;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import com.compilers.edu.ShakespeareLexer;

public class FileUtil {
    private static final String _DEFAULT_DIR = "src/lib/";
    private static String _dir, _filename;
    

    /**
     * Until this method is called again, either by the user or by another method in this class,
     * all functions will read from the given file, with the directory being _DEFAULT_DIR
     * 
     * @param filename The filename to read from
     */
    public static void configure(String filename) {
        _dir = _DEFAULT_DIR;
        _filename = filename;
    }

    /**
     * Until this method is called again, either by the user or by another method in this class,
     * all functions will read from the given file in the given directory
     * 
     * @param dir The directory to read from
     * @param filename The filename to read from
     */

    public static void configure(String dir, String filename) {
        _dir = dir;
        _filename = filename;
    }

    /**
     * Turn the currently-set file into a list of Strings, with each String representing one line
     * @return All of the lines in order
     * @throws IOException If an error is encountered during file-reading
     */
    public static List<String> getLines() throws IOException {
        String nextLine;
        List<String> allLines;
        try (BufferedReader BR = new BufferedReader(new FileReader(_dir + _filename))) {
            allLines = new ArrayList<>();
            while ((nextLine = BR.readLine()) != null) {
                allLines.add(nextLine);
            }
        }
        return allLines;
    }

    /**
     * Turn the currently-set file into a list of Strings, with each String representing one line
     * 
     * @param filename The filename to read from; this changes the filename of all subsequent calls to this class
     * @return All of the lines in order
     * @throws IOException If an error is encountered during file-reading
     */
    public static List<String> getLines(String filename) throws IOException {
        configure(filename);
        return getLines();
    }

    /**
     * Turn the currently-set file into a list of Strings, with each String representing one line
     * 
     * @param dir The directory to read from; this changes the directory of all subsequent calls to this class
     * @param filename The filename to read from; this changes the filename of all subsequent calls to this class
     * @return All of the lines in order
     * @throws IOException If an error is encountered during file-reading
     */
    public static List<String> getLines(String dir, String filename) throws IOException {
        configure(dir, filename);
        return getLines();
    }

    /**
     * Turn the currently-set file into a Set of Strings, with each String representing one unique line.
     * If the file does not exist, or an IOException is otherwise encountered during file-reading,
     * a warning will be printed and the method will return an empty set.
     * @return All of the unique lines, in no particular order
     */
    public static Set<String> getLineSetOrNone() {
        try {
            List<String> lines = getLines();
            return new HashSet<>(lines);
        } catch (IOException e) {
            System.err.println("WARNING: Unable to parse file "+_dir+_filename);
            System.err.println(e.getMessage());
            return Set.of();
        }
    }

    /**
     * Turn the given file into a Set of Strings, with each String representing one unique line.
     * If the file does not exist, or an IOException is otherwise encountered during file-reading,
     * a warning will be printed and the method will return an empty set.
     * 
     * @param filename The filename to read from; this changes the filename of all subsequent calls to this class
     * @return All of the unique lines, in no particular order
     */
    public static Set<String> getLineSetOrNone(String filename) {
        configure(filename);
        return getLineSetOrNone();
    }

    /**
     * Turn the given file into a Set of Strings, with each String representing one unique line.
     * If the file does not exist, or an IOException is otherwise encountered during file-reading,
     * a warning will be printed and the method will return an empty set.
     * 
     * @param dir The directory to read from; this changes the directory of all subsequent calls to this class
     * @param filename The filename to read from; this changes the filename of all subsequent calls to this class
     * @return All of the unique lines, in no particular order
     */
    public static Set<String> getLineSetOrNone(String dir, String filename) {
        configure(dir, filename);
        return getLineSetOrNone();
    }

    /**
     * Add the elements of a CSV to a Map
     * @param filePath The path to the CSV to read from
     * @param map The Map to mutate
     * @throws IOException If an issue is encountered while reading the CSV
     */
    public static void addFromCsv(String filePath, Map<String, Integer> map) throws IOException {
        try (FileReader fr = new FileReader(filePath)) {            
            CSVParser parser = CSVParser.builder()
                                        .setReader(fr)
                                        .get();
            for (CSVRecord csvRecord : parser) {
                if (csvRecord.getRecordNumber() == 1) {
                    continue; // skip header
                }
                String word = csvRecord.get(0);
                if (word.contains(" ")) {
                    continue;  // we only want single words
                }
                int valence = Integer.parseInt(csvRecord.get(1));
                if (valence < 0) { // I only care about positive/negative,
                    valence = -1;  // not the degree
                } else {
                    valence = 1;
                }
                map.put(word, valence);
            }
        }        
    }

    // -----------

    /**
     * Get an ANTLR4 CommonTokenStream from System.in.
     * @return The user's input as a CommonTokenStream, provided by the Shakespeare lexer
     * @throws RuntimeException if an IOException is reached during lexing
     */
    public static CommonTokenStream tokensFromInput() {
        try {
            Reader inReader = new InputStreamReader(System.in, System.getProperty("stdin.encoding"));
            String readerText = inReader.readAllAsString();
            CharStream charStream = CharStreams.fromString(readerText);
            configure(charStream.toString().strip());

            InputStream in = FileUtil.class.getResourceAsStream("/" + _filename);
            if (in != null) {
                charStream = CharStreams.fromStream(in);
            }
    
            ShakespeareLexer lexer = new ShakespeareLexer(charStream);
            CommonTokenStream tokStream = new CommonTokenStream(lexer);
            tokStream.fill();
            return tokStream;
        } catch (IOException e) {
            throw new RuntimeException();
        }
    }

}
