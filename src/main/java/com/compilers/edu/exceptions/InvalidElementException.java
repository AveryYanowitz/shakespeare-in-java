package com.compilers.edu.exceptions;

import com.compilers.edu.util.Location;

public class InvalidElementException extends RuntimeException {
    public InvalidElementException(String obj, Class<?> type) {
        String className = type.getSimpleName();
        super("Invalid element "+obj+" from class "+className);
    }

    public InvalidElementException(String obj, Class<?> type, Location loc) {
        String className = type.getSimpleName();
        super("Invalid element "+obj+" from class "+className+" at "+loc);
    }

}
