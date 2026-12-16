package com.cinema.gui;

import java.awt.BorderLayout;
import javax.swing.JPanel;



/** Base class of every screen shown in the content area of the main window. */
abstract class Page extends JPanel {
    protected final AppContext ctx;
    protected final Navigator nav;

    protected Page(AppContext ctx, Navigator nav) {
        super(new BorderLayout(0, 16));
        this.ctx = ctx;
        this.nav = nav;
        setBackground(Theme.BG);
    }

    protected void msg(String text, int type) { Ui.msg(this, text, type); }

    protected boolean confirm(String text) { return Ui.confirm(this, text); }

    /** Lets a page ask the application shell to open (or rebuild) another page. */
    @FunctionalInterface
    interface Navigator {
        void navigate(String page);
    }
}
