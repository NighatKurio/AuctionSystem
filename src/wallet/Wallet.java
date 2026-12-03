package wallet;

/**
 * A user's money in Pakistani rupees (whole rupees only):
 * the balance that can be spent, and the money locked in escrow behind leading bids.
 */
public class Wallet {

    private String username;
    private double walletBalance;
    private double escrowLockedBalance;

    public Wallet(String username, double walletBalance, double escrowLockedBalance) {
        this.username = username;
        this.walletBalance = walletBalance;
        this.escrowLockedBalance = escrowLockedBalance;
    }

    /** Shows an amount as text, e.g. Rs 1,250 */
    public static String format(double amount) {
        return String.format("Rs %,d", Math.round(amount));
    }

    public void deposit(double amount) {
        walletBalance += amount;
    }

    public void withdraw(double amount) {
        if (walletBalance < amount) {
            throw new IllegalArgumentException("Not enough balance. You have " + format(walletBalance) + " available.");
        }
        walletBalance -= amount;
    }

    /** A bid is placed: moves money from the balance into escrow. */
    public void lockFunds(double amount) {
        withdraw(amount);
        escrowLockedBalance += amount;
    }

    /** Moves money from escrow back to the balance (outbid or auction cancelled). */
    public void releaseFunds(double amount) {
        escrowLockedBalance -= amount;
        walletBalance += amount;
    }

    /** Takes money out of escrow without returning it (it is paid to the seller). */
    public void consumeEscrow(double amount) {
        escrowLockedBalance -= amount;
    }

    public String getUsername() { return username; }
    public double getWalletBalance() { return walletBalance; }
    public double getEscrowLockedBalance() { return escrowLockedBalance; }
    public double getTotalBalance() { return walletBalance + escrowLockedBalance; }
}
