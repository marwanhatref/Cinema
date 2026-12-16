package com.cinema.gui;

import com.cinema.model.Admin;
import com.cinema.model.User;
import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;

/** Pages about users: the admin user list and the signed-in user's own profile. */
final class UserPages {
    private UserPages() { }

    /** Read-only list of registered users (admin). */
    static final class UsersPage extends Page {
        UsersPage(AppContext ctx, Navigator nav) {
            super(ctx, nav);
            DefaultTableModel model = tableModel(new String[]{"User ID", "Username", "Full name", "Email", "Role"});
            for (User u : ctx.users.getAllUsers())
                model.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getFullName(), u.getEmail(),
                        u instanceof Admin ? "Admin" : "Customer"});
            add(tableScroll(table(model)), BorderLayout.CENTER);
        }
    }

    /** Lets the signed-in user change their name, email and password (the user ID never changes). */
    static final class ProfilePage extends Page {
        ProfilePage(AppContext ctx, Navigator nav) {
            super(ctx, nav);
            User user = ctx.getCurrentUser();
            JPanel c = cardPanel();
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
            c.add(heading("Your profile"));
            c.add(Box.createVerticalStrut(8));
            c.add(muted("User ID: " + user.getUserId() + "  \u00b7  This ID cannot be changed."));
            c.add(Box.createVerticalStrut(18));
            JTextField full = field("Full name"), email = field("Email address");
            JPasswordField password = passField("New password (leave blank to keep current)");
            full.setText(user.getFullName());
            email.setText(user.getEmail());
            c.add(muted("Full name")); c.add(Box.createVerticalStrut(5)); c.add(full); c.add(Box.createVerticalStrut(12));
            c.add(muted("Email address")); c.add(Box.createVerticalStrut(5)); c.add(email); c.add(Box.createVerticalStrut(12));
            c.add(muted("New password")); c.add(Box.createVerticalStrut(5)); c.add(password); c.add(Box.createVerticalStrut(18));
            JButton save = button("Save profile", PURPLE);
            save.setAlignmentX(Component.LEFT_ALIGNMENT);
            c.add(save);
            save.addActionListener(e -> {
                if (full.getText().isBlank() || email.getText().isBlank()) {
                    msg("Full name and email are required.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String newPassword = new String(password.getPassword());
                if (ctx.users.updateProfile(user.getUserId(), full.getText().trim(), email.getText().trim(), newPassword)) {
                    ctx.setCurrentUser(ctx.users.login(user.getUsername(), newPassword.isBlank() ? user.getPassword() : newPassword));
                    msg("Profile updated.", JOptionPane.INFORMATION_MESSAGE);
                    nav.navigate("Profile");
                } else {
                    msg("Could not update profile.", JOptionPane.ERROR_MESSAGE);
                }
            });
            add(c, BorderLayout.NORTH);
        }
    }
}
