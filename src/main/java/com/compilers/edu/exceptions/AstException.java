package com.compilers.edu.exceptions;

public class AstException extends RuntimeException {
    public AstException(String message, long loc) {
		super(message + " at " + loc);
	}

    public AstException(String message) {
        super("Unable to build AST because\n"+message);
    }
}
