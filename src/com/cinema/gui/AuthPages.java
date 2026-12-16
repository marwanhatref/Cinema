package com.cinema.gui;

import com.cinema.model.User;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;

//  The two screens shown before a user signs in 
final class AuthPages {
    private AuthPages() {
    }

    // sign in screen
    static final class LoginPage extends JPanel {
        LoginPage(AppContext ctx, Runnable showRegister, Runnable onLoggedIn) {
            super(new GridBagLayout());
            setBackground(BG);

            JPanel wrap = new JPanel(new GridLayout(1, 2, 0, 0));
            wrap.setPreferredSize(new Dimension(940, 570));
            wrap.setBackground(PANEL);
            wrap.setBorder(new LineBorder(LINE, 1, true));

            JPanel brand = new JPanel(new GridBagLayout());
            brand.setBackground(BRAND_PANEL);
            JLabel art = new JLabel(Icons.reel(112, new Color(197, 159, 255)));
            JLabel logo = new JLabel("MY CINEMA", SwingConstants.CENTER);
            logo.setFont(Theme.font(Font.BOLD, 34));
            logo.setForeground(new Color(197, 159, 255));
            JLabel tagline = new JLabel("BOOK  \u00b7  WATCH  \u00b7  ENJOY", SwingConstants.CENTER);
            tagline.setForeground(MUTED);
            tagline.setFont(Theme.font(Font.BOLD, 12));
            for (JComponent c : new JComponent[] { art, logo, tagline })
                c.setAlignmentX(Component.CENTER_ALIGNMENT);
            JPanel brandStack = new JPanel();
            brandStack.setOpaque(false);
            brandStack.setLayout(new BoxLayout(brandStack, BoxLayout.Y_AXIS));
            brandStack.add(Box.createVerticalGlue());
            brandStack.add(art);
            brandStack.add(Box.createVerticalStrut(18));
            brandStack.add(logo);
            brandStack.add(Box.createVerticalStrut(8));
            brandStack.add(tagline);
            brandStack.add(Box.createVerticalGlue());
            brand.add(brandStack);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(PANEL);
            JTextField username = field("Username");
            JPasswordField password = passField("Password");
            JButton login = button("Sign in", PURPLE);
            JButton register = linkButton("Create a customer account");
            JPanel fields = new JPanel();
            fields.setOpaque(false);
            fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
            fields.add(heading("Welcome back"));
            fields.add(Box.createVerticalStrut(7));
            fields.add(muted("Sign in to continue to My Cinema"));
            fields.add(Box.createVerticalStrut(24));
            fields.add(fieldLabel("Username"));
            fields.add(Box.createVerticalStrut(6));
            fields.add(username);
            fields.add(Box.createVerticalStrut(14));
            fields.add(fieldLabel("Password"));
            fields.add(Box.createVerticalStrut(6));
            fields.add(password);
            fields.add(Box.createVerticalStrut(22));
            fields.add(login);
            fields.add(Box.createVerticalStrut(15));
            fields.add(register);
            for (Component c : fields.getComponents())
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            fields.setPreferredSize(new Dimension(330, 340));
            form.add(fields);

            login.addActionListener(e -> {
                User u = ctx.users.login(username.getText().trim(), new String(password.getPassword()));
                if (u == null) {
                    msg(this, "Invalid username or password.", JOptionPane.ERROR_MESSAGE);
                } else {
                    ctx.setCurrentUser(u);
                    onLoggedIn.run();
                }
            });
            register.addActionListener(e -> showRegister.run());

            wrap.add(brand);
            wrap.add(form);
            add(wrap);
        }
    }

    // Customer registration screen
    static final class RegisterPage extends JPanel {
        RegisterPage(AppContext ctx, Runnable showLogin) {
            super(new GridBagLayout());
            setBackground(BG);

            JPanel form = new JPanel();
            form.setBackground(PANEL);
            form.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(35, 42, 35, 42)));
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.setPreferredSize(new Dimension(440, 610));

            JTextField full = field("Full name"), user = field("Username"), email = field("Email address");
            JPasswordField pass = passField("Password"), confirm = passField("Confirm password");
            form.add(heading("Create your account"));
            form.add(Box.createVerticalStrut(7));
            form.add(muted("Join My Cinema and book your next movie."));
            form.add(Box.createVerticalStrut(20));
            String[] labels = { "Full name", "Username", "Email address", "Password", "Confirm password" };
            JComponent[] inputs = { full, user, email, pass, confirm };
            for (int i = 0; i < inputs.length; i++) {
                form.add(fieldLabel(labels[i]));
                form.add(Box.createVerticalStrut(5));
                form.add(inputs[i]);
                form.add(Box.createVerticalStrut(10));
            }
            JButton create = button("Create account", PURPLE), back = linkButton("Back to sign in");
            form.add(Box.createVerticalStrut(8));
            form.add(create);
            form.add(Box.createVerticalStrut(12));
            form.add(back);

            for (Component c : form.getComponents())
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);

            create.addActionListener(e -> {
                if (full.getText().isBlank() || user.getText().isBlank() || email.getText().isBlank()
                        || pass.getPassword().length == 0) {
                    msg(this, "Please complete all fields.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!Arrays.equals(pass.getPassword(), confirm.getPassword())) {
                    msg(this, "Passwords do not match.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (ctx.users.registerCustomer(user.getText().trim(), new String(pass.getPassword()),
                        full.getText().trim(), email.getText().trim())) {
                    msg(this, "Account created. You can now sign in.", JOptionPane.INFORMATION_MESSAGE);
                    showLogin.run();
                } else {
                    msg(this, "Could not register. The username may already exist.", JOptionPane.ERROR_MESSAGE);
                }
            });
            back.addActionListener(e -> showLogin.run());
            add(form);
        }
    }
}
