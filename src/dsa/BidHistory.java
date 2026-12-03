package dsa;

import models.Bid;

import java.util.ArrayList;

/** Linked list of all bids of one auction, oldest first. */
public class BidHistory {

    private BidNode head;
    private BidNode tail;
    private int size;

    /** Adds a bid at the end of the list. */
    public void add(Bid bid) {
        BidNode node = new BidNode(bid);
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /** Bids oldest first. */
    public Bid[] toArray() {
        Bid[] result = new Bid[size];
        int i = 0;
        for (BidNode n = head; n != null; n = n.next) result[i++] = n.bid;
        return result;
    }

    /** Bids newest first. */
    public Bid[] toArrayNewestFirst() {
        Bid[] result = new Bid[size];
        int i = size - 1;
        for (BidNode n = head; n != null; n = n.next) result[i--] = n.bid;
        return result;
    }

    /** All bids of one bidder. */
    public ArrayList<Bid> getBidsBy(String username) {
        ArrayList<Bid> result = new ArrayList<>();
        for (BidNode n = head; n != null; n = n.next) {
            if (n.bid.getBidderUsername().equalsIgnoreCase(username)) result.add(n.bid);
        }
        return result;
    }

    public int size() { return size; }
}

// Node used internally by BidHistory.
class BidNode {
    Bid bid;
    BidNode next;

    BidNode(Bid bid) { this.bid = bid; }
}
