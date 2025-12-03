package com.compilers.edu.util;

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

    abstract long getVal();
    abstract void setVal(long newVal);
    abstract void remember();
    abstract void recall() throws StagingException;
    abstract void enter();
    abstract void exit();

    // --- Concrete Methods --- //

    public String name() {
        return _name;
    }

    public boolean onstage() {
        return _onstage;
    }

    // --- Basic Methods --- //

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
