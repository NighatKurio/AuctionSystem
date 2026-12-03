package dsa;

import models.Bid;

/** Stack (last in, first out) of actions, built with linked nodes. */
public class ActionStack {

    private static class Node {
        Action action;
        Node below;

        Node(Action action, Node below) {
            this.action = action;
            this.below = below;
        }
    }

    private Node top;
    private int size;

    public void push(Action action) {
        top = new Node(action, top);
        size++;
    }

    /** Removes and returns the newest action (null if the stack is empty). */
    public Action pop() {
        if (top == null) return null;
        Action action = top.action;
        top = top.below;
        size--;
        return action;
    }

    /** Up to {@code limit} actions, newest first. */
    public Action[] toArray(int limit) {
        int count = Math.min(limit, size);
        Action[] result = new Action[count];
        Node current = top;
        for (int i = 0; i < count; i++) {
            result[i] = current.action;
            current = current.below;
        }
        return result;
    }

    public void clear() {
        top = null;
        size = 0;
    }

    public boolean isEmpty() { return size == 0; }
public static class Action {

    public enum Type {
        REGISTER, LOGIN, LOGOUT,
        CREATE_LISTING, APPROVE_LISTING, REJECT_LISTING, DELETE_LISTING, UNDO_MODERATION,
        PLACE_BID, CLOSE_AUCTION, DEPOSIT, WITHDRAW, DELETE_USER
    }

    private Type type;
    private String actor;
    private int itemId;      // 0 if the action has no item
    private String details;
    private int timestamp;

    public Action(Type type, String actor, int itemId, String details) {
        this.type = type;
        this.actor = actor;
        this.itemId = itemId;
        this.details = details;
        this.timestamp = (int) (System.currentTimeMillis() / 1000);
    }

    public Type getType() { return type; }
    public String getActor() { return actor; }
    public int getItemId() { return itemId; }
    public String getDetails() { return details; }
    public String getFormattedTime() { return Bid.formatTime(timestamp); }
}

}
