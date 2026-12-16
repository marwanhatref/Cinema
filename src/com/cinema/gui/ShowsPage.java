package com.cinema.gui;

import com.cinema.model.Hall;
import com.cinema.model.Movie;
import com.cinema.model.Show;
import java.awt.BorderLayout;
import java.awt.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;

/** Show schedule table; admins can schedule, edit and delete shows. */
final class ShowsPage extends Page {
    ShowsPage(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        DefaultTableModel model = tableModel(new String[]{"Show ID", "Movie", "Hall", "Start date/time", "Price"});
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Show s : ctx.shows.getAllShows()) {
            Movie m = ctx.movies.getMovieById(s.getMovieId());
            Hall h = ctx.halls.getHallById(s.getHallId());
            model.addRow(new Object[]{s.getShowId(), m == null ? s.getMovieId() : m.getTitle(),
                    h == null ? s.getHallId() : h.getName(), s.getStartDateTime().format(format),
                    String.format("%.2f", s.getTicketPrice())});
        }
        JTable table = table(model);
        add(tableScroll(table), BorderLayout.CENTER);
        if (!ctx.isAdmin()) return;

        JButton add = button("+ Schedule show", PURPLE), edit = button("Edit selected", PANEL2), del = button("Delete", RED);
        add(actions(add, edit, del), BorderLayout.NORTH);
        add.addActionListener(e -> { if (showForm(this, ctx, null)) nav.navigate("Shows"); });
        edit.addActionListener(e -> {
            Show s = selectedShow(table);
            if (s != null && showForm(this, ctx, s)) nav.navigate("Shows");
        });
        del.addActionListener(e -> {
            Show s = selectedShow(table);
            if (s != null && confirm("Delete this show?")) {
                ctx.shows.deleteShow(s.getShowId());
                nav.navigate("Shows");
            }
        });
    }

    private Show selectedShow(JTable t) {
        int r = t.getSelectedRow();
        return r < 0 ? null : ctx.shows.getShowById(String.valueOf(t.getValueAt(r, 0)));
    }

    /** Shows the form. Returns true when a show was saved. */
    private static boolean showForm(Component parent, AppContext ctx, Show s) {
        if (ctx.movies.getAllMovies().isEmpty() || ctx.halls.getAllHalls().isEmpty()) {
            Ui.msg(parent, "Add at least one movie and one hall first.", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        JComboBox<Movie> movie = new JComboBox<>(ctx.movies.getAllMovies().toArray(new Movie[0]));
        movie.setRenderer((l, v, i, f, fo) -> new JLabel(v == null ? "" : v.getTitle()));
        JComboBox<Hall> hall = new JComboBox<>(ctx.halls.getAllHalls().toArray(new Hall[0]));
        hall.setRenderer((l, v, i, f, fo) -> new JLabel(v == null ? "" : v.getName()));
        JTextField date = field("yyyy-MM-ddTHH:mm"), price = field("Ticket price");
        if (s != null) {
            movie.setSelectedItem(ctx.movies.getMovieById(s.getMovieId()));
            hall.setSelectedItem(ctx.halls.getHallById(s.getHallId()));
            date.setText(s.getStartDateTime().toString());
            price.setText("" + s.getTicketPrice());
        }
        JComponent[] comps = s == null ? new JComponent[]{movie, hall, date, price} : new JComponent[]{date, price};
        String[] labels = s == null ? new String[]{"Movie", "Hall", "Start date/time", "Ticket price"}
                : new String[]{"Start date/time", "Ticket price"};
        int r = JOptionPane.showConfirmDialog(parent, formGrid(labels, comps), s == null ? "Schedule show" : "Edit show",
                JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) return false;
        try {
            LocalDateTime dt = LocalDateTime.parse(date.getText().trim());
            double pr = Double.parseDouble(price.getText().trim());
            boolean ok = s == null
                    ? ctx.shows.addShow(((Movie) movie.getSelectedItem()).getMovieId(), ((Hall) hall.getSelectedItem()).getHallId(), dt, pr)
                    : ctx.shows.updateShow(s.getShowId(), dt, pr);
            if (!ok) Ui.msg(parent, "Could not save show.", JOptionPane.ERROR_MESSAGE);
            return ok;
        } catch (Exception ex) {
            Ui.msg(parent, "Use date/time format yyyy-MM-ddTHH:mm and a valid price.", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
}
