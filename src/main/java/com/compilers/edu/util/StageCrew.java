package com.compilers.edu.util;

import java.util.NoSuchElementException;

import com.compilers.edu.exceptions.StagingException;

public class StageCrew extends Actor {
    public static final StageCrew AUTHOR = new StageCrew("William");
    public static final StageCrew GREEK_CHORUS = new StageCrew("Greek Chorus");
    
    private StageCrew(String name) {
        super(name, true);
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
        throw new UnsupportedOperationException("Cannot remember value on stage crew");
    }

    @Override
    public void recall() throws StagingException {
        try {
            _stack.pop();
        } catch (NoSuchElementException e) {
            throw new StagingException(_name+"'s stack is empty!", -1);
        }
    }

    @Override
    public void enter() {
        throw new IllegalArgumentException(_name+" cannot enter the stage!");
    }

    @Override
    public void exit() {
        throw new IllegalArgumentException(_name+" cannot exit the stage!");
    }

    public long replaceTop(long newVal) {
        long oldValue = _stack.pop();
        _stack.push(newVal);
        return oldValue;
    }
    
}
