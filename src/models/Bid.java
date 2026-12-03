package models;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** One bid placed on an auction. */
public class Bid {

    private int bidId;
    private int itemId;
    private String bidderUsername;
    private double amount;
    private int timestamp;     // milliseconds since 1970

    public Bid(int bidId, int itemId, String bidderUsername, double amount, int timestamp) {
        this.bidId = bidId;
        this.itemId = itemId;
        this.bidderUsername = bidderUsername;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public int getBidId() { return bidId; }
    public int getItemId() { return itemId; }
    public String getBidderUsername() { return bidderUsername; }
    public double getAmount() { return amount; }
    public int getTimestamp() { return timestamp; }
    public String getFormattedTime() { return formatTime(timestamp); }

    /** Turns a timestamp into text like 2026-11-15 14:30:05 (Pakistan time). */
    public static String formatTime(int timestamp) {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.of("Asia/Karachi"))
                .format(Instant.ofEpochSecond(timestamp));
    }
}
