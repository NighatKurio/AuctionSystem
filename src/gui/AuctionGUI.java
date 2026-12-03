package gui;

import app.AuctionManager;

import models.Auction;
import models.Bid;
import models.User;
import wallet.TransactionHistory;
import wallet.Wallet;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/**
 * The main window. It shows the login screen, the register screen and the dashboard
 * of the logged-in user. It also has small helper methods that all dashboards use.
 */
@SuppressWarnings({"serial", "this-escape"})
public class AuctionGUI extends JFrame {

    private AuctionManager manager;
    private CardLayout cardLayout = new CardLayout();
    private JPanel cards = new JPanel(cardLayout);
    private JPanel dashboard;

    private JTextField loginUser = new JTextField(18);
    private JPasswordField loginPass = new JPasswordField(18);

    private JTextField regUser = new JTextField(18);
    private JPasswordField regPass = new JPasswordField(18);
    private JPasswordField regConfirm = new JPasswordField(18);
    private JTextField regEmail = new JTextField(18);
    private JComboBox<String> regRole = new JComboBox<>(new String[] { "Bidder", "Seller" });

    public AuctionGUI(AuctionManager manager) {
        super("Online Auction System");
        this.manager = manager;

        cards.add(buildLoginPanel(), "login");
        cards.add(buildRegisterPanel(), "register");
        setContentPane(cards);

        // save the data when the window is closed
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
                        public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
        setSize(1100, 700);
        setLocationRelativeTo(null);
        cardLayout.show(cards, "login");
    }

    // =============================================================== screens

    private void showDashboard(User user) {
        if (user.getRole() == User.Role.ADMIN) dashboard = new AdminDashboard(this, manager);
        else if (user.getRole() == User.Role.SELLER) dashboard = new SellerDashboard(this, manager);
        else dashboard = new BidderDashboard(this, manager);
        cards.add(dashboard, "dashboard");
        cardLayout.show(cards, "dashboard");
    }

    private void logout() {
        manager.logout();
        cards.remove(dashboard);
        cardLayout.show(cards, "login");
    }

    private void exitApplication() {
        try {
            manager.saveNow();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Your data could not be saved: " + e.getMessage());
        }
        dispose();
        System.exit(0);
    }

    // =============================================================== login and register

    private JPanel buildLoginPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Username"));
        form.add(loginUser);
        form.add(new JLabel("Password"));
        form.add(loginPass);

        JButton login = new JButton("Sign in");
        JButton register = new JButton("Create account");
        login.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        register.addActionListener(e -> cardLayout.show(cards, "register"));
        form.add(login);
        form.add(register);

        return centered("Online Auction System", form);
    }

    private void doLogin() {
        try {
            User user = manager.login(loginUser.getText(), new String(loginPass.getPassword()));
            loginUser.setText("");
            loginPass.setText("");
            showDashboard(user);
        } catch (RuntimeException ex) {
            showError(this, ex);
        }
    }

    private JPanel buildRegisterPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Username"));
        form.add(regUser);
        form.add(new JLabel("Password"));
        form.add(regPass);
        form.add(new JLabel("Confirm password"));
        form.add(regConfirm);
        form.add(new JLabel("Email"));
        form.add(regEmail);
        form.add(new JLabel("Account type"));
        form.add(regRole);

        JButton create = new JButton("Create account");
        JButton back = new JButton("Back to sign in");
        create.addActionListener(e -> doRegister());
        back.addActionListener(e -> cardLayout.show(cards, "login"));
        form.add(create);
        form.add(back);

        return centered("Create an account", form);
    }

    private void doRegister() {
        String password = new String(regPass.getPassword());
        if (!password.equals(new String(regConfirm.getPassword()))) {
            showInfo(this, "The two passwords do not match.");
            return;
        }
        User.Role role = regRole.getSelectedItem().equals("Seller") ? User.Role.SELLER : User.Role.BIDDER;
        try {
            manager.register(regUser.getText(), password, regEmail.getText(), role);
            showInfo(this, "Account created. You can sign in now.");
            regUser.setText("");
            regPass.setText("");
            regConfirm.setText("");
            regEmail.setText("");
            cardLayout.show(cards, "login");
        } catch (RuntimeException ex) {
            showError(this, ex);
        }
    }

    /** Puts a title and a form in the middle of the screen. */
    private static JPanel centered(String title, JPanel form) {
        JLabel label = new JLabel(title, JLabel.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 24f));
        JPanel box = new JPanel(new BorderLayout(0, 15));
        box.setBorder(new EmptyBorder(25, 35, 25, 35));
        box.add(label, BorderLayout.NORTH);
        box.add(form, BorderLayout.CENTER);
        JPanel outer = new JPanel(new java.awt.GridBagLayout());
        outer.add(box);
        return outer;
    }

    // =============================================================== helpers used by the dashboards

    /** The blue bar at the top of every dashboard: title, user name and Log out button. */
    JPanel createHeader(String title) {
        JLabel left = new JLabel(title);
        left.setForeground(Color.WHITE);
        left.setFont(left.getFont().deriveFont(Font.BOLD, 16f));

        JLabel who = new JLabel("Signed in as " + manager.getCurrentUser().getUsername());
        who.setForeground(Color.WHITE);
        JButton logout = new JButton("Log out");
        logout.addActionListener(e -> logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(who);
        right.add(logout);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(33, 57, 92));
        header.setBorder(new EmptyBorder(8, 14, 8, 14));
        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    public static void showError(java.awt.Component parent, RuntimeException error) {
        JOptionPane.showMessageDialog(parent, error.getMessage(), "Not possible", JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfo(java.awt.Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Online Auction System", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(java.awt.Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** A table model whose cells cannot be edited. */
    public static DefaultTableModel newModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
                        public boolean isCellEditable(int row, int column) {
                return false;
            }

            /** Tells the table what kind of value a column holds (this is how money gets the "Rs" format). */
                        public Class<?> getColumnClass(int column) {
                if (getRowCount() == 0) return Object.class;
                return getValueAt(0, column).getClass();
            }
        };
    }

    public static JTable newTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Double.class, new MoneyRenderer());
        return table;
    }

    /** Shows money cells as "Rs 1,500". */
    private static class MoneyRenderer extends DefaultTableCellRenderer {
                protected void setValue(Object value) {
            setText(Wallet.format((Double) value));
            setHorizontalAlignment(RIGHT);
        }
    }

    public static JScrollPane scroll(JTable table) {
        return new JScrollPane(table);
    }

    /** The number in the first column of the selected row, or -1 (with a message) if nothing is selected. */
    public static int selectedId(java.awt.Component parent, JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showInfo(parent, "Please select a row in the table first.");
            return -1;
        }
        return (Integer) table.getValueAt(row, 0);
    }

    /** Shows the bids of an auction in a small window. */
    public static void showBidHistory(java.awt.Component parent, Auction auction, Bid[] bids) {
        DefaultTableModel model = newModel("Bid #", "Bidder", "Amount", "Time");
        for (Bid b : bids) {
            model.addRow(new Object[] { b.getBidId(), b.getBidderUsername(), b.getAmount(), b.getFormattedTime() });
        }
        JScrollPane pane = scroll(newTable(model));
        pane.setPreferredSize(new Dimension(500, 250));
        JOptionPane.showMessageDialog(parent, pane, "Bid history - " + auction.getItem().getTitle(),
                JOptionPane.PLAIN_MESSAGE);
    }

    // =============================================================== wallet tab (same for all roles)

    /** Wallet tab: balances, add/withdraw money and the transaction history. */
    public static class WalletPanel extends JPanel {

        private AuctionManager manager;
        private Runnable onChange;
        private JLabel balanceLabel = new JLabel();
        private JTextField amount = new JTextField(10);
        private DefaultTableModel model = newModel("ID", "Time", "Type", "Amount", "Item", "Description");

        public WalletPanel(AuctionManager manager, Runnable onChange) {
            super(new BorderLayout(0, 10));
            this.manager = manager;
            this.onChange = onChange;
            setBorder(new EmptyBorder(12, 12, 12, 12));

            balanceLabel.setFont(balanceLabel.getFont().deriveFont(Font.BOLD, 16f));
            JButton deposit = new JButton("Add money");
            JButton withdraw = new JButton("Withdraw");
            deposit.addActionListener(e -> transfer(true));
            withdraw.addActionListener(e -> transfer(false));

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            actions.add(new JLabel("Amount (Rs):"));
            actions.add(amount);
            actions.add(deposit);
            actions.add(withdraw);
            actions.add(new JLabel("(Money added here is only for practice, no real payment.)"));

            JPanel north = new JPanel(new BorderLayout(0, 10));
            north.add(balanceLabel, BorderLayout.NORTH);
            north.add(actions, BorderLayout.SOUTH);
            add(north, BorderLayout.NORTH);
            add(scroll(newTable(model)), BorderLayout.CENTER);
            refresh();
        }

        private void transfer(boolean isDeposit) {
            try {
                double value = AuctionManager.parseAmount(amount.getText());
                if (isDeposit) manager.deposit(value); else manager.withdraw(value);
                amount.setText("");
                onChange.run();
            } catch (RuntimeException ex) {
                showError(this, ex);
            }
        }

        public void refresh() {
            Wallet wallet = manager.getWallet();
            balanceLabel.setText("Available: " + Wallet.format(wallet.getWalletBalance())
                    + "     In escrow: " + Wallet.format(wallet.getEscrowLockedBalance())
                    + "     Total: " + Wallet.format(wallet.getTotalBalance()));
            model.setRowCount(0);
            for (TransactionHistory t : manager.getTransactions()) {
                model.addRow(new Object[] { t.getTransactionId(), t.getFormattedTime(), t.getType().name(),
                        t.getAmount(), t.getItemId() > 0 ? "#" + t.getItemId() : "", t.getDescription() });
            }
        }
    }
}
