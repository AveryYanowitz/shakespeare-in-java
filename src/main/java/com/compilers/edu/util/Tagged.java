package com.compilers.edu.util;

public record Tagged<T>(T item, int uid, Location loc) implements Comparable<Tagged<T>> {
    private static int _nextUid = 0;

    /**
     * Do not call this method. Call the non-canonical constructor instead.
     * @param item The item to tag
     * @param uid This will be ignored and replaced with the next unused UID.
     * @param loc The location of the item
     */
    public Tagged(T item, int uid, Location loc) {
        this.item = item;
        this.uid = _nextUid;
        this.loc = loc;
        _nextUid++;
    }

    /**
     * Creates a new Tagged wrapper around the given item,
     * associated with the next unused UID
     * @param item The item to tag
     * @param loc The location of the item
     */
    public Tagged(T item, Location loc) {
        this(item, 0, loc);
    }
    
    @Override
    public int compareTo(Tagged<T> o) {
        return Integer.compare(uid, o.uid);
    }

    @Override
    public String toString() {
        return item + "#" + uid;
    }
}
