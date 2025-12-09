package com.compilers.edu.interp;

import java.util.NoSuchElementException;
import java.util.Set;

import com.compilers.edu.exceptions.InterpretationException;
import com.compilers.edu.exceptions.InvalidElementException;
import com.compilers.edu.exceptions.StagingException;
import com.compilers.edu.file_reading.FileUtil;

public class Player extends Actor {
    private static Set<String> validPlyrs = FileUtil.getLineSetOrNone("allchars.txt");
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
    public long peek() {
        return _current;
    }

    @Override
    public void push(long newVal) {
        _current = newVal;
    }

    public void remember() {
        _stack.push(_current);
    }

    @Override
    public long pop() throws StagingException {
        try {
            _current = _stack.pop();
            return _current;
        } catch (NoSuchElementException e) {
            throw new InterpretationException(_name+"'s stack is empty!", -1);
        }
    }

}
