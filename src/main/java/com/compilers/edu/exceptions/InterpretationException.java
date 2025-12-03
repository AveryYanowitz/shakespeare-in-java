package com.compilers.edu.exceptions;

import com.compilers.edu.util.LocationMaker;

public class InterpretationException extends RuntimeException {
    public InterpretationException(String message, long loc) {
		String locString = LocationMaker.toString(loc);
		super(message + " at " + locString);
	}
}
