package com.compilers.edu.interp;

import java.util.ArrayDeque;
import java.util.Deque;

import com.compilers.edu.exceptions.StagingException;

public abstract class Actor implements Comparable<Actor> {
    protected boolean _onstage;
    protected String _name;
    protected Deque<Long> _stack;

    protected Actor(String name, boolean initOnstage) {
        _name = name;
        _onstage = initOnstage;
        _stack = new ArrayDeque<>();
    }

    // --- Abstract Methods --- //

    /**
     * Look at the top value of the Actor's stack without popping it
     * @return The value at the top of the stack
     */
    public abstract long peek();

    /**
     * Push the given value to the Actor's stack
     * @param newVal The value to push
     */
    public abstract void push(long newVal);

    /**
     * Remove and return the top value of the Actor's stack
     * @return The value removed from the stack
     * @throws StagingException If the Actor's stack is empty
     */
    public abstract long pop() throws StagingException;

    /** 
     * Bring this Actor onstage.
     */
    public abstract void enter();

    /**
     * Bring this Actor offstage.
     */
    public abstract void exit();

    // --- Concrete Methods --- //

    /**
     * @return The Actor's name
     */
    public String name() {
        return _name;
    }

    /**
     * @return If the Actor is onstage right now
     */
    public boolean onstage() {
        return _onstage;
    }

    // --- Basic Object Methods --- //

    @Override
    public boolean equals(Object o) {
        if (o instanceof Actor ac) {
            // Should always return false, but just in case...
            return this == ac || _name.equals(ac._name);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return _name.hashCode();
    }

    @Override
    public int compareTo(Actor o) {
        return _name.compareTo(o._name);
    }

    @Override
    public String toString() {
        return _name;
    }

}
