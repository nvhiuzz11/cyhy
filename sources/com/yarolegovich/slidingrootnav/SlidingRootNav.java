package com.yarolegovich.slidingrootnav;

/* loaded from: classes2.dex */
public interface SlidingRootNav {
    void closeMenu();

    void closeMenu(boolean z);

    SlidingRootNavLayout getLayout();

    boolean isMenuClosed();

    boolean isMenuLocked();

    boolean isMenuOpened();

    void openMenu();

    void openMenu(boolean z);

    void setMenuLocked(boolean z);
}
