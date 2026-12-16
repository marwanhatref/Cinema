package com.cinema.gui;

import com.cinema.model.Booking;
import com.cinema.model.Hall;
import com.cinema.model.Movie;
import com.cinema.model.Seat;
import com.cinema.model.Show;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;
import static com.cinema.gui.Ui.msg;

/** The customer journey: choose a showtime, pick seats, create the booking and pay with the demo OTP. */
final class BookingFlow {
    private BookingFlow() { }

    static void start(Component parent, AppContext ctx, Movie movie, Page.Navigator nav) {
        Show show = ShowtimeDialog.choose(parent, ctx, movie);
        if (show == null) return;
        ArrayList<String> seatIds = SeatSelectionDialog.choose(parent, ctx, show, ctx.movieTitleOf(show));
        if (seatIds == null) return;
        if (createAndPay(parent, ctx, show, seatIds)) nav.navigate("My Bookings");
    }

    /** Returns false only when the booking itself could not be created. */
    private static boolean createAndPay(Component parent, AppContext ctx, Show show, ArrayList<String> seatIds) {
        if (!ctx.bookings.createBooking(ctx.getCurrentUser().getUserId(), show.getShowId(), seatIds)) {
            msg(parent, "Could not create booking.", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        Booking booking = ctx.bookings.getAllBookings().get(ctx.bookings.getAllBookings().size() - 1);
        double amount = show.getTicketPrice() * seatIds.size();
        int otp = ctx.payments.generateOtp(booking.getBookingId());
        String entered = JOptionPane.showInputDialog(parent,
                "Demo payment verification code: " + otp + "\nAmount: " + String.format("%.2f", amount)
                        + "\nEnter the code to complete payment:", "Payment", JOptionPane.PLAIN_MESSAGE);
        if (entered != null) {
            try {
                if (ctx.payments.verifyOtp(booking.getBookingId(), amount, Integer.parseInt(entered.trim()))) {
                    ctx.tickets.createTickets(booking);
                    msg(parent, "Payment successful! Booking: " + booking.getBookingId() + "\nSeats: " + seatIds
                            + "\nYour tickets have been generated.", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    msg(parent, "Payment verification failed. The booking remains reserved.", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                msg(parent, "Invalid verification code. The booking remains reserved.", JOptionPane.ERROR_MESSAGE);
            }
        }
        return true;
    }

    /** Lets a customer choose one of the scheduled showtimes of a movie. */
    static final class ShowtimeDialog {
        private ShowtimeDialog() { }

        /** Returns the chosen show, or null if the customer cancelled or there is nothing to choose. */
        static Show choose(Component parent, AppContext ctx, Movie m) {
            ArrayList<Show> opts = ctx.shows.getShowsByMovieId(m.getMovieId());
            if (opts.isEmpty()) {
                msg(parent, "There are no scheduled shows for this movie yet.", JOptionPane.INFORMATION_MESSAGE);
                return null;
            }
            DefaultListModel<Show> model = new DefaultListModel<>();
            for (Show show : opts) model.addElement(show);
            JList<Show> showList = new JList<>(model);
            showList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            showList.setBackground(PANEL);
            showList.setForeground(TEXT);
            showList.setSelectionBackground(SELECTION);
            showList.setSelectionForeground(Color.WHITE);
            showList.setFixedCellHeight(88);
            showList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
                Hall hall = ctx.halls.getHallById(value.getHallId());
                int capacity = hall == null ? 0 : hall.getCapacity();
                int reserved = ctx.bookings.getUnavailableSeatIds(value.getShowId()).size();
                int available = Math.max(0, capacity - reserved);
                JPanel row = new JPanel(new BorderLayout(12, 4));
                row.setBorder(new CompoundBorder(new LineBorder(isSelected ? PURPLE : LINE, 1, true), new EmptyBorder(10, 14, 10, 14)));
                row.setBackground(isSelected ? new Color(48, 38, 91) : PANEL2);
                JPanel left = new JPanel();
                left.setOpaque(false);
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                JLabel date = label(value.getStartDateTime().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")), 14, true);
                date.setForeground(TEXT);
                JLabel time = muted("Start time: " + value.getStartDateTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
                        + "    \u00b7    " + (hall == null ? "Hall unavailable" : hall.getName()));
                left.add(date);
                left.add(Box.createVerticalStrut(5));
                left.add(time);
                JLabel right = label(String.format("%.2f", value.getTicketPrice()), 16, true);
                right.setForeground(new Color(190, 157, 255));
                JLabel seats = muted(available + " seats available");
                JPanel price = new JPanel();
                price.setOpaque(false);
                price.setLayout(new BoxLayout(price, BoxLayout.Y_AXIS));
                price.add(right);
                price.add(Box.createVerticalStrut(5));
                price.add(seats);
                row.add(left, BorderLayout.CENTER);
                row.add(price, BorderLayout.EAST);
                return row;
            });
            showList.setSelectedIndex(0);

            JPanel body = new JPanel(new BorderLayout(0, 12));
            body.setBackground(PANEL);
            body.setBorder(new EmptyBorder(12, 12, 12, 12));
            body.add(label("Select a showtime", 19, true), BorderLayout.NORTH);
            JScrollPane scroll = new JScrollPane(showList);
            scroll.setPreferredSize(new Dimension(590, 330));
            scroll.setBorder(new LineBorder(LINE));
            scroll.getViewport().setBackground(PANEL);
            body.add(scroll, BorderLayout.CENTER);

            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Showtimes \u00b7 " + m.getTitle(),
                    Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setContentPane(body);
            JButton cancel = button("Cancel", PANEL2), continueButton = button("Choose seats", PURPLE);
            JPanel footer = new JPanel(new BorderLayout());
            footer.setBackground(PANEL);
            footer.setBorder(new EmptyBorder(10, 0, 0, 0));
            footer.add(muted("Choose a session to continue to seat selection."), BorderLayout.WEST);
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setBackground(PANEL);
            actions.add(cancel);
            actions.add(continueButton);
            footer.add(actions, BorderLayout.EAST);
            body.add(footer, BorderLayout.SOUTH);

            final Show[] selected = {null};
            cancel.addActionListener(e -> dialog.dispose());
            continueButton.addActionListener(e -> {
                selected[0] = showList.getSelectedValue();
                if (selected[0] == null) {
                    msg(dialog, "Please select a showtime.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                dialog.dispose();
            });
            dialog.pack();
            dialog.setMinimumSize(new Dimension(650, 450));
            dialog.setLocationRelativeTo(parent);
            dialog.setVisible(true);
            return selected[0];
        }
    }

    /** Large seat map where a customer picks the seats for a show. */
    static final class SeatSelectionDialog extends JDialog {
        private static final int SEAT_W = 80, SEAT_H = 60, GAP = 12;

        private final List<SeatButton> seatButtons = new ArrayList<>();
        private final JLabel summary = label("No seats selected", 15, true);
        private final double ticketPrice;
        private ArrayList<String> result = null;

        /** Returns the IDs of the chosen seats, or null if the customer cancelled. */
        static ArrayList<String> choose(Component parent, AppContext ctx, Show show, String movieTitle) {
            Hall hall = ctx.halls.getHallById(show.getHallId());
            if (hall == null) return null;
            SeatSelectionDialog dialog = new SeatSelectionDialog(SwingUtilities.getWindowAncestor(parent), parent, hall,
                    ctx.bookings.getUnavailableSeatIds(show.getShowId()), show, movieTitle);
            dialog.setVisible(true);
            return dialog.result;
        }

        private SeatSelectionDialog(Window owner, Component parent, Hall hall, ArrayList<String> unavailable, Show show, String movieTitle) {
            super(owner, "Select seats \u00b7 " + movieTitle, ModalityType.APPLICATION_MODAL);
            this.ticketPrice = show.getTicketPrice();

            JPanel body = new JPanel(new BorderLayout(0, 16));
            body.setBackground(PANEL);
            body.setBorder(new EmptyBorder(20, 26, 18, 26));
            setContentPane(body);
            body.add(new ScreenBar(), BorderLayout.NORTH);

            // The grid has as many columns as the hall has seats per row.
            Map<String, Integer> perRow = new LinkedHashMap<>();
            for (Seat s : hall.getSeats()) perRow.merge(s.getRow(), 1, Integer::sum);
            int columns = Math.max(1, perRow.values().stream().mapToInt(Integer::intValue).max().orElse(1));
            JPanel grid = new JPanel(new GridLayout(0, columns, GAP, GAP));
            grid.setOpaque(false);
            for (Seat seat : hall.getSeats()) {
                SeatButton b = new SeatButton(seat, unavailable.contains(seat.getSeatId()));
                b.addItemListener(e -> updateSummary());
                seatButtons.add(b);
                grid.add(b);
            }
            JPanel holder = new JPanel(new GridBagLayout());   // keeps the grid centred when the window is wider
            holder.setBackground(PANEL);
            holder.setBorder(new EmptyBorder(16, 16, 16, 16));
            holder.add(grid);
            JScrollPane scroll = new JScrollPane(holder);
            scroll.setBorder(new LineBorder(LINE));
            scroll.getViewport().setBackground(PANEL);
            scroll.getVerticalScrollBar().setUnitIncrement(24);
            Dimension g = holder.getPreferredSize();
            scroll.setPreferredSize(new Dimension(Math.min(g.width + 20, 1000), Math.min(g.height + 4, 470)));
            body.add(scroll, BorderLayout.CENTER);

            JPanel south = new JPanel(new BorderLayout(0, 14));
            south.setOpaque(false);
            south.add(legend(), BorderLayout.NORTH);
            JPanel footer = new JPanel(new BorderLayout(12, 0));
            footer.setOpaque(false);
            summary.setForeground(ACCENT);
            footer.add(summary, BorderLayout.CENTER);
            JButton cancel = button("Cancel", PANEL2), proceed = button("Continue to payment", PURPLE);
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttons.setOpaque(false);
            buttons.add(cancel);
            buttons.add(proceed);
            footer.add(buttons, BorderLayout.EAST);
            south.add(footer, BorderLayout.SOUTH);
            body.add(south, BorderLayout.SOUTH);

            cancel.addActionListener(e -> dispose());
            proceed.addActionListener(e -> {
                ArrayList<String> ids = new ArrayList<>();
                for (SeatButton b : seatButtons) if (b.isSelected()) ids.add(b.seat.getSeatId());
                if (ids.isEmpty()) {
                    msg(this, "Select at least one seat.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                result = ids;
                dispose();
            });

            pack();
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            Dimension packed = getSize();
            setSize(Math.min(Math.max(packed.width, 900), (int) (screen.width * 0.95)),
                    Math.min(Math.max(packed.height, 720), (int) (screen.height * 0.92)));
            setMinimumSize(new Dimension(Math.min(760, getWidth()), Math.min(600, getHeight())));
            setLocationRelativeTo(parent);
        }

        private void updateSummary() {
            List<String> names = new ArrayList<>();
            for (SeatButton b : seatButtons) if (b.isSelected()) names.add(b.getText());
            if (names.isEmpty()) {
                summary.setText("No seats selected");
            } else {
                summary.setText(String.join(", ", names) + "    \u00b7    " + names.size() + (names.size() == 1 ? " seat" : " seats")
                        + "    \u00b7    Total " + String.format("%.2f", names.size() * ticketPrice));
            }
        }

        private JPanel legend() {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
            p.setOpaque(false);
            p.add(legendItem("Available", SeatState.FREE));
            p.add(legendItem("Selected", SeatState.SELECTED));
            p.add(legendItem("Reserved", SeatState.TAKEN));
            return p;
        }

        private JPanel legendItem(String text, SeatState state) {
            JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            item.setOpaque(false);
            JComponent swatch = new JComponent() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    paintSeat(g2, 0, 0, getWidth(), getHeight(), state, "", false);
                    g2.dispose();
                }
            };
            swatch.setPreferredSize(new Dimension(26, 20));
            item.add(swatch);
            JLabel l = muted(text);
            l.setForeground(TEXT);
            item.add(l);
            return item;
        }

        // ------------------------------------------------------------------ seat painting

        private enum SeatState { FREE, SELECTED, TAKEN }

        /** Paints one seat. Colours come from Theme, so the whole map can be restyled in one place. */
        private static void paintSeat(Graphics2D g, int x, int y, int w, int h, SeatState state, String text, boolean hover) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color fill, border, fg;
            float stroke;
            switch (state) {
                case SELECTED: fill = SEAT_SELECTED; border = Color.WHITE; fg = SEAT_SELECTED_TEXT; stroke = 3f; break;
                case TAKEN:    fill = SEAT_TAKEN; border = RED; fg = SEAT_TAKEN_TEXT; stroke = 1.5f; break;
                default:       fill = hover ? SEAT_FREE_HOVER : SEAT_FREE; border = SEAT_FREE_BORDER; fg = TEXT; stroke = 1.5f; break;
            }
            double arc = Math.min(w, h) * 0.32;
            RoundRectangle2D shape = new RoundRectangle2D.Double(x + 2, y + 2, w - 4, h - 4, arc, arc);
            g.setColor(fill);
            g.fill(shape);
            g.setColor(border);
            g.setStroke(new BasicStroke(stroke));
            g.draw(shape);
            if (!text.isEmpty()) {
                g.setFont(Theme.font(Font.BOLD, 17));
                g.setColor(fg);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            }
        }

        /** A toggle button that paints itself, so the system Look &amp; Feel cannot wash out its colours. */
        private static final class SeatButton extends JToggleButton {
            final Seat seat;

            SeatButton(Seat seat, boolean taken) {
                super(seat.getRow() + seat.getNumber());
                this.seat = seat;
                setEnabled(!taken);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setBorder(null);
                setFocusPainted(false);
                setOpaque(false);
                setRolloverEnabled(true);
                setPreferredSize(new Dimension(SEAT_W, SEAT_H));
                if (taken) setToolTipText("Already booked");
                else setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                SeatState state = !isEnabled() ? SeatState.TAKEN : isSelected() ? SeatState.SELECTED : SeatState.FREE;
                paintSeat(g2, 0, 0, getWidth(), getHeight(), state, getText(), getModel().isRollover());
                g2.dispose();
            }
        }

        /** The glowing curved screen drawn above the seats. */
        private static final class ScreenBar extends JComponent {
            ScreenBar() { setPreferredSize(new Dimension(100, 62)); }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                double left = w * 0.12, right = w * 0.88;
                Path2D glow = new Path2D.Double();
                glow.moveTo(left, 24);
                glow.quadTo(w / 2.0, 2, right, 24);
                glow.lineTo(right - 30, 54);
                glow.quadTo(w / 2.0, 34, left + 30, 54);
                glow.closePath();
                g2.setPaint(new GradientPaint(0, 12, new Color(145, 91, 255, 120), 0, 54, new Color(145, 91, 255, 0)));
                g2.fill(glow);
                g2.setColor(PURPLE2);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(left, 24, w / 2.0, 2, right, 24));
                g2.setFont(Theme.font(Font.BOLD, 12));
                g2.setColor(MUTED);
                String text = "S C R E E N";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (w - fm.stringWidth(text)) / 2, 48);
                g2.dispose();
            }
        }
    }
}
