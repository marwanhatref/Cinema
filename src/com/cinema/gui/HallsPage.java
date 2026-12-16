package com.cinema.gui;

import com.cinema.model.Hall;
import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;

/** Cinema halls table; admins can add, rename and delete halls. */
final class HallsPage extends Page {
    HallsPage(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        DefaultTableModel model = tableModel(new String[]{"Hall ID", "Hall name", "Capacity"});
        for (Hall h : ctx.halls.getAllHalls()) model.addRow(new Object[]{h.getHallId(), h.getName(), h.getCapacity()});
        JTable table = table(model);
        add(tableScroll(table), BorderLayout.CENTER);
        if (!ctx.isAdmin()) return;

        JButton add = button("+ Add hall", PURPLE), edit = button("Edit name", PANEL2), del = button("Delete", RED);
        add(actions(add, edit, del), BorderLayout.NORTH);
        add.addActionListener(e -> { if (hallForm(this, ctx, null)) nav.navigate("Halls"); });
        edit.addActionListener(e -> {
            Hall h = selectedHall(table);
            if (h != null && hallForm(this, ctx, h)) nav.navigate("Halls");
        });
        del.addActionListener(e -> {
            Hall h = selectedHall(table);
            if (h != null && confirm("Delete hall " + h.getName() + "?")) {
                ctx.halls.deleteHall(h.getHallId());
                nav.navigate("Halls");
            }
        });
    }

    private Hall selectedHall(JTable t) {
        int r = t.getSelectedRow();
        return r < 0 ? null : ctx.halls.getHallById(String.valueOf(t.getValueAt(r, 0)));
    }

    /** Shows the form. Returns true when a hall was saved. */
    private static boolean hallForm(Component parent, AppContext ctx, Hall h) {
        JTextField name = field("Hall name"), rows = field("Number of rows"), seats = field("Seats per row");
        if (h != null) name.setText(h.getName());
        JComponent[] comps = h == null ? new JComponent[]{name, rows, seats} : new JComponent[]{name};
        String[] labels = h == null ? new String[]{"Name", "Rows", "Seats per row"} : new String[]{"Name"};
        int r = JOptionPane.showConfirmDialog(parent, formGrid(labels, comps), h == null ? "Add hall" : "Edit hall",
                JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) return false;
        try {
            boolean ok = h == null
                    ? ctx.halls.addHall(name.getText().trim(), Integer.parseInt(rows.getText()), Integer.parseInt(seats.getText()))
                    : ctx.halls.updateHallName(h.getHallId(), name.getText().trim());
            if (!ok) Ui.msg(parent, "Could not save hall.", JOptionPane.ERROR_MESSAGE);
            return ok;
        } catch (Exception ex) {
            Ui.msg(parent, "Enter valid positive row and seat counts.", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
}
