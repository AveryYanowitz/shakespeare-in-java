package com.compilers.edu.exceptions;

import com.compilers.edu.util.Locator;

public class InterpretationException extends RuntimeException {
    public InterpretationException(String message, long loc) {
		String locString = Locator.toString(loc);
		super(message + " at " + locString);
	}
}
