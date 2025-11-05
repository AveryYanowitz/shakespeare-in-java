package com.compilers.edu.util;

public class Tagged<T> implements Comparable<Tagged<T>> {
    private static int _nextUid = 0;

    private final T _item;
    private final int _uid;

    public Tagged(T x) {
        _item = x;
        _uid = _nextUid;
        
        _nextUid++;
    }
    
    @Override
    public int compareTo(Tagged<T> o) {
        return Integer.compare(_uid, o._uid);
    }

    @Override
    public String toString() {
        return _item + "#" + _uid;
    }

    /**
     * @return The tagged item
     */
    public T getItem() {
        return _item;
    }

    /**
     * @return The uid of this item
     */
    public int getUid() {
        return _uid;
    }

}
