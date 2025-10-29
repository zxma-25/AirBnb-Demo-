package com.airlite.ui;

import com.airlite.model.*;
import com.airlite.persistence.DataStore;
import com.airlite.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    private final AuthService authService;
    private final DataStore dataStore;
    private final ListingService listingService;
    private final BookingService bookingService;
    private final ReviewService reviewService;
    private final MessagingService messagingService;

    public MainFrame(AuthService authService, DataStore dataStore) {
        super("Airlite - Main");
        this.authService = authService;
        this.dataStore = dataStore;
        this.listingService = new ListingService(dataStore);
        this.bookingService = new BookingService(dataStore);
        this.reviewService = new ReviewService(dataStore);
        this.messagingService = new MessagingService(dataStore);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        var tabs = new JTabbedPane();
        tabs.addTab("Browse", buildBrowseTab());
        tabs.addTab("My Listings", buildMyListingsTab());
        tabs.addTab("Bookings", buildBookingsTab());
        tabs.addTab("Reviews", buildReviewsTab());
        tabs.addTab("Messages", buildMessagesTab());
        if (authService.isAdmin()) {
            tabs.addTab("Admin", new AdminPanel(dataStore));
        }

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);

        var logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            authService.logout();
            dispose();
            new LoginFrame(authService, dataStore).setVisible(true);
        });
        add(logoutBtn, BorderLayout.SOUTH);
    }

    private JPanel buildBrowseTab() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextField search = new JTextField();
        JButton go = new JButton("Search");
        JPanel top = new JPanel(new BorderLayout());
        top.add(search, BorderLayout.CENTER);
        top.add(go, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] columns = {"Title","Location","Price","Rating"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        Runnable refresh = () -> {
            model.setRowCount(0);
            List<Property> list = listingService.search(search.getText());
            list.forEach(p -> {
                double avg = reviewService.averageRating(p.getId());
                model.addRow(new Object[]{p.getTitle(), p.getLocation(), p.getPricePerNight(), String.format("%.1f", avg)});
            });
        };
        refresh.run();
        go.addActionListener(e -> refresh.run());

        JButton details = new JButton("Book Selected");
        details.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Property selected = listingService.search(search.getText()).get(row);
                showBookingDialog(selected);
            }
        });
        panel.add(details, BorderLayout.SOUTH);
        return panel;
    }

    private void showBookingDialog(Property property) {
        JTextField in = new JTextField("2025-11-01");
        JTextField out = new JTextField("2025-11-05");
        int res = JOptionPane.showConfirmDialog(this, new Object[]{"Check-in (YYYY-MM-DD)", in, "Check-out", out},
                "Request Booking for "+property.getTitle(), JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Booking b = bookingService.requestBooking(property.getId(), authService.getCurrentUser().getId(), LocalDate.parse(in.getText()), LocalDate.parse(out.getText()));
                JOptionPane.showMessageDialog(this, "Requested: "+b.getId());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel buildMyListingsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Title","Location","Price"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        Runnable refresh = () -> {
            model.setRowCount(0);
            List<Property> mine = listingService.listByOwner(authService.getCurrentUser().getId());
            mine.forEach(p -> model.addRow(new Object[]{p.getTitle(), p.getLocation(), p.getPricePerNight()}));
        };
        refresh.run();

        JPanel bottom = new JPanel();
        JButton add = new JButton("Add Listing");
        add.addActionListener(e -> {
            JTextField title = new JTextField();
            JTextField desc = new JTextField();
            JTextField loc = new JTextField();
            JTextField price = new JTextField();
            JTextField amenities = new JTextField("wifi, kitchen");
            int res = JOptionPane.showConfirmDialog(this, new Object[]{"Title", title, "Description", desc, "Location", loc, "Price", price, "Amenities (comma)", amenities},
                    "New Listing", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                try {
                    List<String> am = Arrays.stream(amenities.getText().split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
                    listingService.createProperty(authService.getCurrentUser().getId(), title.getText(), desc.getText(), loc.getText(), Double.parseDouble(price.getText()), am);
                    refresh.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        bottom.add(add);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBookingsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Property","Check-in","Check-out","Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        Runnable refresh = () -> {
            model.setRowCount(0);
            var list = bookingService.myBookings(authService.getCurrentUser().getId());
            list.forEach(b -> {
                Property p = dataStore.getPropertyById(b.getPropertyId());
                model.addRow(new Object[]{p == null ? "?" : p.getTitle(), b.getCheckIn(), b.getCheckOut(), b.getStatus()});
            });
        };
        refresh.run();

        JButton reviewBtn = new JButton("Add Review for Selected");
        reviewBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                var b = bookingService.myBookings(authService.getCurrentUser().getId()).get(row);
                String rating = JOptionPane.showInputDialog(this, "Rating 1-5:");
                String comment = JOptionPane.showInputDialog(this, "Comment:");
                try {
                    reviewService.addReview(b.getPropertyId(), authService.getCurrentUser().getId(), Integer.parseInt(rating), comment);
                    JOptionPane.showMessageDialog(this, "Review added");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        panel.add(reviewBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReviewsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Property","Rating","Comment","At"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        Runnable refresh = () -> {
            model.setRowCount(0);
            var myBookings = bookingService.myBookings(authService.getCurrentUser().getId());
            var propertyIds = myBookings.stream().map(Booking::getPropertyId).collect(Collectors.toSet());
            propertyIds.forEach(pid -> {
                var reviews = reviewService.listForProperty(pid);
                reviews.forEach(r -> {
                    Property p = dataStore.getPropertyById(r.getPropertyId());
                    model.addRow(new Object[]{p == null ? "?" : p.getTitle(), r.getRating(), r.getComment(), r.getCreatedAt()});
                });
            });
        };
        refresh.run();
        return panel;
    }

    private JPanel buildMessagesTab() {
        JPanel panel = new JPanel(new BorderLayout());

        JComboBox<User> userSelect = new JComboBox<>(dataStore.listUsers().stream()
                .filter(u -> !u.getId().equals(authService.getCurrentUser().getId()))
                .sorted(Comparator.comparing(User::getUsername))
                .toArray(User[]::new));
        userSelect.setRenderer(new DefaultListCellRenderer(){
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User u) setText(u.getUsername()+" ("+u.getEmail()+")");
                return this;
            }
        });
        panel.add(userSelect, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> convo = new JList<>(model);
        panel.add(new JScrollPane(convo), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JTextField message = new JTextField();
        JButton send = new JButton("Send");
        bottom.add(message, BorderLayout.CENTER);
        bottom.add(send, BorderLayout.EAST);
        panel.add(bottom, BorderLayout.SOUTH);

        Runnable refresh = () -> {
            model.clear();
            User other = (User) userSelect.getSelectedItem();
            if (other == null) return;
            messagingService.conversation(authService.getCurrentUser().getId(), other.getId()).forEach(m -> {
                String prefix = m.getFromUserId().equals(authService.getCurrentUser().getId()) ? "Me:" : "Them:";
                model.addElement(prefix+" "+m.getContent());
            });
        };
        userSelect.addActionListener(e -> refresh.run());
        refresh.run();

        send.addActionListener(e -> {
            User other = (User) userSelect.getSelectedItem();
            if (other == null) return;
            try {
                messagingService.send(authService.getCurrentUser().getId(), other.getId(), message.getText());
                message.setText("");
                refresh.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    static class AdminPanel extends JPanel {
        public AdminPanel(DataStore dataStore) {
            super(new GridLayout(1,2));
            // Users table
            String[] uc = {"Username","Email","Role"};
            DefaultTableModel um = new DefaultTableModel(uc, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable ut = new JTable(um);
            dataStore.listUsers().stream()
                    .sorted(Comparator.comparing(User::getUsername))
                    .forEach(u -> um.addRow(new Object[]{u.getUsername(), u.getEmail(), u.getRole()}));
            add(new JScrollPane(ut));

            // Listings table
            String[] pc = {"Title","Owner","Location","Price"};
            DefaultTableModel pm = new DefaultTableModel(pc, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable pt = new JTable(pm);
            dataStore.listProperties().stream()
                    .sorted(Comparator.comparing(Property::getTitle))
                    .forEach(p -> pm.addRow(new Object[]{p.getTitle(), p.getOwnerId(), p.getLocation(), p.getPricePerNight()}));
            add(new JScrollPane(pt));
        }
    }
}
