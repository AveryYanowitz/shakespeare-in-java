package com.compilers.edu.locations;

import java.text.ParseException;

import com.github.fracpete.romannumerals4j.RomanNumeralFormat;

public record RomanNumeral (long longVal, String stringVal) implements Comparable<RomanNumeral> {
    private static final RomanNumeralFormat _f = new RomanNumeralFormat();
    private static final RomanNumeral blankNumeral = new RomanNumeral();
    public static final RomanNumeral ONE = new RomanNumeral(1);

    public static final long MAX_VALUE = 3999;

    public RomanNumeral(long longVal) {
        if (longVal == 0) {
            throw new IllegalArgumentException("Cannot instantiate zero-numeral; use RomanNumeral.blank() instead");
        }
        if (longVal < 0 || longVal > MAX_VALUE) {
            throw new IllegalArgumentException("Value "+longVal+"is out of range 0 to 3999 (inclusive)");
        }
        String s = _f.format(longVal);
        this(longVal, s);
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
        return Long.compare(longVal, o.longVal);
    }

    @Override
    public final String toString() {
        return stringVal;
    }

    public RomanNumeral plusOne() {
        return new RomanNumeral(longVal + 1);
    }

}
