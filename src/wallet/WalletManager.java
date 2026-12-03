package wallet;

/**
 * Keeps all wallets and the transaction history (both are linked lists) and
 * follows the escrow rules:
 * a bid moves money into escrow, an outbid bidder gets the money back,
 * and when the auction is closed the winner's escrow is paid to the seller.
 */
public class WalletManager {

    private static class WalletNode {
        Wallet wallet;
        WalletNode next;

        WalletNode(Wallet wallet) {
            this.wallet = wallet;
        }
    }

    private static class TransactionNode {
        TransactionHistory transaction;
        TransactionNode next;

        TransactionNode(TransactionHistory transaction) {
            this.transaction = transaction;
        }
    }

    private WalletNode walletHead;
    private int walletCount;
    private TransactionNode transactionHead;      // newest transaction first
    private int transactionCount;
    private int nextTransactionId = 1;

    // ---------------------------------------------------------------- wallets

    /** Creates a wallet for the user (does nothing if there is one already). */
    public void createWallet(String username) {
        if (getWallet(username) != null) return;
        WalletNode node = new WalletNode(new Wallet(username, 0, 0));
        node.next = walletHead;
        walletHead = node;
        walletCount++;
    }

    public Wallet getWallet(String username) {
        for (WalletNode n = walletHead; n != null; n = n.next) {
            if (n.wallet.getUsername().equalsIgnoreCase(username)) return n.wallet;
        }
        return null;
    }

    /** Removes the wallet of a deleted user. */
    public void removeWallet(String username) {
        WalletNode previous = null;
        for (WalletNode n = walletHead; n != null; previous = n, n = n.next) {
            if (n.wallet.getUsername().equalsIgnoreCase(username)) {
                if (previous == null) walletHead = n.next; else previous.next = n.next;
                walletCount--;
                return;
            }
        }
    }

    // ---------------------------------------------------------------- deposit / withdraw

    public void deposit(String username, double amount) {
        getWallet(username).deposit(amount);
        record(username, TransactionHistory.Type.DEPOSIT, amount, 0, "Money added to wallet");
    }

    public void withdraw(String username, double amount) {
        getWallet(username).withdraw(amount);
        record(username, TransactionHistory.Type.WITHDRAWAL, amount, 0, "Money withdrawn from wallet");
    }

    // ---------------------------------------------------------------- escrow

    /** A bid is placed: the amount is locked in escrow. */
    public void holdForBid(String bidder, double amount, int itemId) {
        getWallet(bidder).lockFunds(amount);
        record(bidder, TransactionHistory.Type.ESCROW_HOLD, amount, itemId,
                "Money locked in escrow for item #" + itemId);
    }

    /** The bidder was outbid or the auction was cancelled: the escrow goes back to the balance. */
    public void refund(String bidder, double amount, int itemId, String reason) {
        getWallet(bidder).releaseFunds(amount);
        record(bidder, TransactionHistory.Type.ESCROW_REFUND, amount, itemId, reason + " on item #" + itemId + ", money returned");
    }

    /** The auction is sold: the winner's escrow is paid to the seller. */
    public void payoutToSeller(String winner, String seller, double amount, int itemId) {
        getWallet(winner).consumeEscrow(amount);
        getWallet(seller).deposit(amount);
        record(seller, TransactionHistory.Type.AUCTION_PAYOUT, amount, itemId,
                "Payment for item #" + itemId + " from " + winner);
    }

    // ---------------------------------------------------------------- history

    private void record(String username, TransactionHistory.Type type, double amount, int itemId, String text) {
        TransactionHistory transaction = new TransactionHistory(nextTransactionId++, username, type, amount,
                (int) (System.currentTimeMillis() / 1000), itemId, text);
        TransactionNode node = new TransactionNode(transaction);
        node.next = transactionHead;
        transactionHead = node;
        transactionCount++;
    }

    /** Transactions of one user, newest first. */
    public TransactionHistory[] getTransactions(String username) {
        TransactionHistory[] all = getAllTransactions();
        int count = 0;
        for (TransactionHistory t : all) {
            if (t.getUsername().equalsIgnoreCase(username)) count++;
        }
        TransactionHistory[] result = new TransactionHistory[count];
        int i = 0;
        for (TransactionHistory t : all) {
            if (t.getUsername().equalsIgnoreCase(username)) result[i++] = t;
        }
        return result;
    }

    /** All transactions, newest first. */
    public TransactionHistory[] getAllTransactions() {
        TransactionHistory[] result = new TransactionHistory[transactionCount];
        int i = 0;
        for (TransactionNode n = transactionHead; n != null; n = n.next) result[i++] = n.transaction;
        return result;
    }

    public Wallet[] getAllWallets() {
        Wallet[] result = new Wallet[walletCount];
        int i = 0;
        for (WalletNode n = walletHead; n != null; n = n.next) result[i++] = n.wallet;
        return result;
    }

    /** All money that is currently locked in escrow. */
    public double getTotalEscrow() {
        double sum = 0;
        for (WalletNode n = walletHead; n != null; n = n.next) sum += n.wallet.getEscrowLockedBalance();
        return sum;
    }

    /** Replaces everything with loaded data. Transactions must be newest first. */
    public void restore(Wallet[] wallets, TransactionHistory[] transactions) {
        walletHead = null;
        walletCount = 0;
        transactionHead = null;
        transactionCount = 0;
        nextTransactionId = 1;
        for (Wallet wallet : wallets) {
            WalletNode node = new WalletNode(wallet);
            node.next = walletHead;
            walletHead = node;
            walletCount++;
        }
        TransactionNode last = null;
        for (TransactionHistory t : transactions) {
            TransactionNode node = new TransactionNode(t);
            if (last == null) transactionHead = node; else last.next = node;
            last = node;
            transactionCount++;
            nextTransactionId = Math.max(nextTransactionId, t.getTransactionId() + 1);
        }
    }
}
