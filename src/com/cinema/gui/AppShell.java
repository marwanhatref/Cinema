package com.cinema.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;

/** The signed-in window layout: sidebar, title bar and the content area that hosts the pages. */
final class AppShell extends JPanel implements Page.Navigator {
    private final AppContext ctx;
    private final JLabel pageTitle = new JLabel("Dashboard");
    private final JPanel content = new JPanel(new BorderLayout());

    AppShell(AppContext ctx, Runnable onLogout) {
        super(new BorderLayout());
        this.ctx = ctx;
        setBackground(BG);
        add(new Sidebar(ctx, this, onLogout), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG);
        top.setBorder(new EmptyBorder(20, 28, 14, 28));
        pageTitle.setForeground(TEXT);
        pageTitle.setFont(Theme.font(Font.BOLD, 23));
        JLabel account = muted(ctx.getCurrentUser().getFullName() + "   \u00b7   " + (ctx.isAdmin() ? "Administrator" : "Customer"));
        top.add(pageTitle, BorderLayout.WEST);
        top.add(account, BorderLayout.EAST);
        main.add(top, BorderLayout.NORTH);

        content.setBackground(BG);
        content.setBorder(new EmptyBorder(0, 28, 24, 28));
        main.add(content, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);
        navigate("Dashboard");
    }

    /** Opens a page, rebuilding it so it always shows fresh data. */
    @Override public void navigate(String page) {
        pageTitle.setText(page);
        content.removeAll();
        content.add(createPage(page), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private Page createPage(String page) {
        switch (page) {
            case "Movies": return new MoviesPage(ctx, this);
            case "Halls": return new HallsPage(ctx, this);
            case "Shows": return new ShowsPage(ctx, this);
            case "Bookings":
            case "My Bookings": return new BookingsPage(ctx, this);
            case "Reports": return new ReportsPage(ctx, this);
            case "Users": return new UserPages.UsersPage(ctx, this);
            case "Profile": return new UserPages.ProfilePage(ctx, this);
            default: return new DashboardPage(ctx, this);
        }
    }

    /** Left navigation menu. Shows different entries for admins and customers. */
    static final class Sidebar extends JPanel {
        private static final String[] ADMIN_PAGES = {"Dashboard", "Movies", "Halls", "Shows", "Bookings", "Reports", "Users", "Profile"};
        private static final String[] CUSTOMER_PAGES = {"Dashboard", "Movies", "My Bookings", "Profile"};

        Sidebar(AppContext ctx, Page.Navigator nav, Runnable onLogout) {
            setPreferredSize(new Dimension(225, 0));
            setBackground(SIDEBAR);
            setBorder(new MatteBorder(0, 0, 0, 1, LINE));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

            JLabel brand = new JLabel("My Cinema", Icons.reel(30, ACCENT), SwingConstants.LEFT);
            brand.setIconTextGap(10);
            brand.setForeground(ACCENT);
            brand.setFont(Theme.font(Font.BOLD, 21));
            brand.setBorder(new EmptyBorder(25, 22, 30, 8));
            brand.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(brand);

            for (String page : ctx.isAdmin() ? ADMIN_PAGES : CUSTOMER_PAGES) {
                JButton b = navButton(page);
                b.addActionListener(e -> nav.navigate(page));
                add(b);
            }

            add(Box.createVerticalGlue());
            JButton logout = navButton("Log out", Icons.logout(18, TEXT));
            logout.addActionListener(e -> onLogout.run());
            add(logout);
            add(Box.createVerticalStrut(20));
        }
    }
}
