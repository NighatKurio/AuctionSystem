package gui;

import app.AuctionManager;

import models.Auction;
import wallet.Wallet;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Seller screen: create auctions, see own listings, close auctions, wallet. */
@SuppressWarnings({"serial", "this-escape"})
public class SellerDashboard extends JPanel {

    private AuctionManager manager;
    private JTabbedPane tabs = new JTabbedPane();

    private DefaultTableModel listingsModel = AuctionGUI.newModel(
            "Item ID", "Title", "Status", "Start price", "Current bid", "Highest bidder", "Bids");
    private JTable listingsTable = AuctionGUI.newTable(listingsModel);

    private JTextField titleField = new JTextField(30);
    private JTextField priceField = new JTextField(12);
    private JTextArea descriptionArea = new JTextArea(6, 30);

    private AuctionGUI.WalletPanel walletPanel;

    public SellerDashboard(AuctionGUI gui, AuctionManager manager) {
        super(new BorderLayout());
        this.manager = manager;
        this.walletPanel = new AuctionGUI.WalletPanel(manager, this::refreshAll);

        add(gui.createHeader("Seller dashboard"), BorderLayout.NORTH);
        tabs.addTab("My auctions", buildListingsTab());
        tabs.addTab("Create auction", buildCreateTab());
        tabs.addTab("Wallet", walletPanel);
        tabs.addChangeListener(e -> refreshAll());      // tables are updated whenever a tab is opened
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildListingsTab() {
        JButton bids = new JButton("View bid history");
        JButton close = new JButton("Close selected auction");
        bids.addActionListener(e -> viewBids());
        close.addActionListener(e -> closeAuction());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(bids);
        bar.add(close);
        bar.add(new JLabel("A new auction goes live after the admin approves it."));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(bar, BorderLayout.NORTH);
        panel.add(AuctionGUI.scroll(listingsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCreateTab() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Title"));
        form.add(titleField);
        form.add(new JLabel("Starting price (Rs)"));
        form.add(priceField);
        form.add(new JLabel("Description"));
        descriptionArea.setLineWrap(true);
        form.add(new JScrollPane(descriptionArea));

        JButton submit = new JButton("Submit for approval");
        submit.addActionListener(e -> createListing());
        form.add(new JLabel());
        form.add(submit);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.add(form, BorderLayout.NORTH);
        return panel;
    }

    // =============================================================== actions

    private void createListing() {
        try {
            double price = AuctionManager.parseAmount(priceField.getText());
            Auction auction = manager.createListing(titleField.getText(), descriptionArea.getText(), price);
            titleField.setText("");
            priceField.setText("");
            descriptionArea.setText("");
            tabs.setSelectedIndex(0);
            AuctionGUI.showInfo(this, "Auction #" + auction.getItemId() + " was submitted. "
                    + "Bidders can see it after the admin approves it.");
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
        }
    }

    private void viewBids() {
        int id = AuctionGUI.selectedId(this, listingsTable);
        if (id < 0) return;
        AuctionGUI.showBidHistory(this, manager.getAuction(id), manager.getBidHistory(id));
    }

    private void closeAuction() {
        int id = AuctionGUI.selectedId(this, listingsTable);
        if (id < 0) return;
        Auction auction = manager.getAuction(id);
        String question = auction.hasBids()
                ? "Sell auction #" + id + " to " + auction.getHighestBidder() + " for "
                  + Wallet.format(auction.getCurrentHighestBid()) + "?"
                : "Auction #" + id + " has no bids. Close it anyway?";
        if (!AuctionGUI.confirm(this, question)) return;
        try {
            Auction closed = manager.closeAuction(id);
            refreshAll();
            AuctionGUI.showInfo(this, closed.getStatus() == Auction.Status.SOLD
                    ? "Sold! " + Wallet.format(closed.getCurrentHighestBid()) + " was added to your wallet."
                    : "The auction was closed without a sale.");
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
        }
    }

    private void refreshAll() {
        listingsModel.setRowCount(0);
        for (Auction a : manager.getMyListings()) {
            listingsModel.addRow(new Object[] { a.getItemId(), a.getItem().getTitle(), a.getStatus().name(),
                    a.getItem().getStartingPrice(), a.getCurrentHighestBid(),
                    a.getHighestBidder() == null ? "-" : a.getHighestBidder(), a.getBidHistory().size() });
        }
        walletPanel.refresh();
    }
}
