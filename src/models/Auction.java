package models;

import dsa.BidHistory;

/**
 * An item put up for sale by a seller, together with its bids.
 * Life of an auction: PENDING (waiting for admin) -> ACTIVE -> SOLD or CANCELLED.
 */
public class Auction {

    public enum Status { PENDING, ACTIVE, SOLD, CANCELLED }

    /** A new bid must be at least this much higher than the current highest bid (in rupees). */
    public static double MIN_INCREMENT = 100;

    private Item item;
    private String sellerUsername;
    private double currentHighestBid;     // equals the starting price until the first bid
    private String highestBidder;         // null while there are no bids
    private Status status;
    private int createdAt;
    private BidHistory bidHistory = new BidHistory();

    /** A new listing, waiting for approval. */
    public Auction(Item item, String sellerUsername) {
        this(item, sellerUsername, item.getStartingPrice(), null, Status.PENDING, (int) (System.currentTimeMillis() / 1000));
    }

    /** Used when loading saved data. */
    public Auction(Item item, String sellerUsername, double currentHighestBid, String highestBidder,
                   Status status, int createdAt) {
        this.item = item;
        this.sellerUsername = sellerUsername;
        this.currentHighestBid = currentHighestBid;
        this.highestBidder = highestBidder;
        this.status = status;
        this.createdAt = createdAt;
    }

    /** Saves the bid in the history and makes the bidder the new leader. */
    public void recordBid(Bid bid) {
        bidHistory.add(bid);
        currentHighestBid = bid.getAmount();
        highestBidder = bid.getBidderUsername();
    }

    /** The lowest amount the next bid can have. */
    public double getMinimumNextBid() {
        return hasBids() ? currentHighestBid + MIN_INCREMENT : item.getStartingPrice();
    }

    public boolean hasBids() { return highestBidder != null; }

    public int getItemId() { return item.getItemId(); }
    public Item getItem() { return item; }
    public String getSellerUsername() { return sellerUsername; }
    public double getCurrentHighestBid() { return currentHighestBid; }
    public String getHighestBidder() { return highestBidder; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public int getCreatedAt() { return createdAt; }
    public BidHistory getBidHistory() { return bidHistory; }
}
