package com.cinema.gui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.CardLayout;
import java.awt.Dimension;

/** The one application window. It switches between the login, register and signed-in screens. */
public class AppFrame extends JFrame {
    private static final String LOGIN = "login", REGISTER = "register", APP = "app";

    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private AppShell shell;

    /** Applies the system look and feel and opens the window (on the Swing thread). */
    public static void launch(AppContext ctx) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default Swing look and feel is fine if the system one is unavailable.
            }
            new AppFrame(ctx).setVisible(true);
        });
    }

    /** Tells the user that the data files could not be loaded. */
    public static void showStartupError(Exception ex) {
        ex.printStackTrace();
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                "Could not start My Cinema: " + ex.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE));
    }

    public AppFrame(AppContext ctx) {
        super("My Cinema | Book \u00b7 Watch \u00b7 Enjoy");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1360, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        root.setBackground(Theme.BG);
        setContentPane(root);

        root.add(new AuthPages.LoginPage(ctx, () -> cards.show(root, REGISTER), this::showShell), LOGIN);
        root.add(new AuthPages.RegisterPage(ctx, () -> cards.show(root, LOGIN)), REGISTER);
        cards.show(root, LOGIN);
    }

    /** Builds a fresh shell for the user who just signed in. */
    private void showShell() {
        if (shell != null) root.remove(shell);
        shell = new AppShell(ctx, this::logout);
        root.add(shell, APP);
        cards.show(root, APP);
        root.revalidate();
        root.repaint();
    }

    private void logout() {
        ctx.setCurrentUser(null);
        cards.show(root, LOGIN);
    }
}
