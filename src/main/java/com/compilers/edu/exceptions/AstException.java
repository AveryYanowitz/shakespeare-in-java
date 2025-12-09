package com.compilers.edu.exceptions;

import com.compilers.edu.locations.Locator;

public class AstException extends RuntimeException {
    public AstException(String message, long loc) {
        String locString = Locator.toString(loc);
		super(message + " at " + locString);
	}

    public AstException(String message) {
        super("Unable to build AST because\n"+message);
    }
}
