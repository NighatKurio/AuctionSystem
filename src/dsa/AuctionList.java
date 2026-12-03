package dsa;

import models.Auction;

/** Linked list of the auctions that are open for bidding. */
public class AuctionList {

    private static class Node {
        Auction auction;
        Node next;

        Node(Auction auction) {
            this.auction = auction;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /** Adds an auction at the end of the list. */
    public void add(Auction auction) {
        Node node = new Node(auction);
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /** Removes the auction with this item id. */
    public void remove(int itemId) {
        Node previous = null;
        for (Node n = head; n != null; previous = n, n = n.next) {
            if (n.auction.getItemId() == itemId) {
                if (previous == null) head = n.next; else previous.next = n.next;
                if (n == tail) tail = previous;
                size--;
                return;
            }
        }
    }

    public Auction[] toArray() {
        Auction[] result = new Auction[size];
        int i = 0;
        for (Node n = head; n != null; n = n.next) result[i++] = n.auction;
        return result;
    }
}
