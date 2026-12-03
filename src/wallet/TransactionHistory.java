package wallet;

import models.Bid;

/** One line of a user's money history. */
public class TransactionHistory {

    public enum Type { DEPOSIT, WITHDRAWAL, ESCROW_HOLD, ESCROW_REFUND, AUCTION_PAYOUT }

    private int transactionId;
    private String username;
    private Type type;
    private double amount;
    private int timestamp;
    private int itemId;            // 0 if there is no item
    private String description;

    public TransactionHistory(int transactionId, String username, Type type, double amount,
                              int timestamp, int itemId, String description) {
        this.transactionId = transactionId;
        this.username = username;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.itemId = itemId;
        this.description = description;
    }

    public int getTransactionId() { return transactionId; }
    public String getUsername() { return username; }
    public Type getType() { return type; }
    public double getAmount() { return amount; }
    public int getTimestamp() { return timestamp; }
    public int getItemId() { return itemId; }
    public String getDescription() { return description; }
    public String getFormattedTime() { return Bid.formatTime(timestamp); }
}
