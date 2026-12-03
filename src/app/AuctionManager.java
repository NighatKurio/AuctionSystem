package app;

import dsa.DailyBidStatsBST.DailyBidNode;

import models.Auction;
import models.Bid;
import models.Item;
import dsa.ActionStack.Action;
import models.User;
import wallet.TransactionHistory;
import wallet.Wallet;

import java.io.IOException;
import java.util.ArrayList;

/**
 * The "brain" of the program. The screens call this class, and it checks the rules
 * (who is allowed to do what, enough money, valid input), changes the data and saves it.
 * Every problem is reported as an AuctionException with a message the user can read.
 */
public class AuctionManager {

    /** A broken rule or wrong input. The message is shown to the user. */
    public static class AuctionException extends RuntimeException {

        public AuctionException(String message) {
            super(message);
        }
    }

    /** How a bidder can search. */
    public enum SearchMode {
        TITLE("Title"), ITEM_ID("Item ID");

        private String label;

        SearchMode(String label) {
            this.label = label;
        }

                public String toString() {
            return label;
        }
    }

    /** Numbers shown on the admin statistics tab. */
    public static class Statistics {
        public int totalUsers, admins, sellers, bidders;
        public int pendingListings, activeAuctions, soldAuctions, cancelledAuctions;
        public int totalBids;
        public double salesVolume, escrowHeld;
    }

    private static double MAX_AMOUNT = 100000000;

    private AuctionSystem system;
    private User currentUser;

    public AuctionManager(AuctionSystem system) {
        this.system = system;
    }

    // =============================================================== login / register

    /** Creates a seller or bidder account together with its wallet. */
    public void register(String username, String password, String email, User.Role role) {
        username = username.trim();
        email = email.trim();
        if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new AuctionException("Username must be 3-20 characters: letters, digits or underscore.");
        }
        if (password.length() < 6) {
            throw new AuctionException("Password must be at least 6 characters.");
        }
        if (!email.contains("@") || email.contains(" ")) {
            throw new AuctionException("Please enter a valid email address.");
        }
        if (system.getUsers().contains(username)) {
            throw new AuctionException("That username is already taken.");
        }

        int id = system.nextUserId();
        User user = new User(id, username, password, email, role);
        system.getUsers().insert(user);
        system.getWalletManager().createWallet(username);
        log(Action.Type.REGISTER, username, 0, role.name());
        persist();
    }

    public User login(String username, String password) {
        User user = system.getUsers().search(username.trim());
        if (user == null || !user.checkPassword(password)) {
            throw new AuctionException("Wrong username or password.");
        }
        currentUser = user;
        log(Action.Type.LOGIN, user.getUsername(), 0, "");
        return user;
    }

    public void logout() {
        if (currentUser != null) log(Action.Type.LOGOUT, currentUser.getUsername(), 0, "");
        currentUser = null;
    }

    public User getCurrentUser() { return currentUser; }

    // =============================================================== seller

    /** Sends a new listing to the admin for approval. */
    public Auction createListing(String title, String description, double startingPrice) {
        User seller = requireRole(User.Role.SELLER);
        title = title.trim();
        if (title.length() < 3 || title.length() > 100) {
            throw new AuctionException("Title must be between 3 and 100 characters.");
        }
        Item item = new Item(system.nextItemId(), title, description.trim(), startingPrice);
        Auction auction = new Auction(item, seller.getUsername());
        system.getAuctions().insert(auction);
        system.getPendingQueue().enqueue(auction);
        log(Action.Type.CREATE_LISTING, seller.getUsername(), item.getItemId(), title);
        persist();
        return auction;
    }

    /** All listings of the logged-in seller. */
    public Auction[] getMyListings() {
        User seller = requireRole(User.Role.SELLER);
        return system.getAuctions().filter(a -> a.getSellerUsername().equalsIgnoreCase(seller.getUsername()));
    }

    /**
     * Closes an active auction of the seller. With bids it is SOLD and the winner's
     * escrow is paid to the seller. Without bids it is CANCELLED.
     */
    public Auction closeAuction(int itemId) {
        User seller = requireRole(User.Role.SELLER);
        Auction auction = requireAuction(itemId);
        if (!auction.getSellerUsername().equalsIgnoreCase(seller.getUsername())) {
            throw new AuctionException("You can only close your own auctions.");
        }
        if (auction.getStatus() != Auction.Status.ACTIVE) {
            throw new AuctionException("Only active auctions can be closed.");
        }

        if (auction.hasBids()) {
            system.getWalletManager().payoutToSeller(auction.getHighestBidder(), seller.getUsername(),
                    auction.getCurrentHighestBid(), itemId);
            auction.setStatus(Auction.Status.SOLD);
        } else {
            auction.setStatus(Auction.Status.CANCELLED);
        }
        system.getActiveAuctions().remove(itemId);
        system.getTopBids().remove(itemId);
        log(Action.Type.CLOSE_AUCTION, seller.getUsername(), itemId, auction.getStatus().name());
        persist();
        return auction;
    }

    // =============================================================== bidder

    /** All auctions that are open for bidding. */
    public Auction[] getActiveAuctions() {
        requireUser();
        return system.getActiveAuctions().toArray();
    }

    /** Searches the active auctions. An empty search text shows all of them. */
    public Auction[] searchAuctions(SearchMode mode, String text) {
        requireUser();
        text = text.trim().toLowerCase();
        if (text.isEmpty()) return getActiveAuctions();

        if (mode == SearchMode.ITEM_ID) {
            try {
                Auction found = system.getAuctions().search(Integer.parseInt(text));
                if (found != null && found.getStatus() == Auction.Status.ACTIVE) return new Auction[] { found };
                return new Auction[0];
            } catch (NumberFormatException e) {
                throw new AuctionException("Item ID must be a whole number.");
            }
        }
        String word = text;
        return system.getAuctions().filter(a -> a.getStatus() == Auction.Status.ACTIVE
                && a.getItem().getTitle().toLowerCase().contains(word));
    }

    /** The n active auctions with the highest bids (from the max-heap). */
    public Auction[] getTopAuctions(int n) {
        requireUser();
        return system.getTopBids().topN(n);
    }

    /**
     * Places a bid. Rules: the auction must be active, you cannot bid on your own item,
     * you cannot outbid yourself, the amount must reach the minimum bid and your wallet must cover it.
     * The amount moves into escrow and the previous leader gets their money back.
     */
    public void placeBid(int itemId, double amount) {
        User bidder = requireRole(User.Role.BIDDER);
        Auction auction = requireAuction(itemId);

        if (auction.getStatus() != Auction.Status.ACTIVE) {
            throw new AuctionException("This auction is not open for bidding.");
        }
        if (auction.getSellerUsername().equalsIgnoreCase(bidder.getUsername())) {
            throw new AuctionException("You cannot bid on your own item.");
        }
        if (bidder.getUsername().equalsIgnoreCase(auction.getHighestBidder())) {
            throw new AuctionException("You are already the highest bidder.");
        }
        if (amount < auction.getMinimumNextBid()) {
            throw new AuctionException("Your bid must be at least " + Wallet.format(auction.getMinimumNextBid()) + ".");
        }
        Wallet wallet = getWallet();
        if (wallet.getWalletBalance() < amount) {
            throw new AuctionException("Not enough balance. You have " + Wallet.format(wallet.getWalletBalance())
                    + " but the bid is " + Wallet.format(amount) + ".");
        }

        String previousBidder = auction.getHighestBidder();
        double previousAmount = auction.getCurrentHighestBid();
        system.getWalletManager().holdForBid(bidder.getUsername(), amount, itemId);
        if (previousBidder != null) {
            system.getWalletManager().refund(previousBidder, previousAmount, itemId, "Outbid");
        }

        Bid bid = new Bid(system.nextBidId(), itemId, bidder.getUsername(), amount, (int) (System.currentTimeMillis() / 1000));
        auction.recordBid(bid);
        system.getTopBids().update(auction);
        system.getDailyStats().recordBid(bid.getTimestamp(), amount);
        log(Action.Type.PLACE_BID, bidder.getUsername(), itemId, Wallet.format(amount));
        persist();
    }

    /** All bids of the logged-in bidder. */
    public ArrayList<Bid> getMyBids() {
        User bidder = requireRole(User.Role.BIDDER);
        ArrayList<Bid> mine = new ArrayList<>();
        for (Auction a : system.getAuctions().inOrderTraversal()) {
            mine.addAll(a.getBidHistory().getBidsBy(bidder.getUsername()));
        }
        mine.sort((x, y) -> y.getBidId() - x.getBidId());      // newest first
        return mine;
    }

    /** Bids of one auction, newest first. */
    public Bid[] getBidHistory(int itemId) {
        requireUser();
        return requireAuction(itemId).getBidHistory().toArrayNewestFirst();
    }

    /** Finds an auction by id (null if it does not exist). */
    public Auction getAuction(int itemId) {
        return system.getAuctions().search(itemId);
    }

    // =============================================================== admin

    public User[] getAllUsers() {
        requireRole(User.Role.ADMIN);
        return system.getUsers().inOrderTraversal();
    }

    /** Deletes an account. Not possible while the user has money in the wallet or open listings. */
    public void deleteUser(String username) {
        User admin = requireRole(User.Role.ADMIN);
        User target = system.getUsers().search(username);
        if (target == null) throw new AuctionException("User not found.");
        if (target.getRole() == User.Role.ADMIN) throw new AuctionException("Admin accounts cannot be deleted.");

        if (system.getWalletManager().getWallet(username).getTotalBalance() != 0) {
            throw new AuctionException(username + " still has money in the wallet.");
        }
        Auction[] open = system.getAuctions().filter(a -> a.getSellerUsername().equalsIgnoreCase(username)
                && (a.getStatus() == Auction.Status.ACTIVE || a.getStatus() == Auction.Status.PENDING));
        if (open.length > 0) {
            throw new AuctionException(username + " still has pending or active listings.");
        }
        system.getWalletManager().removeWallet(username);
        system.getUsers().delete(username);
        log(Action.Type.DELETE_USER, admin.getUsername(), 0, username);
        persist();
    }

    public Auction[] getAllListings() {
        requireRole(User.Role.ADMIN);
        return system.getAuctions().inOrderTraversal();
    }

    /** Listings waiting for approval, oldest first. */
    public Auction[] getPendingListings() {
        requireRole(User.Role.ADMIN);
        return system.getPendingQueue().toArray();
    }

    public void approveListing(int itemId) {
        User admin = requireRole(User.Role.ADMIN);
        Auction auction = requirePending(itemId);
        system.getPendingQueue().remove(itemId);
        auction.setStatus(Auction.Status.ACTIVE);
        system.getActiveAuctions().add(auction);
        system.getTopBids().insert(auction);
        Action action = new Action(Action.Type.APPROVE_LISTING, admin.getUsername(), itemId, auction.getItem().getTitle());
        system.getUndoStack().push(action);
        system.getActivityLog().push(action);
        persist();
    }

    public void rejectListing(int itemId) {
        User admin = requireRole(User.Role.ADMIN);
        Auction auction = requirePending(itemId);
        system.getPendingQueue().remove(itemId);
        auction.setStatus(Auction.Status.CANCELLED);
        Action action = new Action(Action.Type.REJECT_LISTING, admin.getUsername(), itemId, auction.getItem().getTitle());
        system.getUndoStack().push(action);
        system.getActivityLog().push(action);
        persist();
    }

    public boolean canUndo() {
        return !system.getUndoStack().isEmpty();
    }

    /**
     * Undoes the last approve/reject decision (stack: last in, first out).
     * The listing goes back to the front of the pending queue.
     */
    public String undoLastDecision() {
        User admin = requireRole(User.Role.ADMIN);
        Action last = system.getUndoStack().pop();
        if (last == null) throw new AuctionException("There is nothing to undo.");
        Auction auction = system.getAuctions().search(last.getItemId());
        if (auction == null) {
            throw new AuctionException("Listing #" + last.getItemId() + " no longer exists.");
        }

        String text;
        if (last.getType() == Action.Type.APPROVE_LISTING) {
            if (auction.getStatus() != Auction.Status.ACTIVE || auction.hasBids()) {
                throw new AuctionException("The approval of #" + auction.getItemId()
                        + " cannot be undone because bidding has already started.");
            }
            system.getActiveAuctions().remove(auction.getItemId());
            system.getTopBids().remove(auction.getItemId());
            text = "Approval of #" + auction.getItemId() + " undone";
        } else {
            if (auction.getStatus() != Auction.Status.CANCELLED) {
                throw new AuctionException("The rejection of #" + auction.getItemId() + " cannot be undone.");
            }
            text = "Rejection of #" + auction.getItemId() + " undone";
        }
        auction.setStatus(Auction.Status.PENDING);
        system.getPendingQueue().enqueueFront(auction);
        log(Action.Type.UNDO_MODERATION, admin.getUsername(), auction.getItemId(), text);
        persist();
        return text;
    }

    /** Removes a listing completely. The leading bidder (if any) gets the money back. */
    public void deleteListing(int itemId) {
        User admin = requireRole(User.Role.ADMIN);
        Auction auction = requireAuction(itemId);
        if (auction.getStatus() == Auction.Status.SOLD) {
            throw new AuctionException("Sold auctions cannot be deleted.");
        }
        if (auction.getStatus() == Auction.Status.PENDING) {
            system.getPendingQueue().remove(itemId);
        }
        if (auction.getStatus() == Auction.Status.ACTIVE) {
            if (auction.hasBids()) {
                system.getWalletManager().refund(auction.getHighestBidder(), auction.getCurrentHighestBid(),
                        itemId, "Auction deleted");
            }
            system.getActiveAuctions().remove(itemId);
            system.getTopBids().remove(itemId);
        }
        system.getAuctions().delete(itemId);
        log(Action.Type.DELETE_LISTING, admin.getUsername(), itemId, auction.getItem().getTitle());
        persist();
    }

    public Statistics getStatistics() {
        requireRole(User.Role.ADMIN);
        Statistics s = new Statistics();
        for (User u : system.getUsers().inOrderTraversal()) {
            s.totalUsers++;
            if (u.getRole() == User.Role.ADMIN) s.admins++;
            else if (u.getRole() == User.Role.SELLER) s.sellers++;
            else s.bidders++;
        }
        for (Auction a : system.getAuctions().inOrderTraversal()) {
            s.totalBids += a.getBidHistory().size();
            switch (a.getStatus()) {
                case PENDING: s.pendingListings++; break;
                case ACTIVE: s.activeAuctions++; break;
                case SOLD:
                    s.soldAuctions++;
                    s.salesVolume += a.getCurrentHighestBid();
                    break;
                default: s.cancelledAuctions++; break;
            }
        }
        s.escrowHeld = system.getWalletManager().getTotalEscrow();
        return s;
    }

    /** Bidding numbers per day (from the daily-statistics tree). */
    public DailyBidNode[] getDailyStats() {
        requireRole(User.Role.ADMIN);
        return system.getDailyStats().inOrderTraversal();
    }

    /** The latest actions of this session, newest first. */
    public Action[] getRecentActivity(int limit) {
        requireRole(User.Role.ADMIN);
        return system.getActivityLog().toArray(limit);
    }

    // =============================================================== wallet

    public Wallet getWallet() {
        String username = requireUser().getUsername();
        system.getWalletManager().createWallet(username);      // does nothing if it exists
        return system.getWalletManager().getWallet(username);
    }

    public void deposit(double amount) {
        String username = requireUser().getUsername();
        getWallet();
        system.getWalletManager().deposit(username, amount);
        log(Action.Type.DEPOSIT, username, 0, Wallet.format(amount));
        persist();
    }

    public void withdraw(double amount) {
        String username = requireUser().getUsername();
        system.getWalletManager().withdraw(username, amount);
        log(Action.Type.WITHDRAW, username, 0, Wallet.format(amount));
        persist();
    }

    public TransactionHistory[] getTransactions() {
        return system.getWalletManager().getTransactions(requireUser().getUsername());
    }

    // =============================================================== helpers

    /** Turns text typed by the user ("1,500" or "Rs 1500") into whole rupees. */
    public static double parseAmount(String text) {
        String cleaned = text.trim().toLowerCase().replace("rs", "").replace(",", "").trim();
        double value;
        try {
            value = Math.round(Double.parseDouble(cleaned));
        } catch (NumberFormatException e) {
            throw new AuctionException("\"" + text.trim() + "\" is not a valid amount.");
        }
        if (value <= 0) throw new AuctionException("The amount must be greater than zero.");
        if (value > MAX_AMOUNT) throw new AuctionException("That amount is too high.");
        return value;
    }

    public void saveNow() throws IOException {
        system.save();
    }

    private void persist() {
        try {
            system.save();
        } catch (IOException e) {
            throw new AuctionException("The change was made but could not be saved: " + e.getMessage());
        }
    }

    private void log(Action.Type type, String actor, int itemId, String details) {
        system.getActivityLog().push(new Action(type, actor, itemId, details));
    }

    private User requireUser() {
        if (currentUser == null) throw new AuctionException("Please log in first.");
        return currentUser;
    }

    private User requireRole(User.Role role) {
        User user = requireUser();
        if (user.getRole() != role) throw new AuctionException("This action is only for " + role.name().toLowerCase() + "s.");
        return user;
    }

    private Auction requireAuction(int itemId) {
        Auction auction = system.getAuctions().search(itemId);
        if (auction == null) throw new AuctionException("Auction #" + itemId + " does not exist.");
        return auction;
    }

    private Auction requirePending(int itemId) {
        Auction auction = requireAuction(itemId);
        if (auction.getStatus() != Auction.Status.PENDING) {
            throw new AuctionException("Listing #" + itemId + " is not waiting for approval.");
        }
        return auction;
    }
}
