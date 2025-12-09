package com.compilers.edu.locations;

import java.text.ParseException;

import com.github.fracpete.romannumerals4j.RomanNumeralFormat;

public record RomanNumeral (long longVal, String stringVal) implements Comparable<RomanNumeral> {
    private static final RomanNumeralFormat _f = new RomanNumeralFormat();
    private static final RomanNumeral blankNumeral = new RomanNumeral();
    public static final RomanNumeral ONE = new RomanNumeral(1);

    public static final long MAX_VALUE = 3999;

    /**
     * Create a RomanNumeral with the given numerical value
     * @param longVal The value
     * @throws IllegalArgumentException If longVal is less than 1 or greater than 3999
     */
    public RomanNumeral(long longVal) throws IllegalArgumentException {
        if (longVal == 0) {
            throw new IllegalArgumentException("Cannot instantiate zero-numeral; use RomanNumeral.blank() instead");
        }
        if (longVal < 0 || longVal > MAX_VALUE) {
            throw new IllegalArgumentException("Value "+longVal+"is out of range 0 to 3999 (inclusive)");
        }
        String s = _f.format(longVal);
        this(longVal, s);
    }

    /**
     * Create a RomanNumeral with the given string form
     * @param stringVal The string representation
     * @throws ParseException If the given string does not represent a valid RomanNumeral
     */
    public RomanNumeral(String stringVal) throws ParseException {
        int i = _f.parse(stringVal).intValue();
        this(i, stringVal);
    }

    private RomanNumeral() {
        this(0, "0");
    }

    /**
     * Returns a RomanNumeral object representing the number zero.
     * @return A singleton instance (the same every time you call this function)
     */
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

    /**
     * The roman numeral representing this value plus one
     * @return A new RomanNumeral instance
     * @throws IllegalArgumentException If this represents 3999
     */
    public RomanNumeral plusOne() throws IllegalArgumentException {
        return new RomanNumeral(longVal + 1);
    }

}
