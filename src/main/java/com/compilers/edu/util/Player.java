package com.compilers.edu.util;

import java.util.EmptyStackException;
import java.util.Set;
import java.util.Stack;

import com.compilers.edu.exceptions.InvalidElementException;
import com.compilers.edu.file_reading.FileUtil;

public class Player implements Comparable<Player> {
    private static Set<String> validPlyrs = FileUtil.getLineSetOrNone("allchars.txt");
    private boolean _onstage;
    private String _name;
    private Stack<Long> _stack;
    private long _current;

    public static final Player AUTHOR = new Player("Shakespeare", true);
    
    public Player(String name) {
        if (!validPlyrs.remove(name)) {
            throw new InvalidElementException(name, Player.class);
        }
        this(name, false);
    }

    private Player(String name, boolean initOnstage) {
        _name = name;
        _onstage = initOnstage;
        _stack = new Stack<>();
    }

    public void enter() {
        if (this == AUTHOR) {
            throw new IllegalArgumentException("Author cannot enter the stage!");
        }
        _onstage = true;
    }

    public void exit() {
        if (this == AUTHOR) {
            throw new IllegalArgumentException("Author cannot exit the stage!");
        }
        _onstage = false;
    }

    public long getVal() {
        return _current;
    }

    public void setVal(long newVal) {
        _current = newVal;
    }

    public void remember() {
        _stack.push(_current);
    }

    public void recall() throws EmptyStackException {
        _current = _stack.pop();
    }

    public String getName() {
        return _name;
    }

    public boolean isOnstage() {
        return _onstage;
    }

    @Override
    public String toString() {
        return _name;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Player pl) {
            // Should always return false, but just in case...
            return this == pl || _name.equals(pl._name);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return _name.hashCode();
    }

    @Override
    public int compareTo(Player o) {
        return _name.compareTo(o._name);
    }

}
