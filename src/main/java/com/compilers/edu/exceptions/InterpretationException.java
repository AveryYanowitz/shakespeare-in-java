package com.compilers.edu.exceptions;

import com.compilers.edu.util.Location;

public class InterpretationException extends RuntimeException {
    public InterpretationException(String message, Location location) {
		super(message + " at " + location);
	}
}
