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

    public abstract long peek();
    public abstract void push(long newVal);
    public abstract long pop() throws StagingException;
    public abstract void enter();
    public abstract void exit();

    // --- Concrete Methods --- //

    public String name() {
        return _name;
    }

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
