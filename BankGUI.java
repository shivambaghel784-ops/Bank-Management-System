
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class BankGUI extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/bankmanagement";
    private static final String USER = "root";
    static final String PASSWORD = System.getenv("DB_PASSWORD");

    private JLabel accountsLabel = new JLabel("0");
    private JLabel balanceLabel = new JLabel("₹ 0.00");

    private DefaultTableModel recentModel;
    private JTable recentTable;

    private final Color NAVY = new Color(24, 44, 78);
    private final Color BLUE = new Color(42, 88, 150);
    private final Color BG = new Color(244, 247, 251);

    private final NumberFormat money =
            NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    // ================= MAIN =================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            new BankGUI().setVisible(true);
        });
    }

    // ================= CONSTRUCTOR =================

    public BankGUI() {
        setTitle("Bank Management System");
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setContentPane(root);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("BANK MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel("Bank Dashboard");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(Color.GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(subtitle);

        JButton refreshButton = makeButton("Refresh Dashboard");
        refreshButton.addActionListener(e -> refreshDashboard());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // CENTER
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        // STAT CARDS
        JPanel stats = new JPanel(new GridLayout(1, 2, 15, 15));
        stats.setOpaque(false);

        stats.add(makeCard("TOTAL ACCOUNTS", accountsLabel));
        stats.add(makeCard("TOTAL BANK BALANCE", balanceLabel));

        center.add(stats, BorderLayout.NORTH);

        // RECENT TRANSACTIONS
        JPanel transactionsPanel = new JPanel(new BorderLayout(8, 8));
        transactionsPanel.setOpaque(false);

        JLabel txTitle = new JLabel("Recent Transactions");
        txTitle.setFont(new Font("Arial", Font.BOLD, 20));
        txTitle.setForeground(NAVY);

        recentModel = new DefaultTableModel(
                new Object[]{"Transaction ID", "Account No", "Type", "Amount", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentTable = new JTable(recentModel);
        recentTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        recentTable.setRowHeight(30);
        recentTable.setFont(new Font("Arial", Font.PLAIN, 14));
        recentTable.setForeground(new Color(35, 35, 35));
        recentTable.setBackground(Color.WHITE);
        recentTable.setGridColor(new Color(220, 225, 230));
        recentTable.setSelectionBackground(new Color(210, 225, 245));
        recentTable.setSelectionForeground(Color.BLACK);

        // FORCE TABLE HEADER VISIBILITY
        JTableHeader tableHeader = recentTable.getTableHeader();
        tableHeader.setVisible(true);
        tableHeader.setOpaque(true);
        tableHeader.setPreferredSize(new Dimension(0, 38));
        tableHeader.setBackground(NAVY);
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tableHeader.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel label = new JLabel(
                        value == null ? "" : value.toString());

                label.setOpaque(true);
                label.setBackground(NAVY);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Arial", Font.BOLD, 14));
                label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                label.setHorizontalAlignment(SwingConstants.CENTER);

                return label;
            }
        };

        for (int i = 0; i < recentTable.getColumnCount(); i++) {
            recentTable.getColumnModel().getColumn(i)
                    .setHeaderRenderer(headerRenderer);
        }

        recentTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(220);

        JScrollPane tableScroll = new JScrollPane(recentTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(
                new Color(210, 220, 230)));
        tableScroll.setPreferredSize(new Dimension(900, 350));

        transactionsPanel.add(txTitle, BorderLayout.NORTH);
        transactionsPanel.add(tableScroll, BorderLayout.CENTER);

        center.add(transactionsPanel, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttons = new JPanel(new GridLayout(2, 4, 12, 12));
        buttons.setOpaque(false);

        addButton(buttons, "Create Account", this::createAccount);
        addButton(buttons, "Deposit Money", this::deposit);
        addButton(buttons, "Withdraw Money", this::withdraw);
        addButton(buttons, "Check Balance", this::checkBalance);
        addButton(buttons, "Search Account", this::searchAccount);
        addButton(buttons, "View All Accounts", this::viewAccounts);
        addButton(buttons, "Transfer Money", this::transfer);
        addButton(buttons, "Transaction History", this::history);

        root.add(buttons, BorderLayout.SOUTH);

        refreshDashboard();
    }

    // ================= DATABASE =================

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ================= UI HELPERS =================

    private JButton makeButton(String text) {
        JButton b = new JButton(text);

        // Force basic Swing button rendering
        b.setUI(new BasicButtonUI());

        b.setText(text);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(BLUE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 70, 125)),
                BorderFactory.createEmptyBorder(14, 10, 14, 10)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(180, 55));

        return b;
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton b = makeButton(text);
        b.addActionListener(e -> action.run());
        panel.add(b);
    }

    private JPanel makeCard(String text, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel(text);
        heading.setFont(new Font("Arial", Font.BOLD, 14));
        heading.setForeground(Color.GRAY);

        value.setFont(new Font("Arial", Font.BOLD, 27));
        value.setForeground(NAVY);

        p.add(heading, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);

        return p;
    }

    private String input(String message) {
        return JOptionPane.showInputDialog(this, message);
    }

    private Integer accountInput(String message) {
        String s = input(message);
        if (s == null) return null;

        try {
            int n = Integer.parseInt(s.trim());
            if (n <= 0) throw new NumberFormatException();
            return n;
        } catch (Exception e) {
            error("Please enter a valid account number.");
            return null;
        }
    }

    private BigDecimal amountInput(String message) {
        String s = input(message);
        if (s == null) return null;

        try {
            BigDecimal amount = new BigDecimal(s.trim());

            if (amount.scale() > 2 || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException();
            }

            return amount;
        } catch (Exception e) {
            error("Enter a positive amount with maximum 2 decimal places.");
            return null;
        }
    }

    private void success(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void sqlError(Exception e) {
        error(e.getMessage() == null ? e.toString() : e.getMessage());
    }

    // ================= DASHBOARD =================

    private void refreshDashboard() {
        try (Connection con = connect()) {

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT COUNT(*), COALESCE(SUM(balance),0) FROM accounts")) {

                if (rs.next()) {
                    accountsLabel.setText(String.valueOf(rs.getInt(1)));
                    balanceLabel.setText(money.format(rs.getBigDecimal(2)));
                }
            }

            recentModel.setRowCount(0);

            String sql = "SELECT transaction_id, account_no, transaction_type, " +
                    "amount, transaction_date FROM transactions " +
                    "ORDER BY transaction_id DESC LIMIT 10";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    recentModel.addRow(new Object[]{
                            rs.getInt("transaction_id"),
                            rs.getInt("account_no"),
                            rs.getString("transaction_type"),
                            money.format(rs.getBigDecimal("amount")),
                            rs.getTimestamp("transaction_date")
                    });
                }
            }

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= CREATE ACCOUNT =================

    private void createAccount() {
        String name = input("Customer Name:");
        if (name == null || name.trim().isEmpty()) return;

        String initialText = input("Initial Deposit (enter 0 if none):");
        if (initialText == null) return;

        try {
            BigDecimal initial = new BigDecimal(initialText.trim());

            if (initial.scale() > 2 || initial.signum() < 0) {
                error("Invalid initial deposit.");
                return;
            }

            try (Connection con = connect()) {
                con.setAutoCommit(false);

                try {
                    int newNo = 1001;

                    try (Statement st = con.createStatement();
                         ResultSet rs = st.executeQuery(
                                 "SELECT MAX(account_no) FROM accounts")) {

                        if (rs.next() && rs.getInt(1) >= 1001) {
                            newNo = rs.getInt(1) + 1;
                        }
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO accounts(account_no,name,balance) VALUES(?,?,?)")) {
                        ps.setInt(1, newNo);
                        ps.setString(2, name.trim());
                        ps.setBigDecimal(3, initial);
                        ps.executeUpdate();
                    }

                    if (initial.signum() > 0) {
                        addTx(con, newNo, "DEPOSIT", initial);
                    }

                    con.commit();
                    success("Account created!\nAccount Number: " + newNo);
                    refreshDashboard();

                } catch (SQLException ex) {
                    con.rollback();
                    throw ex;
                } finally {
                    con.setAutoCommit(true);
                }
            }

        } catch (Exception e) {
            sqlError(e);
        }
    }

    // ================= DEPOSIT =================

    private void deposit() {
        Integer no = accountInput("Account Number:");
        if (no == null) return;

        BigDecimal amount = amountInput("Deposit Amount (₹):");
        if (amount == null) return;

        try (Connection con = connect()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE accounts SET balance=balance+? WHERE account_no=?")) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, no);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        error("Account not found.");
                        return;
                    }
                }

                addTx(con, no, "DEPOSIT", amount);
                con.commit();
                success("Deposit successful.");
                refreshDashboard();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= WITHDRAW =================

    private void withdraw() {
        Integer no = accountInput("Account Number:");
        if (no == null) return;

        BigDecimal amount = amountInput("Withdrawal Amount (₹):");
        if (amount == null) return;

        try (Connection con = connect()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE accounts SET balance=balance-? " +
                                "WHERE account_no=? AND balance>=?")) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, no);
                    ps.setBigDecimal(3, amount);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        error("Account not found or insufficient balance.");
                        return;
                    }
                }

                addTx(con, no, "WITHDRAW", amount);
                con.commit();
                success("Withdrawal successful.");
                refreshDashboard();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= CHECK BALANCE =================

    private void checkBalance() {
        Integer no = accountInput("Account Number:");
        if (no == null) return;

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT name,balance FROM accounts WHERE account_no=?")) {

            ps.setInt(1, no);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    success("Name: " + rs.getString("name") +
                            "\nAccount Number: " + no +
                            "\nBalance: " + money.format(rs.getBigDecimal("balance")));
                } else {
                    error("Account not found.");
                }
            }

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= SEARCH ACCOUNT =================

    private void searchAccount() {
        Integer no = accountInput("Account Number to search:");
        if (no == null) return;

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT account_no,name,balance FROM accounts WHERE account_no=?")) {

            ps.setInt(1, no);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    success("Account Number: " + rs.getInt("account_no") +
                            "\nName: " + rs.getString("name") +
                            "\nBalance: " + money.format(rs.getBigDecimal("balance")));
                } else {
                    error("Account not found.");
                }
            }

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= VIEW ALL ACCOUNTS =================

    private void viewAccounts() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Account No.", "Name", "Balance"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        try (Connection con = connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT account_no,name,balance FROM accounts ORDER BY account_no")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("account_no"),
                        rs.getString("name"),
                        money.format(rs.getBigDecimal("balance"))
                });
            }

            showTable("All Accounts", model);

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= TRANSFER =================

    private void transfer() {
        Integer from = accountInput("Sender Account Number:");
        if (from == null) return;

        Integer to = accountInput("Receiver Account Number:");
        if (to == null) return;

        if (from.equals(to)) {
            error("Sender and receiver cannot be the same.");
            return;
        }

        BigDecimal amount = amountInput("Transfer Amount (₹):");
        if (amount == null) return;

        try (Connection con = connect()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE accounts SET balance=balance-? " +
                                "WHERE account_no=? AND balance>=?")) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, from);
                    ps.setBigDecimal(3, amount);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        error("Sender not found or insufficient balance.");
                        return;
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE accounts SET balance=balance+? WHERE account_no=?")) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, to);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        error("Receiver account not found.");
                        return;
                    }
                }

                addTx(con, from, "TRANSFER_OUT", amount);
                addTx(con, to, "TRANSFER_IN", amount);

                con.commit();
                success("Transfer successful.");
                refreshDashboard();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= TRANSACTION HISTORY =================

    private void history() {
        Integer no = accountInput("Account Number:");
        if (no == null) return;

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Transaction ID", "Account No.", "Type", "Amount", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT transaction_id,account_no,transaction_type,amount,transaction_date " +
                             "FROM transactions WHERE account_no=? " +
                             "ORDER BY transaction_id DESC")) {

            ps.setInt(1, no);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("transaction_id"),
                            rs.getInt("account_no"),
                            rs.getString("transaction_type"),
                            money.format(rs.getBigDecimal("amount")),
                            rs.getTimestamp("transaction_date")
                    });
                }
            }

            showTable("Transaction History", model);

        } catch (SQLException e) {
            sqlError(e);
        }
    }

    // ================= INSERT TRANSACTION =================

    private void addTx(Connection con, int no,
                      String type, BigDecimal amount) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO transactions(account_no,transaction_type,amount) VALUES(?,?,?)")) {

            ps.setInt(1, no);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.executeUpdate();
        }
    }

    // ================= TABLE DISPLAY =================

    private void showTable(String title, DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(220, 225, 230));

        JTableHeader header = table.getTableHeader();
        header.setVisible(true);
        header.setOpaque(true);
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {

                JLabel label = new JLabel(value == null ? "" : value.toString());
                label.setOpaque(true);
                label.setBackground(NAVY);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Arial", Font.BOLD, 14));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

                return label;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(renderer);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(850, 450));

        JOptionPane.showMessageDialog(
                this, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }
}
