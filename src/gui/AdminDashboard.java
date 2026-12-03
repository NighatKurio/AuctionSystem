package gui;

import app.AuctionManager;
import app.AuctionSystem;

import dsa.DailyBidStatsBST.DailyBidNode;

import models.Auction;
import models.Bid;
import dsa.ActionStack.Action;
import models.User;
import wallet.Wallet;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Admin screen: approve auctions, all listings, users and statistics. */
@SuppressWarnings({"serial", "this-escape"})
public class AdminDashboard extends JPanel {

    private AuctionManager manager;

    private DefaultTableModel pendingModel = AuctionGUI.newModel(
            "Item ID", "Title", "Seller", "Start price", "Submitted");
    private JTable pendingTable = AuctionGUI.newTable(pendingModel);
    private JButton undoButton = new JButton("Undo last decision");

    private DefaultTableModel listingsModel = AuctionGUI.newModel(
            "Item ID", "Title", "Seller", "Status", "Start price", "Current bid", "Leader", "Bids");
    private JTable listingsTable = AuctionGUI.newTable(listingsModel);

    private DefaultTableModel usersModel = AuctionGUI.newModel("ID", "Username", "Email", "Role");
    private JTable usersTable = AuctionGUI.newTable(usersModel);

    private JTextArea summary = new JTextArea(6, 40);
    private DefaultTableModel dailyModel = AuctionGUI.newModel("Date", "Bids", "Total", "Highest bid", "Average bid");
    private DefaultTableModel topModel = AuctionGUI.newModel("Rank", "Item ID", "Title", "Current bid", "Leader");
    private DefaultTableModel activityModel = AuctionGUI.newModel("Time", "User", "Action", "Item", "Details");

    public AdminDashboard(AuctionGUI gui, AuctionManager manager) {
        super(new BorderLayout());
        this.manager = manager;

        add(gui.createHeader("Admin dashboard"), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pending approvals", buildPendingTab());
        tabs.addTab("All listings", buildListingsTab());
        tabs.addTab("Users", buildUsersTab());
        tabs.addTab("Statistics", buildStatsTab());
        tabs.addChangeListener(e -> refreshAll());      // tables are updated whenever a tab is opened
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    // =============================================================== tabs

    private JPanel buildPendingTab() {
        JButton approve = new JButton("Approve selected");
        JButton reject = new JButton("Reject selected");
        approve.addActionListener(e -> decide(true));
        reject.addActionListener(e -> decide(false));
        undoButton.addActionListener(e -> undo());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(approve);
        bar.add(reject);
        bar.add(undoButton);
        return tab(bar, pendingTable);
    }

    private JPanel buildListingsTab() {
        JButton delete = new JButton("Delete selected listing");
        delete.addActionListener(e -> deleteListing());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(delete);
        bar.add(new JLabel("Deleting an active auction returns the money to the leading bidder."));
        return tab(bar, listingsTable);
    }

    private JPanel buildUsersTab() {
        JButton delete = new JButton("Delete selected user");
        delete.addActionListener(e -> deleteUser());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(delete);
        bar.add(new JLabel("Users with money in the wallet or open listings cannot be deleted."));
        return tab(bar, usersTable);
    }

    private JPanel buildStatsTab() {
        summary.setEditable(false);
        JTabbedPane inner = new JTabbedPane();
        inner.addTab("Daily bids (BST)", AuctionGUI.scroll(AuctionGUI.newTable(dailyModel)));
        inner.addTab("Top bids (max-heap)", AuctionGUI.scroll(AuctionGUI.newTable(topModel)));
        inner.addTab("Recent activity (stack)", AuctionGUI.scroll(AuctionGUI.newTable(activityModel)));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(summary, BorderLayout.NORTH);
        panel.add(inner, BorderLayout.CENTER);
        return panel;
    }

    /** A tab with a button bar on top and a table below. */
    private JPanel tab(JPanel bar, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(bar, BorderLayout.NORTH);
        panel.add(AuctionGUI.scroll(table), BorderLayout.CENTER);
        return panel;
    }

    // =============================================================== actions

    private void decide(boolean approve) {
        int id = AuctionGUI.selectedId(this, pendingTable);
        if (id < 0) return;
        try {
            if (approve) manager.approveListing(id); else manager.rejectListing(id);
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
        }
        refreshAll();
    }

    private void undo() {
        try {
            AuctionGUI.showInfo(this, manager.undoLastDecision() + ". The auction is back at the front of the queue.");
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
        }
        refreshAll();
    }

    private void deleteListing() {
        int id = AuctionGUI.selectedId(this, listingsTable);
        if (id < 0) return;
        if (!AuctionGUI.confirm(this, "Delete auction #" + id + " for good?")) return;
        try {
            manager.deleteListing(id);
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
        }
        refreshAll();
    }

    private void deleteUser() {
        int row = usersTable.getSelectedRow();
        if (row < 0) {
            AuctionGUI.showInfo(this, "Please select a user in the table first.");
            return;
        }
        String username = (String) usersTable.getValueAt(row, 1);
        if (!AuctionGUI.confirm(this, "Delete the account \"" + username + "\"?")) return;
        try {
            manager.deleteUser(username);
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
        }
        refreshAll();
    }

    // =============================================================== updating the tables

    private void refreshAll() {
        pendingModel.setRowCount(0);
        for (Auction a : manager.getPendingListings()) {
            pendingModel.addRow(new Object[] { a.getItemId(), a.getItem().getTitle(), a.getSellerUsername(),
                    a.getItem().getStartingPrice(), Bid.formatTime(a.getCreatedAt()) });
        }
        undoButton.setEnabled(manager.canUndo());

        listingsModel.setRowCount(0);
        for (Auction a : manager.getAllListings()) {
            listingsModel.addRow(new Object[] { a.getItemId(), a.getItem().getTitle(), a.getSellerUsername(),
                    a.getStatus().name(), a.getItem().getStartingPrice(), a.getCurrentHighestBid(),
                    a.getHighestBidder() == null ? "-" : a.getHighestBidder(), a.getBidHistory().size() });
        }

        usersModel.setRowCount(0);
        for (User u : manager.getAllUsers()) {
            usersModel.addRow(new Object[] { u.getUserId(), u.getUsername(), u.getEmail(), u.getRole().name() });
        }

        AuctionManager.Statistics s = manager.getStatistics();
        summary.setText("Users: " + s.totalUsers + " (" + s.admins + " admin, " + s.sellers + " sellers, "
                + s.bidders + " bidders)\n"
                + "Auctions: " + s.pendingListings + " pending, " + s.activeAuctions + " active, "
                + s.soldAuctions + " sold, " + s.cancelledAuctions + " cancelled\n"
                + "Bids placed: " + s.totalBids + "\n"
                + "Total sales: " + Wallet.format(s.salesVolume) + "\n"
                + "Money in escrow: " + Wallet.format(s.escrowHeld));

        dailyModel.setRowCount(0);
        for (DailyBidNode d : manager.getDailyStats()) {
            dailyModel.addRow(new Object[] { d.getDate(), d.getBidCount(), d.getTotalAmount(),
                    d.getHighestBid(), d.getAverageBid() });
        }

        topModel.setRowCount(0);
        Auction[] top = manager.getTopAuctions(10);
        for (int i = 0; i < top.length; i++) {
            topModel.addRow(new Object[] { i + 1, top[i].getItemId(), top[i].getItem().getTitle(),
                    top[i].getCurrentHighestBid(), top[i].getHighestBidder() == null ? "-" : top[i].getHighestBidder() });
        }

        activityModel.setRowCount(0);
        for (Action a : manager.getRecentActivity(100)) {
            activityModel.addRow(new Object[] { a.getFormattedTime(), a.getActor(), a.getType().name(),
                    a.getItemId() > 0 ? "#" + a.getItemId() : "", a.getDetails() });
        }
    }
}
