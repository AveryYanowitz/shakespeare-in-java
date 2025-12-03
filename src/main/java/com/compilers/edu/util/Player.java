package com.compilers.edu.util;

import java.util.Deque;
import java.util.NoSuchElementException;
import java.util.Set;

import com.compilers.edu.exceptions.InvalidElementException;
import com.compilers.edu.file_reading.FileUtil;

public class Player extends Actor {
    private static Set<String> validPlyrs = FileUtil.getLineSetOrNone("allchars.txt");
    protected boolean _onstage;
    protected String _name;
    protected Deque<Long> _stack;
    protected long _current;
    
    public Player(String name) {
        if (!validPlyrs.remove(name)) {
            throw new InvalidElementException(name, Player.class);
        }
        super(name, false);
    }

    @Override
    public void enter() {
        _onstage = true;
    }

    @Override
    public void exit() {
        _onstage = false;
    }

    @Override
    public long getVal() {
        return _current;
    }

    @Override
    public void setVal(long newVal) {
        _current = newVal;
    }

    @Override
    public void remember() {
        _stack.push(_current);
    }

    @Override
    public void recall() throws NoSuchElementException {
        _current = _stack.pop();
    }

}
