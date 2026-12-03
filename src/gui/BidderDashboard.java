package gui;

import app.AuctionManager;

import models.Auction;
import models.Bid;
import wallet.Wallet;

import javax.swing.JButton;
import javax.swing.JComboBox;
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

/** Bidder screen: search auctions, place bids, top auctions, own bids, wallet. */
@SuppressWarnings({"serial", "this-escape"})
public class BidderDashboard extends JPanel {

    private AuctionManager manager;

    private JComboBox<AuctionManager.SearchMode> searchMode = new JComboBox<>(AuctionManager.SearchMode.values());
    private JTextField searchField = new JTextField(20);
    private DefaultTableModel auctionModel = AuctionGUI.newModel(
            "Item ID", "Title", "Seller", "Start price", "Current bid", "Leader", "Min. next bid", "Bids");
    private JTable auctionTable = AuctionGUI.newTable(auctionModel);
    private JTextArea details = new JTextArea(3, 40);
    private JTextField bidField = new JTextField(10);

    private DefaultTableModel topModel = AuctionGUI.newModel("Rank", "Item ID", "Title", "Current bid", "Leader");
    private DefaultTableModel myBidsModel = AuctionGUI.newModel("Bid #", "Item ID", "Title", "My bid", "Time", "Status");
    private AuctionGUI.WalletPanel walletPanel;

    public BidderDashboard(AuctionGUI gui, AuctionManager manager) {
        super(new BorderLayout());
        this.manager = manager;
        this.walletPanel = new AuctionGUI.WalletPanel(manager, this::refreshAll);

        add(gui.createHeader("Bidder dashboard"), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Browse & bid", buildBrowseTab());
        tabs.addTab("Top auctions", tablePanel("The 10 active auctions with the highest bids (max-heap).", topModel));
        tabs.addTab("My bids", tablePanel("All the bids you have placed, newest first.", myBidsModel));
        tabs.addTab("Wallet", walletPanel);
        tabs.addChangeListener(e -> refreshAll());      // tables are updated whenever a tab is opened
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildBrowseTab() {
        JButton search = new JButton("Search");
        JButton showAll = new JButton("Show all");
        search.addActionListener(e -> refreshAuctions());
        searchField.addActionListener(e -> refreshAuctions());
        showAll.addActionListener(e -> {
            searchField.setText("");
            refreshAuctions();
        });
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.add(new JLabel("Search by"));
        searchBar.add(searchMode);
        searchBar.add(searchField);
        searchBar.add(search);
        searchBar.add(showAll);

        auctionTable.getSelectionModel().addListSelectionListener(e -> showDetails());
        details.setEditable(false);
        details.setLineWrap(true);

        JButton place = new JButton("Place bid");
        JButton history = new JButton("View bid history");
        place.addActionListener(e -> placeBid());
        history.addActionListener(e -> viewHistory());
        JPanel bidBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bidBar.add(new JLabel("Your bid (Rs):"));
        bidBar.add(bidField);
        bidBar.add(place);
        bidBar.add(history);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(new JScrollPane(details), BorderLayout.CENTER);
        south.add(bidBar, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(AuctionGUI.scroll(auctionTable), BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel tablePanel(String text, DefaultTableModel model) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel(text), BorderLayout.NORTH);
        panel.add(AuctionGUI.scroll(AuctionGUI.newTable(model)), BorderLayout.CENTER);
        return panel;
    }

    // =============================================================== actions

    /** Shows the description of the selected auction and fills in the lowest possible bid. */
    private void showDetails() {
        int row = auctionTable.getSelectedRow();
        if (row < 0) return;
        Auction auction = manager.getAuction((Integer) auctionTable.getValueAt(row, 0));
        details.setText(auction.getItem().getTitle() + "\n" + auction.getItem().getDescription());
        bidField.setText(String.valueOf((int) auction.getMinimumNextBid()));
    }

    private void placeBid() {
        int id = AuctionGUI.selectedId(this, auctionTable);
        if (id < 0) return;
        try {
            double amount = AuctionManager.parseAmount(bidField.getText());
            if (!AuctionGUI.confirm(this, "Bid " + Wallet.format(amount) + " on auction #" + id
                    + "?\nThe money is locked in escrow and returned if someone outbids you.")) return;
            manager.placeBid(id, amount);
            refreshAll();
            AuctionGUI.showInfo(this, "Your bid was placed. You are the highest bidder now.");
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
            refreshAll();
        }
    }

    private void viewHistory() {
        int id = AuctionGUI.selectedId(this, auctionTable);
        if (id < 0) return;
        AuctionGUI.showBidHistory(this, manager.getAuction(id), manager.getBidHistory(id));
    }

    // =============================================================== updating the tables

    private void refreshAll() {
        refreshAuctions();

        topModel.setRowCount(0);
        Auction[] top = manager.getTopAuctions(10);
        for (int i = 0; i < top.length; i++) {
            topModel.addRow(new Object[] { i + 1, top[i].getItemId(), top[i].getItem().getTitle(),
                    top[i].getCurrentHighestBid(), leader(top[i]) });
        }

        String me = manager.getCurrentUser().getUsername();
        myBidsModel.setRowCount(0);
        for (Bid b : manager.getMyBids()) {
            Auction a = manager.getAuction(b.getItemId());
            myBidsModel.addRow(new Object[] { b.getBidId(), b.getItemId(),
                    a == null ? "(removed)" : a.getItem().getTitle(), b.getAmount(),
                    b.getFormattedTime(), bidStatus(a, b, me) });
        }
        walletPanel.refresh();
    }

    private void refreshAuctions() {
        try {
            AuctionManager.SearchMode mode = (AuctionManager.SearchMode) searchMode.getSelectedItem();
            Auction[] found = manager.searchAuctions(mode, searchField.getText());
            auctionModel.setRowCount(0);
            for (Auction a : found) {
                auctionModel.addRow(new Object[] { a.getItemId(), a.getItem().getTitle(), a.getSellerUsername(),
                        a.getItem().getStartingPrice(), a.getCurrentHighestBid(), leader(a),
                        a.getMinimumNextBid(), a.getBidHistory().size() });
            }
        } catch (RuntimeException ex) {
            AuctionGUI.showError(this, ex);
        }
    }

    private static String leader(Auction a) {
        return a.getHighestBidder() == null ? "-" : a.getHighestBidder();
    }

    /** Winning / Outbid while the auction is active, Won / Lost after it is sold. */
    private static String bidStatus(Auction a, Bid b, String me) {
        if (a == null) return "Auction removed, money returned";
        boolean leading = me.equalsIgnoreCase(a.getHighestBidder()) && b.getAmount() == a.getCurrentHighestBid();
        switch (a.getStatus()) {
            case ACTIVE:    return leading ? "Winning" : "Outbid";
            case SOLD:      return leading ? "Won" : "Lost";
            case CANCELLED: return "Auction cancelled, money returned";
            default:        return a.getStatus().name();
        }
    }
}
