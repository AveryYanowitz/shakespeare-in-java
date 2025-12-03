package com.compilers.edu.util;

import java.util.NoSuchElementException;

import com.compilers.edu.exceptions.StagingException;

public class StageCrew extends Player {
    public static final StageCrew INSTANCE = new StageCrew();
    
    private StageCrew() {
        super("William", true);
    }

    @Override
    public long getVal() {
        return _stack.peek();
    }

    public int size() {
        return _stack.size();
    }

    @Override
    public void setVal(long newVal) {
        _stack.push(newVal);
    }

    @Override
    public void remember() {
        throw new UnsupportedOperationException("Cannot remember value on Author");
    }

    @Override
    public void recall() throws StagingException {
        try {
            _stack.pop();
        } catch (NoSuchElementException e) {
            throw new StagingException("Author stack is empty!", -1);
        }
    }

    public long replaceTop(long newVal) {
        long oldValue = _stack.pop();
        _stack.push(newVal);
        return oldValue;
    }
    
}
