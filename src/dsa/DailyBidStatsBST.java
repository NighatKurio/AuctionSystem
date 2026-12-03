package dsa;

import models.Bid;

/**
 * Binary search tree with one node per day (the date text sorts in the right order).
 * Each node counts the bids of that day.
 */
public class DailyBidStatsBST {

    private DailyBidNode root;
    private int size;

    /** Adds one bid to the numbers of the day it was placed. */
    public void recordBid(int timestamp, double amount) {
        String date = Bid.formatTime(timestamp).substring(0, 10);    // the yyyy-MM-dd part
        DailyBidNode node = findOrCreate(date);
        node.bidCount++;
        node.totalAmount += amount;
        if (amount > node.highestBid) node.highestBid = amount;
    }

    private DailyBidNode findOrCreate(String date) {
        if (root == null) {
            root = new DailyBidNode(date);
            size++;
            return root;
        }
        DailyBidNode current = root;
        while (true) {
            int cmp = date.compareTo(current.date);
            if (cmp == 0) return current;
            if (cmp < 0) {
                if (current.left == null) {
                    current.left = new DailyBidNode(date);
                    size++;
                    return current.left;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new DailyBidNode(date);
                    size++;
                    return current.right;
                }
                current = current.right;
            }
        }
    }

    /** All days in date order. */
    public DailyBidNode[] inOrderTraversal() {
        DailyBidNode[] result = new DailyBidNode[size];
        fill(root, result, 0);
        return result;
    }

    private int fill(DailyBidNode node, DailyBidNode[] result, int index) {
        if (node == null) return index;
        index = fill(node.left, result, index);
        result[index++] = node;
        return fill(node.right, result, index);
    }
public static class DailyBidNode {
    String date;
    int bidCount;
    double totalAmount;
    double highestBid;
    DailyBidNode left;
    DailyBidNode right;

    DailyBidNode(String date) { this.date = date; }
    public String getDate() { return date; }
    public int getBidCount() { return bidCount; }
    public double getTotalAmount() { return totalAmount; }
    public double getHighestBid() { return highestBid; }
    public double getAverageBid() { return bidCount == 0 ? 0 : Math.round(totalAmount / bidCount); }
}
}
