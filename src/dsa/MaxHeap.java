package dsa;

import models.Auction;

/**
 * Max-heap (stored in an array) of auctions. The auction with the highest current bid is on top.
 * When two auctions have the same bid, the one with the lower item id is higher.
 */
public class MaxHeap {

    private Auction[] heap = new Auction[16];
    private int size;

    public void insert(Auction auction) {
        if (indexOf(auction.getItemId()) >= 0) return;       // already inside
        if (size == heap.length) {
            Auction[] bigger = new Auction[size * 2];
            System.arraycopy(heap, 0, bigger, 0, size);
            heap = bigger;
        }
        heap[size] = auction;
        siftUp(size);
        size++;
    }

    /** Removes the auction with this item id. */
    public void remove(int itemId) {
        int index = indexOf(itemId);
        if (index < 0) return;
        size--;
        heap[index] = heap[size];
        heap[size] = null;
        if (index < size) {
            siftUp(index);
            siftDown(index);
        }
    }

    /** Call this after the highest bid of an auction has changed. */
    public void update(Auction auction) {
        int index = indexOf(auction.getItemId());
        if (index < 0) {
            insert(auction);
        } else {
            siftUp(index);
            siftDown(index);
        }
    }

    /** The n auctions with the highest bids, best first. */
    public Auction[] topN(int n) {
        MaxHeap copy = new MaxHeap();              // work on a copy so this heap stays unchanged
        copy.heap = heap.clone();
        copy.size = size;
        int count = Math.min(n, size);
        Auction[] result = new Auction[count];
        for (int i = 0; i < count; i++) {
            result[i] = copy.heap[0];
            copy.remove(copy.heap[0].getItemId());
        }
        return result;
    }

    private int indexOf(int itemId) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getItemId() == itemId) return i;
        }
        return -1;
    }

    private void siftUp(int i) {
        while (i > 0 && higher(heap[i], heap[(i - 1) / 2])) {
            swap(i, (i - 1) / 2);
            i = (i - 1) / 2;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = left + 1;
            int best = i;
            if (left < size && higher(heap[left], heap[best])) best = left;
            if (right < size && higher(heap[right], heap[best])) best = right;
            if (best == i) return;
            swap(i, best);
            i = best;
        }
    }

    /** True if auction a belongs above auction b. */
    private boolean higher(Auction a, Auction b) {
        if (a.getCurrentHighestBid() != b.getCurrentHighestBid()) {
            return a.getCurrentHighestBid() > b.getCurrentHighestBid();
        }
        return a.getItemId() < b.getItemId();
    }

    private void swap(int i, int j) {
        Auction temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}
