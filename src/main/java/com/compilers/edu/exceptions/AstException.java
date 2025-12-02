package com.compilers.edu.exceptions;

import com.compilers.edu.util.LocationMaker;

public class AstException extends RuntimeException {
    public AstException(String message, long loc) {
        String locString = LocationMaker.toString(loc);
		super(message + " at " + locString);
	}

    public AstException(String message) {
        super("Unable to build AST because\n"+message);
    }
}
