package com.compilers.edu.exceptions;

import com.compilers.edu.locations.Locator;

public class InvalidElementException extends RuntimeException {
    public InvalidElementException(String obj, Class<?> type) {
        String className = type.getSimpleName();
        super("Invalid element "+obj+" from class "+className);
    }

    public InvalidElementException(String obj, Class<?> type, long loc) {
        String className = type.getSimpleName();
        String locString = Locator.toString(loc);
        super("Invalid element "+obj+" from class "+className+" at "+locString);
    }

    public InvalidElementException(String obj, Class<?> type, String explanation) {
        String className = type.getSimpleName();
        super("Invalid element "+obj+" from class "+className+" because "+explanation);
    }

}
