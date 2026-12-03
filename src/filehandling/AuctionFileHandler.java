package filehandling;

import models.User;
import models.Auction;
import models.Bid;
import models.Item;
import wallet.TransactionHistory;
import wallet.Wallet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads the data as simple text files in one folder.
 * Every line is one record and the fields are separated by a TAB character.
 * Files: users.txt, auctions.txt, bids.txt, wallets.txt, transactions.txt
 */
public class AuctionFileHandler {

    private Path directory;

    public AuctionFileHandler(Path directory) {
        this.directory = directory;
    }

    // ---------------------------------------------------------------- users

    public void saveUsers(User[] users) throws IOException {
        List<String> lines = new ArrayList<>();
        for (User u : users) {
            lines.add(line(u.getUserId(), u.getUsername(), u.getPassword(), u.getEmail(), u.getRole()));
        }
        write("users.txt", lines);
    }

    public User[] loadUsers() throws IOException {
        List<String[]> rows = read("users.txt");
        User[] users = new User[rows.size()];
        for (int i = 0; i < users.length; i++) {
            String[] r = rows.get(i);
            int id = Integer.parseInt(r[0]);
            users[i] = new User(id, r[1], r[2], r[3], User.Role.valueOf(r[4]));
        }
        return users;
    }

    // ---------------------------------------------------------------- auctions (item data is saved with them)

    public void saveAuctions(Auction[] auctions) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Auction a : auctions) {
            Item item = a.getItem();
            lines.add(line(item.getItemId(), a.getSellerUsername(), item.getTitle(), item.getDescription(),
                    item.getStartingPrice(), a.getCurrentHighestBid(),
                    a.getHighestBidder() == null ? "" : a.getHighestBidder(), a.getStatus(), a.getCreatedAt()));
        }
        write("auctions.txt", lines);
    }

    public Auction[] loadAuctions() throws IOException {
        List<String[]> rows = read("auctions.txt");
        Auction[] auctions = new Auction[rows.size()];
        for (int i = 0; i < auctions.length; i++) {
            String[] r = rows.get(i);
            Item item = new Item(Integer.parseInt(r[0]), r[2], r[3], Double.parseDouble(r[4]));
            String leader = r[6].isEmpty() ? null : r[6];
            auctions[i] = new Auction(item, r[1], Double.parseDouble(r[5]), leader,
                    Auction.Status.valueOf(r[7]), Integer.parseInt(r[8]));
        }
        return auctions;
    }

    // ---------------------------------------------------------------- bids

    public void saveBids(Bid[] bids) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Bid b : bids) {
            lines.add(line(b.getBidId(), b.getItemId(), b.getBidderUsername(), b.getAmount(), b.getTimestamp()));
        }
        write("bids.txt", lines);
    }

    public Bid[] loadBids() throws IOException {
        List<String[]> rows = read("bids.txt");
        Bid[] bids = new Bid[rows.size()];
        for (int i = 0; i < bids.length; i++) {
            String[] r = rows.get(i);
            bids[i] = new Bid(Integer.parseInt(r[0]), Integer.parseInt(r[1]), r[2],
                    Double.parseDouble(r[3]), Integer.parseInt(r[4]));
        }
        return bids;
    }

    // ---------------------------------------------------------------- wallets

    public void saveWallets(Wallet[] wallets) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Wallet w : wallets) {
            lines.add(line(w.getUsername(), w.getWalletBalance(), w.getEscrowLockedBalance()));
        }
        write("wallets.txt", lines);
    }

    public Wallet[] loadWallets() throws IOException {
        List<String[]> rows = read("wallets.txt");
        Wallet[] wallets = new Wallet[rows.size()];
        for (int i = 0; i < wallets.length; i++) {
            String[] r = rows.get(i);
            wallets[i] = new Wallet(r[0], Double.parseDouble(r[1]), Double.parseDouble(r[2]));
        }
        return wallets;
    }

    // ---------------------------------------------------------------- transactions

    public void saveTransactions(TransactionHistory[] transactions) throws IOException {
        List<String> lines = new ArrayList<>();
        for (TransactionHistory t : transactions) {
            lines.add(line(t.getTransactionId(), t.getUsername(), t.getType(), t.getAmount(),
                    t.getTimestamp(), t.getItemId(), t.getDescription()));
        }
        write("transactions.txt", lines);
    }

    public TransactionHistory[] loadTransactions() throws IOException {
        List<String[]> rows = read("transactions.txt");
        TransactionHistory[] transactions = new TransactionHistory[rows.size()];
        for (int i = 0; i < transactions.length; i++) {
            String[] r = rows.get(i);
            transactions[i] = new TransactionHistory(Integer.parseInt(r[0]), r[1],
                    TransactionHistory.Type.valueOf(r[2]), Double.parseDouble(r[3]),
                    Integer.parseInt(r[4]), Integer.parseInt(r[5]), r[6]);
        }
        return transactions;
    }

    // ---------------------------------------------------------------- helpers

    /** Joins the values into one line, separated by TAB (tabs and line breaks inside a value become spaces). */
    private String line(Object... values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append('\t');
            sb.append(String.valueOf(values[i]).replaceAll("[\t\r\n]", " "));
        }
        return sb.toString();
    }

    private void write(String fileName, List<String> lines) throws IOException {
        Files.createDirectories(directory);
        Files.write(directory.resolve(fileName), lines, StandardCharsets.UTF_8);
    }

    /** Reads a file and splits every line into its fields. A missing file means "no data yet". */
    private List<String[]> read(String fileName) throws IOException {
        List<String[]> rows = new ArrayList<>();
        Path file = directory.resolve(fileName);
        if (!Files.exists(file)) return rows;
        for (String text : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!text.isEmpty()) rows.add(text.split("\t", -1));
        }
        return rows;
    }
}
