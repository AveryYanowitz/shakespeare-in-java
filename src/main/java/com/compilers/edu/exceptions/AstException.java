package com.compilers.edu.exceptions;

import com.compilers.edu.util.Location;

public class AstException extends RuntimeException {
    public AstException(String message, Location location) {
		super(message + " at " + location);
	}

    public AstException(String message) {
        super("Unable to build AST because\n"+message);
    }
}
