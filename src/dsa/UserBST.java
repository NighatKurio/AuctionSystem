package dsa;

import models.User;

/** Binary search tree of users, ordered by username (ignoring upper/lower case). */
public class UserBST {

    private UserNode root;
    private int size;

    /** Adds a user. Returns false if the username already exists. */
    public boolean insert(User user) {
        if (root == null) {
            root = new UserNode(user);
            size++;
            return true;
        }
        UserNode current = root;
        while (true) {
            int cmp = user.getUsername().compareToIgnoreCase(current.user.getUsername());
            if (cmp == 0) return false;
            if (cmp < 0) {
                if (current.left == null) {
                    current.left = new UserNode(user);
                    size++;
                    return true;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new UserNode(user);
                    size++;
                    return true;
                }
                current = current.right;
            }
        }
    }

    /** Finds a user by username, or returns null. */
    public User search(String username) {
        UserNode current = root;
        while (current != null) {
            int cmp = username.compareToIgnoreCase(current.user.getUsername());
            if (cmp == 0) return current.user;
            current = cmp < 0 ? current.left : current.right;
        }
        return null;
    }

    public boolean contains(String username) {
        return search(username) != null;
    }

    /** Removes a user from the tree. */
    public void delete(String username) {
        if (search(username) == null) return;
        root = delete(root, username);
        size--;
    }

    private UserNode delete(UserNode node, String username) {
        int cmp = username.compareToIgnoreCase(node.user.getUsername());
        if (cmp < 0) {
            node.left = delete(node.left, username);
        } else if (cmp > 0) {
            node.right = delete(node.right, username);
        } else {
            if (node.left == null) return node.right;    // 0 or 1 child
            if (node.right == null) return node.left;    // 1 child
            // 2 children: copy the smallest user of the right side here, then delete that one
            UserNode smallest = node.right;
            while (smallest.left != null) smallest = smallest.left;
            node.user = smallest.user;
            node.right = delete(node.right, smallest.user.getUsername());
        }
        return node;
    }

    /** All users sorted by username. */
    public User[] inOrderTraversal() {
        User[] result = new User[size];
        fillInOrder(root, result, 0);
        return result;
    }

    private int fillInOrder(UserNode node, User[] result, int index) {
        if (node == null) return index;
        index = fillInOrder(node.left, result, index);
        result[index++] = node.user;
        return fillInOrder(node.right, result, index);
    }

    /** All users in pre-order. Saving in this order keeps the tree shape the same after loading. */
    public User[] preOrderTraversal() {
        User[] result = new User[size];
        fillPreOrder(root, result, 0);
        return result;
    }

    private int fillPreOrder(UserNode node, User[] result, int index) {
        if (node == null) return index;
        result[index++] = node.user;
        index = fillPreOrder(node.left, result, index);
        return fillPreOrder(node.right, result, index);
    }
}

// Node used internally by UserBST.
class UserNode {
    User user;
    UserNode left;
    UserNode right;

    UserNode(User user) { this.user = user; }
}
