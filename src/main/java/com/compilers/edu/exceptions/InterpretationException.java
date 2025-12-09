package com.compilers.edu.exceptions;

import com.compilers.edu.locations.Locator;

/** A Comedy of Runtime Errors */
public class InterpretationException extends RuntimeException {
    public InterpretationException(String message, long loc) {
		String locString = Locator.toString(loc);
		super(message + " at " + locString);
	}
}
