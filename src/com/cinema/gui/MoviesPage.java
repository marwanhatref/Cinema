package com.cinema.gui;

import com.cinema.model.Movie;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;
import static com.cinema.gui.Widgets.*;

/** Searchable movie catalogue. Admins can also add, edit and delete movies from here. */
final class MoviesPage extends Page {
    MoviesPage(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        JPanel head = new JPanel(new BorderLayout(10, 0));
        head.setOpaque(false);
        JTextField search = field("Search movies...");
        head.add(search, BorderLayout.CENTER);
        if (ctx.isAdmin()) {
            JButton add = button("+ Add movie", PURPLE);
            add.addActionListener(e -> { if (movieForm(this, ctx, null)) nav.navigate("Movies"); });
            head.add(add, BorderLayout.EAST);
        }
        add(head, BorderLayout.NORTH);

        MovieGrid grid = new MovieGrid(ctx, nav);
        onTextChange(search, () -> grid.filter(search.getText()));
        add(grid, BorderLayout.CENTER);
    }

    /** Shows the form. Returns true when a movie was saved. */
    private static boolean movieForm(Component parent, AppContext ctx, Movie m) {
        JTextField title = field("Title"), genre = field("Genre"), duration = field("Duration in minutes");
        JTextArea desc = new JTextArea(4, 22);
        styleArea(desc);
        JTextField poster = field("Optional poster image path");
        JButton choose = button("Choose image", PANEL2);
        JPanel fileRow = new JPanel(new java.awt.BorderLayout(6, 0));
        fileRow.setOpaque(false);
        fileRow.add(poster);
        fileRow.add(choose, java.awt.BorderLayout.EAST);
        choose.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) poster.setText(fc.getSelectedFile().getAbsolutePath());
        });
        if (m != null) {
            title.setText(m.getTitle());
            genre.setText(m.getGenre());
            duration.setText("" + m.getDurationMinutes());
            desc.setText(m.getDescription());
        }
        JPanel form = formGrid(new String[]{"Movie title", "Genre", "Duration (minutes)", "Description", "Poster"},
                new JComponent[]{title, genre, duration, new JScrollPane(desc), fileRow});
        int r = JOptionPane.showConfirmDialog(parent, form, m == null ? "Add movie" : "Edit movie",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return false;
        try {
            int minutes = Integer.parseInt(duration.getText().trim());
            boolean ok = m == null
                    ? ctx.movies.addMovie(title.getText().trim(), genre.getText().trim(), minutes, desc.getText().trim(),
                            poster.getText().isBlank() ? null : new File(poster.getText().trim()))
                    : ctx.movies.updateMovie(m.getMovieId(), title.getText().trim(), genre.getText().trim(), minutes, desc.getText().trim());
            if (!ok) Ui.msg(parent, "The movie could not be saved.", JOptionPane.ERROR_MESSAGE);
            return ok;
        } catch (Exception ex) {
            Ui.msg(parent, "Enter a valid duration and complete the required fields.", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    /** A scrollable, wrapping grid of movie cards that can be filtered by title or genre. */
    static final class MovieGrid extends JScrollPane {
        private final AppContext ctx;
        private final Navigator nav;
        private final WrapPanel list = new WrapPanel();

        MovieGrid(AppContext ctx, Navigator nav) {
            this.ctx = ctx;
            this.nav = nav;
            setViewportView(list);
            Ui.plainScroll(this);
            filter("");
        }

        void filter(String query) {
            String q = query.trim().toLowerCase();
            list.removeAll();
            for (Movie m : ctx.movies.getAllMovies())
                if (m.getTitle().toLowerCase().contains(q) || m.getGenre().toLowerCase().contains(q))
                    list.add(new MovieCard(ctx, m, nav));
            list.revalidate();
            list.repaint();
        }
    }

    /** One movie in the "Now showing" / "Movies" grid: poster, title, genre and the action buttons. */
    static final class MovieCard extends JPanel {
        static final int CARD_W = 250, CARD_H = 480;
        static final int POSTER_W = 200, POSTER_H = 300;   // 2:3, the usual movie poster ratio
        private static final int CONTENT_W = 208;           // card width minus border and padding

        MovieCard(AppContext ctx, Movie m, Navigator nav) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(PANEL);
            setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(20, 20, 20, 20)));
            Dimension size = new Dimension(CARD_W, CARD_H);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);

            // Every child is centred, so the card never mixes alignments (which made BoxLayout clip the button).
            JLabel poster = new JLabel("MY CINEMA", SwingConstants.CENTER);
            poster.setFont(Theme.font(Font.BOLD, 17));
            poster.setForeground(MUTED);
            poster.setOpaque(true);
            poster.setBackground(PANEL2);
            fixSize(poster, POSTER_W, POSTER_H);
            poster.setAlignmentX(Component.CENTER_ALIGNMENT);
            Icon image = Posters.load(m.getPosterFileName(), POSTER_W, POSTER_H);
            if (image != null) {
                poster.setText("");
                poster.setIcon(image);
            }
            add(poster);
            add(Box.createVerticalStrut(12));

            CenteredText title = new CenteredText(m.getTitle(), CONTENT_W, 48, 2, Theme.font(Font.BOLD, 17), TEXT);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(title);
            add(Box.createVerticalStrut(2));

            JLabel meta = muted(m.getGenre() + "  \u00b7  " + m.getDurationMinutes() + " min");
            meta.setHorizontalAlignment(SwingConstants.CENTER);
            meta.setAlignmentX(Component.CENTER_ALIGNMENT);
            meta.setMaximumSize(new Dimension(CONTENT_W, 20));
            add(meta);
            add(Box.createVerticalGlue());
            add(Box.createVerticalStrut(10));

            if (ctx.isAdmin()) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
                row.setOpaque(false);
                fixSize(row, CONTENT_W, 42);
                row.setAlignmentX(Component.CENTER_ALIGNMENT);
                JButton edit = button("Edit", PANEL2), del = button("Delete", RED);
                edit.addActionListener(e -> { if (movieForm(this, ctx, m)) nav.navigate("Movies"); });
                del.addActionListener(e -> {
                    if (Ui.confirm(this, "Delete " + m.getTitle() + "?")) {
                        ctx.movies.deleteMovie(m.getMovieId());
                        nav.navigate("Movies");
                    }
                });
                row.add(edit);
                row.add(del);
                add(row);
            } else {
                JButton book = button("View showtimes", PURPLE);
                fixSize(book, CONTENT_W - 8, 42);   // wide enough for the full label
                book.setAlignmentX(Component.CENTER_ALIGNMENT);
                book.addActionListener(e -> BookingFlow.start(this, ctx, m, nav));
                add(book);
            }
        }

        private static void fixSize(JComponent c, int w, int h) {
            Dimension d = new Dimension(w, h);
            c.setPreferredSize(d);
            c.setMinimumSize(d);
            c.setMaximumSize(d);
        }
    }
}
