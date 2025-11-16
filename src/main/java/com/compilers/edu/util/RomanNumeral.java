package com.compilers.edu.util;

import java.text.ParseException;

import com.github.fracpete.romannumerals4j.RomanNumeralFormat;

public record RomanNumeral (int intVal, String stringVal) implements Comparable<RomanNumeral> {
    private static final RomanNumeralFormat _f = new RomanNumeralFormat();
    private static final RomanNumeral blankNumeral = new RomanNumeral();
    public static final RomanNumeral ONE = new RomanNumeral(1);

    public RomanNumeral(int intVal) {
        if (intVal == 0) {
            throw new IllegalArgumentException("Cannot instantiate zero-numeral; use RomanNumeral.blank() instead");
        }
        String s = _f.format(intVal);
        this(intVal, s);
    }

    public RomanNumeral(String stringVal) throws ParseException {
        int i = _f.parse(stringVal).intValue();
        this(i, stringVal);
    }

    private RomanNumeral() {
        this(0, "");
    }

    public static RomanNumeral blank() {
        return blankNumeral;
    }

    @Override
    public int compareTo(RomanNumeral o) {
        return Integer.compare(intVal, o.intVal);
    }

    @Override
    public final String toString() {
        return stringVal;
    }

    public RomanNumeral plusOne() {
        return new RomanNumeral(intVal + 1);
    }

}
