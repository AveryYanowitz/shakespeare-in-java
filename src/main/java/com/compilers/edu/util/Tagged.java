package com.compilers.edu.util;

public class Tagged<T> implements Comparable<Tagged<T>> {
    private static int _nextUid = 0;

    private final T _item;
    private final int _uid;
    private final Player _player;

    public Tagged(T x, Player player) {
        _item = x;
        _uid = _nextUid;
        _player = player;
        
        _nextUid++;
    }
    
    @Override
    public int compareTo(Tagged<T> o) {
        return Integer.compare(_uid, o._uid);
    }

    @Override
    public String toString() {
        return _item + "#" + _uid + " (" + _player + ")";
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

    /**
     * @return The player this item references (may be null)
     */
    public Player getPlayer() {
        return _player;
    }    

}

