package app;

import models.Auction;
import filehandling.AuctionFileHandler;
import dsa.AuctionList;
import models.Bid;
import dsa.DailyBidStatsBST;
import dsa.MaxHeap;
import dsa.ActionStack;
import dsa.AuctionBST;
import dsa.AuctionQueue;
import models.User;
import dsa.UserBST;
import wallet.WalletManager;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Holds all the data structures of the program and loads/saves them.
 * <ul>
 *   <li>Saved data: users (UserBST), auctions (AuctionBST), bids (BidHistory lists), wallets.</li>
 *   <li>Rebuilt on every start: active list, pending queue, max-heap, daily statistics.</li>
 *   <li>Only while the program runs: two stacks (activity log and undo).</li>
 * </ul>
 */
public class AuctionSystem {

    public static Path DEFAULT_DATA_DIR = Paths.get("data");

    private UserBST users = new UserBST();
    private AuctionBST auctions = new AuctionBST();
    private AuctionList activeAuctions = new AuctionList();
    private AuctionQueue pendingQueue = new AuctionQueue();
    private MaxHeap topBids = new MaxHeap();
    private DailyBidStatsBST dailyStats = new DailyBidStatsBST();
    private ActionStack activityLog = new ActionStack();
    private ActionStack undoStack = new ActionStack();
    private WalletManager walletManager = new WalletManager();
    private AuctionFileHandler fileHandler;

    private int nextUserId = 1;
    private int nextItemId = 1;
    private int nextBidId = 1;

    public AuctionSystem(Path dataDirectory) {
        this.fileHandler = new AuctionFileHandler(dataDirectory);
    }

    /** Loads the saved data and creates the admin account (admin / admin123) on the very first start. */
    public void start() throws IOException {
        try {
            load();
        } catch (RuntimeException e) {
            throw new IOException("A data file is damaged: " + e.getMessage(), e);
        }
        if (!users.contains("admin")) {
            users.insert(new User(nextUserId(), "admin", "admin123", "admin@auction.com", User.Role.ADMIN));
            walletManager.createWallet("admin");
            save();
        }
    }

    private void load() throws IOException {
        for (User u : fileHandler.loadUsers()) {
            users.insert(u);
            nextUserId = Math.max(nextUserId, u.getUserId() + 1);
        }
        walletManager.restore(fileHandler.loadWallets(), fileHandler.loadTransactions());

        for (Auction a : fileHandler.loadAuctions()) {
            auctions.insert(a);
            nextItemId = Math.max(nextItemId, a.getItemId() + 1);
        }
        for (Bid b : fileHandler.loadBids()) {
            Auction a = auctions.search(b.getItemId());
            if (a != null) a.getBidHistory().add(b);
            nextBidId = Math.max(nextBidId, b.getBidId() + 1);
        }

        // rebuild the structures that are not saved
        for (Auction a : auctions.inOrderTraversal()) {
            if (a.getStatus() == Auction.Status.ACTIVE) {
                activeAuctions.add(a);
                topBids.insert(a);
            } else if (a.getStatus() == Auction.Status.PENDING) {
                pendingQueue.enqueue(a);
            }
            for (Bid b : a.getBidHistory().toArray()) dailyStats.recordBid(b.getTimestamp(), b.getAmount());
        }
    }

    /** Writes everything to the data files. */
    public void save() throws IOException {
        fileHandler.saveUsers(users.preOrderTraversal());

        Auction[] all = auctions.inOrderTraversal();
        ArrayList<Bid> bids = new ArrayList<>();
        for (Auction a : all) {
            for (Bid b : a.getBidHistory().toArray()) bids.add(b);
        }
        fileHandler.saveAuctions(all);
        fileHandler.saveBids(bids.toArray(new Bid[0]));
        fileHandler.saveWallets(walletManager.getAllWallets());
        fileHandler.saveTransactions(walletManager.getAllTransactions());
    }

    public int nextUserId() { return nextUserId++; }
    public int nextItemId() { return nextItemId++; }
    public int nextBidId() { return nextBidId++; }

    public UserBST getUsers() { return users; }
    public AuctionBST getAuctions() { return auctions; }
    public AuctionList getActiveAuctions() { return activeAuctions; }
    public AuctionQueue getPendingQueue() { return pendingQueue; }
    public MaxHeap getTopBids() { return topBids; }
    public DailyBidStatsBST getDailyStats() { return dailyStats; }
    public ActionStack getActivityLog() { return activityLog; }
    public ActionStack getUndoStack() { return undoStack; }
    public WalletManager getWalletManager() { return walletManager; }
}
