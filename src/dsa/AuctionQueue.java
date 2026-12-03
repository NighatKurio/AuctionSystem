package dsa;

import models.Auction;

/**
 * Queue (first in, first out) of auctions waiting for admin approval, built with linked nodes.
 * The admin can pick any pending auction, so entries can also be removed from the middle,
 * and an undone decision goes back to the front.
 */
public class AuctionQueue {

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

    /** Adds an auction at the back of the line. */
    public void enqueue(Auction auction) {
        Node node = new Node(auction);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /** Adds an auction at the front of the line. */
    public void enqueueFront(Auction auction) {
        Node node = new Node(auction);
        node.next = head;
        head = node;
        if (tail == null) tail = node;
        size++;
    }

    /** Removes the auction with this item id from anywhere in the queue. */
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

    public boolean contains(int itemId) {
        for (Node n = head; n != null; n = n.next) {
            if (n.auction.getItemId() == itemId) return true;
        }
        return false;
    }

    /** Pending auctions, oldest first. */
    public Auction[] toArray() {
        Auction[] result = new Auction[size];
        int i = 0;
        for (Node n = head; n != null; n = n.next) result[i++] = n.auction;
        return result;
    }
}
