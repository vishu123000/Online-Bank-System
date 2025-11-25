import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

public class BankSystemNoSQL extends JFrame {
    private static final String DATA_DIR = "bank_data";
    private static final String USERS_FILE = DATA_DIR + "/users.dat";
    private static final String ACCOUNTS_FILE = DATA_DIR + "/accounts.dat";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.dat";
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;
    private Account currentAccount;
    
    public BankSystemNoSQL() {
        setTitle("Online Banking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Initialize data directory
        new File(DATA_DIR).mkdirs();
        initializeDataFiles();
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Add panels
        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createRegisterPanel(), "REGISTER");
        mainPanel.add(createUserDashboardPanel(), "USER_DASHBOARD");
        mainPanel.add(createAdminDashboardPanel(), "ADMIN_DASHBOARD");
        
        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
        setVisible(true);
    }
    
    private void initializeDataFiles() {
        try {
            if (!new File(USERS_FILE).exists()) {
                new File(USERS_FILE).createNewFile();
                // Create default admin user
                User admin = new User(1, "Admin", "admin@bank.com", "12345", "ADMIN", "ACTIVE", "1234567890");
                saveUser(admin);
            }
            if (!new File(ACCOUNTS_FILE).exists()) {
                new File(ACCOUNTS_FILE).createNewFile();
            }
            if (!new File(TRANSACTIONS_FILE).exists()) {
                new File(TRANSACTIONS_FILE).createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Error initializing data files: " + e.getMessage());
        }
    }
    
    // ========== LOGIN PANEL ==========
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("Online Banking System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);
        
        JLabel emailLabel = new JLabel("Email:");
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(emailLabel, gbc);
        
        JTextField emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);
        
        JLabel passLabel = new JLabel("Password:");
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(passLabel, gbc);
        
        JPasswordField passField = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(passField, gbc);
        
        JButton loginBtn = new JButton("Login");
        loginBtn.setPreferredSize(new Dimension(100, 30));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        panel.add(loginBtn, gbc);
        
        JButton registerBtn = new JButton("Register");
        registerBtn.setPreferredSize(new Dimension(100, 30));
        gbc.gridx = 1;
        panel.add(registerBtn, gbc);
        
        JLabel msgLabel = new JLabel("");
        msgLabel.setForeground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(msgLabel, gbc);
        
        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword()).trim();
            
            if (email.isEmpty() || password.isEmpty()) {
                msgLabel.setText("Please fill all fields");
                return;
            }
            
            try {
                User u = findUserByEmail(email);
                if (u == null) {
                    msgLabel.setText("No such user");
                    return;
                }
                
                if (!verifyPassword(email, password)) {
                    msgLabel.setText("Invalid credentials");
                    return;
                }
                
                if ("FROZEN".equals(u.status)) {
                    msgLabel.setText("Account is frozen");
                    return;
                }
                
                currentUser = u;
                currentAccount = findAccountByUserId(u.userId);
                
                if ("ADMIN".equals(u.role)) {
                    cardLayout.show(mainPanel, "ADMIN_DASHBOARD");
                } else {
                    cardLayout.show(mainPanel, "USER_DASHBOARD");
                }
                
                emailField.setText("");
                passField.setText("");
                msgLabel.setText("");
                
            } catch (Exception ex) {
                msgLabel.setForeground(Color.RED);
                ex.printStackTrace();
                msgLabel.setText("Login Error: " + ex.getClass().getSimpleName());
            }
        });
        
        registerBtn.addActionListener(e -> {
            emailField.setText("");
            passField.setText("");
            msgLabel.setText("");
            cardLayout.show(mainPanel, "REGISTER");
        });
        
        return panel;
    }
    
    // ========== REGISTER PANEL ==========
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("Register New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);
        
        JLabel nameLabel = new JLabel("Full Name:");
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(nameLabel, gbc);
        JTextField nameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        JLabel emailLabel = new JLabel("Email:");
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(emailLabel, gbc);
        JTextField emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);
        
        JLabel phoneLabel = new JLabel("Phone:");
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(phoneLabel, gbc);
        JTextField phoneField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);
        
        JLabel passLabel = new JLabel("Password:");
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(passLabel, gbc);
        JPasswordField passField = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(passField, gbc);
        
        JButton registerBtn = new JButton("Register");
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(registerBtn, gbc);
        
        JButton backBtn = new JButton("Back");
        gbc.gridx = 1;
        panel.add(backBtn, gbc);
        
        JLabel msgLabel = new JLabel("");
        msgLabel.setForeground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panel.add(msgLabel, gbc);
        
        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = new String(passField.getPassword()).trim();
            
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                msgLabel.setText("Please fill all fields");
                return;
            }
            
            try {
                // Check if email exists
                if (findUserByEmail(email) != null) {
                    msgLabel.setText("Email already registered");
                    return;
                }
                
                // Create new user
                int userId = getNextUserId();
                String salt = generateSalt();
                String hashVal = hash(password, salt);
                User newUser = new User(userId, name, email, hashVal, "CUSTOMER", "ACTIVE", phone, salt);
                saveUser(newUser);
                
                // Create account
                int accId = getNextAccountId();
                Account newAccount = new Account(accId, userId, 0.0);
                saveAccount(newAccount);
                
                msgLabel.setForeground(Color.GREEN);
                msgLabel.setText("Registration successful! Please login.");
                nameField.setText("");
                emailField.setText("");
                phoneField.setText("");
                passField.setText("");
                
                Timer timer = new Timer(2000, ev -> cardLayout.show(mainPanel, "LOGIN"));
                timer.setRepeats(false);
                timer.start();
                
            } catch (Exception ex) {
                msgLabel.setForeground(Color.RED);
                ex.printStackTrace();
                msgLabel.setText("Error: " + ex.getMessage());
            }
        });
        
        backBtn.addActionListener(e -> {
            nameField.setText("");
            emailField.setText("");
            phoneField.setText("");
            passField.setText("");
            msgLabel.setText("");
            cardLayout.show(mainPanel, "LOGIN");
        });
        
        return panel;
    }
    
    // ========== USER DASHBOARD PANEL ==========
    private JPanel createUserDashboardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel welcomeLabel = new JLabel("");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);
        
        JLabel balanceLabel = new JLabel("");
        balanceLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 1;
        panel.add(balanceLabel, gbc);
        
        JButton viewBalanceBtn = new JButton("View Balance");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        panel.add(viewBalanceBtn, gbc);
        
        JButton depositBtn = new JButton("Deposit");
        gbc.gridx = 1;
        panel.add(depositBtn, gbc);
        
        JButton withdrawBtn = new JButton("Withdraw");
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(withdrawBtn, gbc);
        
        JButton transferBtn = new JButton("Transfer");
        gbc.gridx = 1;
        panel.add(transferBtn, gbc);
        
        JButton statementBtn = new JButton("Statement");
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(statementBtn, gbc);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(Color.RED);
        gbc.gridx = 1;
        panel.add(logoutBtn, gbc);
        
        viewBalanceBtn.addActionListener(e -> {
            try {
                Account acc = findAccountById(currentAccount.accId);
                if (acc != null) {
                    balanceLabel.setText("Account Balance: $" + String.format("%.2f", acc.balance));
                }
            } catch (Exception ex) {
                balanceLabel.setText("Error fetching balance");
            }
        });
        
        depositBtn.addActionListener(e -> showDepositDialog());
        withdrawBtn.addActionListener(e -> showWithdrawDialog());
        transferBtn.addActionListener(e -> showTransferDialog());
        statementBtn.addActionListener(e -> showStatementDialog());
        
        logoutBtn.addActionListener(e -> {
            currentUser = null;
            currentAccount = null;
            cardLayout.show(mainPanel, "LOGIN");
        });
        
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (currentUser != null) {
                    welcomeLabel.setText("Welcome, " + currentUser.name);
                }
            }
        });
        
        return panel;
    }
    
    // ========== ADMIN DASHBOARD PANEL ==========
    private JPanel createAdminDashboardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel welcomeLabel = new JLabel("");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);
        
        JButton viewUsersBtn = new JButton("View All Users");
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(viewUsersBtn, gbc);
        
        JButton freezeBtn = new JButton("Freeze User");
        gbc.gridx = 1;
        panel.add(freezeBtn, gbc);
        
        JButton unfreezeBtn = new JButton("Unfreeze User");
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(unfreezeBtn, gbc);
        
        JButton viewUserBtn = new JButton("View User Details");
        gbc.gridx = 1;
        panel.add(viewUserBtn, gbc);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(logoutBtn, gbc);
        
        viewUsersBtn.addActionListener(e -> showAllUsersDialog());
        freezeBtn.addActionListener(e -> showFreezeDialog());
        unfreezeBtn.addActionListener(e -> showUnfreezeDialog());
        viewUserBtn.addActionListener(e -> showViewUserDialog());
        
        logoutBtn.addActionListener(e -> {
            currentUser = null;
            currentAccount = null;
            cardLayout.show(mainPanel, "LOGIN");
        });
        
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (currentUser != null) {
                    welcomeLabel.setText("Admin Panel - Welcome, " + currentUser.name);
                }
            }
        });
        
        return panel;
    }
    
    // ========== DIALOGS ==========
    private void showDepositDialog() {
        JTextField amountField = new JTextField(10);
        JPanel panel = new JPanel();
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Deposit", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText());
                if (amount > 0) {
                    Account acc = findAccountById(currentAccount.accId);
                    acc.balance += amount;
                    updateAccount(acc);
                    addTransaction(currentAccount.accId, "DEPOSIT", amount, "Deposit", null);
                    JOptionPane.showMessageDialog(this, "Deposit successful! New balance: $" + String.format("%.2f", acc.balance));
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount");
            }
        }
    }
    
    private void showWithdrawDialog() {
        JTextField amountField = new JTextField(10);
        JPanel panel = new JPanel();
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Withdraw", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText());
                Account acc = findAccountById(currentAccount.accId);
                if (amount > 0 && acc.balance >= amount) {
                    acc.balance -= amount;
                    updateAccount(acc);
                    addTransaction(currentAccount.accId, "WITHDRAW", amount, "Withdraw", null);
                    JOptionPane.showMessageDialog(this, "Withdrawal successful! New balance: $" + String.format("%.2f", acc.balance));
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient funds or invalid amount");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount");
            }
        }
    }
    
    private void showTransferDialog() {
        JTextField toAccField = new JTextField(10);
        JTextField amountField = new JTextField(10);
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("To Account ID:"));
        panel.add(toAccField);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Transfer", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int toAccId = Integer.parseInt(toAccField.getText());
                double amount = Double.parseDouble(amountField.getText());
                
                Account fromAcc = findAccountById(currentAccount.accId);
                Account toAcc = findAccountById(toAccId);
                
                if (toAcc == null) {
                    JOptionPane.showMessageDialog(this, "Recipient account not found");
                    return;
                }
                
                if (amount > 0 && fromAcc.balance >= amount) {
                    fromAcc.balance -= amount;
                    toAcc.balance += amount;
                    updateAccount(fromAcc);
                    updateAccount(toAcc);
                    addTransaction(currentAccount.accId, "TRANSFER", amount, "Transfer to " + toAccId, toAccId);
                    addTransaction(toAccId, "DEPOSIT", amount, "Transfer from " + currentAccount.accId, currentAccount.accId);
                    JOptionPane.showMessageDialog(this, "Transfer successful! New balance: $" + String.format("%.2f", fromAcc.balance));
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient funds or invalid amount");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input");
            }
        }
    }
    
    private void showStatementDialog() {
        try {
            java.util.List<String> txs = getTransactions(currentAccount.accId);
            StringBuilder sb = new StringBuilder("Recent Transactions:\n\n");
            if (txs.isEmpty()) {
                sb.append("No transactions");
            } else {
                for (String tx : txs) {
                    sb.append(tx).append("\n");
                }
            }
            JTextArea textArea = new JTextArea(10, 40);
            textArea.setText(sb.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            JOptionPane.showMessageDialog(this, scrollPane, "Statement", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching statement");
        }
    }
    
    private void showAllUsersDialog() {
        try {
            java.util.List<User> users = getAllUsers();
            StringBuilder sb = new StringBuilder();
            for (User u : users) {
                sb.append("ID: ").append(u.userId).append(" | Name: ").append(u.name).append(" | Email: ").append(u.email).append(" | Status: ").append(u.status).append("\n");
            }
            JTextArea textArea = new JTextArea(10, 50);
            textArea.setText(sb.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            JOptionPane.showMessageDialog(this, scrollPane, "All Users", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching users");
        }
    }
    
    private void showFreezeDialog() {
        JTextField idField = new JTextField(10);
        JPanel panel = new JPanel();
        panel.add(new JLabel("User ID:"));
        panel.add(idField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Freeze User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText());
                User u = findUserById(id);
                if (u != null) {
                    u.status = "FROZEN";
                    updateUser(u);
                    JOptionPane.showMessageDialog(this, "User frozen!");
                } else {
                    JOptionPane.showMessageDialog(this, "User not found");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error");
            }
        }
    }
    
    private void showUnfreezeDialog() {
        JTextField idField = new JTextField(10);
        JPanel panel = new JPanel();
        panel.add(new JLabel("User ID:"));
        panel.add(idField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Unfreeze User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText());
                User u = findUserById(id);
                if (u != null) {
                    u.status = "ACTIVE";
                    updateUser(u);
                    JOptionPane.showMessageDialog(this, "User unfrozen!");
                } else {
                    JOptionPane.showMessageDialog(this, "User not found");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error");
            }
        }
    }
    
    private void showViewUserDialog() {
        JTextField idField = new JTextField(10);
        JPanel panel = new JPanel();
        panel.add(new JLabel("User ID:"));
        panel.add(idField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "View User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText());
                User u = findUserById(id);
                if (u != null) {
                    String info = "ID: " + u.userId + "\nName: " + u.name + "\nEmail: " + u.email + 
                                  "\nPhone: " + u.phone + "\nRole: " + u.role + "\nStatus: " + u.status;
                    JOptionPane.showMessageDialog(this, info, "User Details", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "User not found");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error");
            }
        }
    }
    
    // ========== DATA MODEL CLASSES ==========
    static class User {
        int userId;
        String name, email, passwordHash, role, status, phone, salt;
        
        User(int userId, String name, String email, String passwordHash, String role, String status, String phone) {
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.passwordHash = passwordHash;
            this.role = role;
            this.status = status;
            this.phone = phone;
            this.salt = "";
        }
        
        User(int userId, String name, String email, String passwordHash, String role, String status, String phone, String salt) {
            this(userId, name, email, passwordHash, role, status, phone);
            this.salt = salt;
        }
        
        @Override
        public String toString() {
            return userId + "|" + name + "|" + email + "|" + passwordHash + "|" + role + "|" + status + "|" + phone + "|" + salt;
        }
    }

    static class Account {
        int accId, userId;
        double balance;
        
        Account(int accId, int userId, double balance) {
            this.accId = accId;
            this.userId = userId;
            this.balance = balance;
        }
        
        @Override
        public String toString() {
            return accId + "|" + userId + "|" + balance;
        }
    }
    
    static class Transaction {
        int txId, accId;
        String txType, description;
        double amount;
        String txTime;
        Integer targetAccId;
        
        Transaction(int txId, int accId, String txType, double amount, String txTime, String description, Integer targetAccId) {
            this.txId = txId;
            this.accId = accId;
            this.txType = txType;
            this.amount = amount;
            this.txTime = txTime;
            this.description = description;
            this.targetAccId = targetAccId;
        }
        
        @Override
        public String toString() {
            return txId + "|" + accId + "|" + txType + "|" + amount + "|" + txTime + "|" + description + "|" + (targetAccId == null ? "" : targetAccId);
        }
    }
    
    // ========== FILE OPERATIONS ==========
    static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update((salt + password).getBytes(StandardCharsets.UTF_8));
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte x : digest) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    static String generateSalt() {
        SecureRandom sr = new SecureRandom();
        byte[] salt = new byte[16];
        sr.nextBytes(salt);
        StringBuilder sb = new StringBuilder();
        for (byte x : salt) sb.append(String.format("%02x", x));
        return sb.toString();
    }
    
    private void saveUser(User user) throws IOException {
        java.util.List<User> users = getAllUsers();
        users.removeIf(u -> u.userId == user.userId);
        users.add(user);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users) {
                writer.println(u.toString());
            }
        }
    }
    
    private void updateUser(User user) throws IOException {
        saveUser(user);
    }
    
    private User findUserByEmail(String email) throws IOException {
        java.util.List<User> users = getAllUsers();
        for (User u : users) {
            if (u.email.equals(email)) return u;
        }
        return null;
    }
    
    private User findUserById(int id) throws IOException {
        java.util.List<User> users = getAllUsers();
        for (User u : users) {
            if (u.userId == id) return u;
        }
        return null;
    }
    
    private java.util.List<User> getAllUsers() throws IOException {
        java.util.List<User> users = new ArrayList<>();
        if (!new File(USERS_FILE).exists()) return users;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                String[] parts = line.split("\\|");
                if (parts.length >= 8) {
                    users.add(new User(
                        Integer.parseInt(parts[0]), parts[1], parts[2], parts[3], 
                        parts[4], parts[5], parts[6], parts[7]
                    ));
                }
            }
        }
        return users;
    }
    
    private boolean verifyPassword(String email, String plainPassword) throws IOException {
        User u = findUserByEmail(email);
        if (u == null) return false;
        return u.passwordHash.equals(hash(plainPassword, u.salt));
    }
    
    private int getNextUserId() throws IOException {
        java.util.List<User> users = getAllUsers();
        int maxId = 0;
        for (User u : users) {
            if (u.userId > maxId) maxId = u.userId;
        }
        return maxId + 1;
    }
    
    private void saveAccount(Account account) throws IOException {
        java.util.List<Account> accounts = getAllAccounts();
        accounts.removeIf(a -> a.accId == account.accId);
        accounts.add(account);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(ACCOUNTS_FILE))) {
            for (Account a : accounts) {
                writer.println(a.toString());
            }
        }
    }
    
    private void updateAccount(Account account) throws IOException {
        saveAccount(account);
    }
    
    private Account findAccountById(int id) throws IOException {
        java.util.List<Account> accounts = getAllAccounts();
        for (Account a : accounts) {
            if (a.accId == id) return a;
        }
        return null;
    }
    
    private Account findAccountByUserId(int userId) throws IOException {
        java.util.List<Account> accounts = getAllAccounts();
        for (Account a : accounts) {
            if (a.userId == userId) return a;
        }
        return null;
    }
    
    private java.util.List<Account> getAllAccounts() throws IOException {
        java.util.List<Account> accounts = new ArrayList<>();
        if (!new File(ACCOUNTS_FILE).exists()) return accounts;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(ACCOUNTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    accounts.add(new Account(
                        Integer.parseInt(parts[0]), 
                        Integer.parseInt(parts[1]), 
                        Double.parseDouble(parts[2])
                    ));
                }
            }
        }
        return accounts;
    }
    
    private int getNextAccountId() throws IOException {
        java.util.List<Account> accounts = getAllAccounts();
        int maxId = 0;
        for (Account a : accounts) {
            if (a.accId > maxId) maxId = a.accId;
        }
        return maxId + 1;
    }
    
    private void addTransaction(int accId, String type, double amount, String desc, Integer targetAccId) throws IOException {
        java.util.List<Transaction> transactions = getTransactionsList();
        int txId = transactions.isEmpty() ? 1 : transactions.get(transactions.size() - 1).txId + 1;
        String txTime = new java.util.Date().toString();
        transactions.add(new Transaction(txId, accId, type, amount, txTime, desc, targetAccId));
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (Transaction tx : transactions) {
                writer.println(tx.toString());
            }
        }
    }
    
    private java.util.List<String> getTransactions(int accId) throws IOException {
        java.util.List<String> result = new ArrayList<>();
        java.util.List<Transaction> transactions = getTransactionsList();
        
        int count = 0;
        for (int i = transactions.size() - 1; i >= 0 && count < 10; i--) {
            Transaction tx = transactions.get(i);
            if (tx.accId == accId) {
                result.add(tx.txTime + " | " + tx.txType + " | $" + String.format("%.2f", tx.amount) + " | " + tx.description);
                count++;
            }
        }
        return result;
    }
    
    private java.util.List<Transaction> getTransactionsList() throws IOException {
        java.util.List<Transaction> transactions = new ArrayList<>();
        if (!new File(TRANSACTIONS_FILE).exists()) return transactions;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(TRANSACTIONS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    Integer targetId = parts[6].isEmpty() ? null : Integer.parseInt(parts[6]);
                    transactions.add(new Transaction(
                        Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1]),
                        parts[2],
                        Double.parseDouble(parts[3]),
                        parts[4],
                        parts[5],
                        targetId
                    ));
                }
            }
        }
        return transactions;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankSystemNoSQL());
    }
}
