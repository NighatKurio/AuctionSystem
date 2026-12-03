package dsa;

import models.Auction;
import java.util.ArrayList;
import java.util.function.Predicate;

/**
 * Binary search tree of auctions, ordered by item id.
 * Item ids always grow, so a normal BST would turn into a long chain.
 * That is why this tree balances itself with AVL rotations.
 */
public class AuctionBST {

    private AuctionTreeNode root;
    private int size;

    /** Adds an auction. Returns false if the item id already exists. */
    public boolean insert(Auction auction) {
        if (search(auction.getItemId()) != null) return false;
        root = insert(root, auction);
        size++;
        return true;
    }

    private AuctionTreeNode insert(AuctionTreeNode node, Auction auction) {
        if (node == null) return new AuctionTreeNode(auction);
        if (auction.getItemId() < node.auction.getItemId()) {
            node.left = insert(node.left, auction);
        } else {
            node.right = insert(node.right, auction);
        }
        return balance(node);
    }

    /** Finds an auction by item id, or returns null. */
    public Auction search(int itemId) {
        AuctionTreeNode current = root;
        while (current != null) {
            if (itemId == current.auction.getItemId()) return current.auction;
            current = itemId < current.auction.getItemId() ? current.left : current.right;
        }
        return null;
    }

    /** Removes the auction with this item id. */
    public void delete(int itemId) {
        if (search(itemId) == null) return;
        root = delete(root, itemId);
        size--;
    }

    private AuctionTreeNode delete(AuctionTreeNode node, int itemId) {
        if (itemId < node.auction.getItemId()) {
            node.left = delete(node.left, itemId);
        } else if (itemId > node.auction.getItemId()) {
            node.right = delete(node.right, itemId);
        } else {
            if (node.left == null) return node.right;    // 0 or 1 child
            if (node.right == null) return node.left;    // 1 child
            // 2 children: copy the smallest auction of the right side here, then delete that one
            AuctionTreeNode smallest = node.right;
            while (smallest.left != null) smallest = smallest.left;
            node.auction = smallest.auction;
            node.right = delete(node.right, smallest.auction.getItemId());
        }
        return balance(node);
    }

    /** All auctions in order of item id. */
    public Auction[] inOrderTraversal() {
        Auction[] result = new Auction[size];
        fill(root, result, 0);
        return result;
    }

    private int fill(AuctionTreeNode node, Auction[] result, int index) {
        if (node == null) return index;
        index = fill(node.left, result, index);
        result[index++] = node.auction;
        return fill(node.right, result, index);
    }

    /** All auctions (in order of item id) that match the condition. */
    public Auction[] filter(Predicate<Auction> condition) {
        ArrayList<Auction> matches = new ArrayList<>();
        for (Auction a : inOrderTraversal()) {
            if (condition.test(a)) matches.add(a);
        }
        return matches.toArray(new Auction[0]);
    }

    // ---------------------------------------------------------------- AVL balancing

    private int height(AuctionTreeNode node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(AuctionTreeNode node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private AuctionTreeNode rotateRight(AuctionTreeNode y) {
        AuctionTreeNode x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private AuctionTreeNode rotateLeft(AuctionTreeNode x) {
        AuctionTreeNode y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    /** Fixes the node if its left and right side differ in height by more than 1. */
    private AuctionTreeNode balance(AuctionTreeNode node) {
        updateHeight(node);
        int diff = height(node.left) - height(node.right);
        if (diff > 1) {
            if (height(node.left.left) < height(node.left.right)) node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (diff < -1) {
            if (height(node.right.right) < height(node.right.left)) node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }
}

// Node used internally by AuctionBST.
class AuctionTreeNode {
    Auction auction;
    AuctionTreeNode left;
    AuctionTreeNode right;
    int height = 1;

    AuctionTreeNode(Auction auction) { this.auction = auction; }
}
