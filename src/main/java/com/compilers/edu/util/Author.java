package com.compilers.edu.util;

import java.util.EmptyStackException;

import com.compilers.edu.exceptions.StagingException;

public class Author extends Player {
    public static final Author INSTANCE = new Author();
    
    private int _updates, _cache;
    private Author() {
        super("William", true);
        _updates = _cache = 0;
        _current = -1;
    }

    public void saveUpdates() {
        _cache = _updates;
    }

    public boolean updatedSinceSave() {
        return _updates > _cache;
    }

    public Location toLocation() {
        return Location.fromLong(getVal());
    }

    @Override
    public long getVal() {
        return _stack.peek();
    }

    @Override
    public void setVal(long newVal) {
        _stack.push(newVal);
        _updates++;
    }

    @Override
    public void remember() {
        throw new UnsupportedOperationException("Cannot remember value on Author");
    }

    @Override
    public void recall() throws StagingException {
        try {
            _stack.pop();
            // _updates++;
        } catch (EmptyStackException e) {
            throw new StagingException("Curtain call with no return value", null);
        }
    }
    
}
