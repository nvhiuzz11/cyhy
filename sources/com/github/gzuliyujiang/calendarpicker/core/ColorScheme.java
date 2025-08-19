package com.github.gzuliyujiang.calendarpicker.core;

import java.io.Serializable;

/* loaded from: classes.dex */
public class ColorScheme implements Serializable {
    private int weekTextColor = -13355980;
    private int weekBackgroundColor = 0;
    private int monthTitleTextColor = -13355980;
    private int monthTitleBackgroundColor = 0;
    private int monthBackgroundColor = 0;
    private int monthDividerColor = 0;
    private int dayNormalTextColor = -13355980;
    private int dayInvalidTextColor = -3355444;
    private int dayStressTextColor = -39424;
    private int daySelectTextColor = -1;
    private int dayNormalBackgroundColor = 0;
    private int dayInvalidBackgroundColor = 0;
    private int daySelectBackgroundColor = -1617839;

    public ColorScheme weekTextColor(int color) {
        this.weekTextColor = color;
        return this;
    }

    public int weekTextColor() {
        return this.weekTextColor;
    }

    public ColorScheme weekBackgroundColor(int color) {
        this.weekBackgroundColor = color;
        return this;
    }

    public int weekBackgroundColor() {
        return this.weekBackgroundColor;
    }

    public ColorScheme monthTitleTextColor(int color) {
        this.monthTitleTextColor = color;
        return this;
    }

    public int monthTitleTextColor() {
        return this.monthTitleTextColor;
    }

    public ColorScheme monthTitleBackgroundColor(int color) {
        this.monthTitleBackgroundColor = color;
        return this;
    }

    public int monthTitleBackgroundColor() {
        return this.monthTitleBackgroundColor;
    }

    public ColorScheme monthBackgroundColor(int color) {
        this.monthBackgroundColor = color;
        return this;
    }

    public int monthBackgroundColor() {
        return this.monthBackgroundColor;
    }

    public ColorScheme monthDividerColor(int color) {
        this.monthDividerColor = color;
        return this;
    }

    public int monthDividerColor() {
        return this.monthDividerColor;
    }

    public ColorScheme dayNormalTextColor(int color) {
        this.dayNormalTextColor = color;
        return this;
    }

    public int dayNormalTextColor() {
        return this.dayNormalTextColor;
    }

    public ColorScheme dayInvalidTextColor(int color) {
        this.dayInvalidTextColor = color;
        return this;
    }

    public int dayInvalidTextColor() {
        return this.dayInvalidTextColor;
    }

    public ColorScheme dayStressTextColor(int color) {
        this.dayStressTextColor = color;
        return this;
    }

    public int dayStressTextColor() {
        return this.dayStressTextColor;
    }

    public ColorScheme daySelectTextColor(int color) {
        this.daySelectTextColor = color;
        return this;
    }

    public int daySelectTextColor() {
        return this.daySelectTextColor;
    }

    public ColorScheme dayNormalBackgroundColor(int color) {
        this.dayNormalBackgroundColor = color;
        return this;
    }

    public int dayNormalBackgroundColor() {
        return this.dayNormalBackgroundColor;
    }

    public ColorScheme dayInvalidBackgroundColor(int color) {
        this.dayInvalidBackgroundColor = color;
        return this;
    }

    public int dayInvalidBackgroundColor() {
        return this.dayInvalidBackgroundColor;
    }

    public ColorScheme daySelectBackgroundColor(int color) {
        this.daySelectBackgroundColor = color;
        return this;
    }

    public int daySelectBackgroundColor() {
        return this.daySelectBackgroundColor;
    }
}
