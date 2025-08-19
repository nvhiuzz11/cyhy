package com.github.gzuliyujiang.calendarpicker.core;

/* loaded from: classes.dex */
public class Interval<T> {
    private int lBound;
    private T left;
    private int rBound;
    private T right;

    public int lBound() {
        return this.lBound;
    }

    public void lBound(int lBound) {
        this.lBound = lBound;
    }

    public T left() {
        return this.left;
    }

    public Interval<T> left(T left) {
        this.left = left;
        return this;
    }

    public int rBound() {
        return this.rBound;
    }

    public void rBound(int rBound) {
        this.rBound = rBound;
    }

    public T right() {
        return this.right;
    }

    public Interval<T> right(T right) {
        this.right = right;
        return this;
    }

    public boolean bothNoNull() {
        return (left() == null || right() == null) ? false : true;
    }
}
