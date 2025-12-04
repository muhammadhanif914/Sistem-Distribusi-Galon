import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
// Utility
import java.util.Objects;

public class MainGUI extends JFrame {
    private AuthService authService;
    private BarangService barangService;
    private PesananService pesananService;
    private String currentUser;
    private String currentRole;
    private PricingStrategy pricingStrategy;

    // Professional theme
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);
    private static final Color SECONDARY_COLOR = new Color(99, 102, 241);
    private static final Color PAGE_BG = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(226, 232, 240);

    public MainGUI() {
        initializeServices();
        setupMainWindow();
        showLoginDialog();
    }

    private void initializeServices() {
        barangService = BarangService.getInstance();
        authService = new AuthService();
        pesananService = new PesananService(barangService);
        // Initialize default pricing strategy
        pricingStrategy = new DefaultPricingStrategy();
    }

    private void setupMainWindow() {
        setTitle("Sistem Distribusi Galon");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setLocationRelativeTo(null);

        // Lightweight professional defaults
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Set modern font globally (Segoe UI on Windows)
        setUIFont(new Font("Segoe UI", Font.PLAIN, 13));
        getContentPane().setBackground(PAGE_BG);
    }

    // Apply a default font across Swing components
    private void setUIFont(Font f) {
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object val = UIManager.get(key);
            if (val instanceof javax.swing.plaf.FontUIResource) {
                UIManager.put(key, new javax.swing.plaf.FontUIResource(f));
            }
        }
    }

    private void showLoginDialog() {
        JDialog loginDialog = new JDialog(this, "Login - Sistem Distribusi Galon", true);
        loginDialog.setSize(400, 300);
        loginDialog.setLocationRelativeTo(this);
        loginDialog.setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setPreferredSize(new Dimension(400, 80));
        JLabel titleLabel = new JLabel("🏢 SISTEM DISTRIBUSI GALON", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);

        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(20);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(usernameLabel, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(passwordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loginButton = new JButton("🔐 Login");
        JButton registerButton = new JButton("📝 Register");
        JButton exitButton = new JButton("❌ Exit");

        loginButton.setPreferredSize(new Dimension(100, 35));
        registerButton.setPreferredSize(new Dimension(100, 35));
        exitButton.setPreferredSize(new Dimension(100, 35));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);

        loginDialog.add(headerPanel, BorderLayout.NORTH);
        loginDialog.add(formPanel, BorderLayout.CENTER);
        loginDialog.add(buttonPanel, BorderLayout.SOUTH);

        // Event handlers
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(loginDialog, "Username dan password harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = authService.login(username, password);
            if (user != null) {
                currentUser = username;
                currentRole = user.getRole();
                loginDialog.dispose();
                showMainInterface();
            } else {
                JOptionPane.showMessageDialog(loginDialog, "Username atau password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        });

        registerButton.addActionListener(e -> showRegisterDialog(loginDialog));
        
        exitButton.addActionListener(e -> {
            loginDialog.dispose();
            System.exit(0);
        });

        // Enter key support
        ActionListener loginAction = e -> loginButton.doClick();
        usernameField.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);

        loginDialog.setVisible(true);
    }

    private void showRegisterDialog(JDialog parent) {
        JDialog registerDialog = new JDialog(parent, "Register Akun Baru", true);
        registerDialog.setSize(450, 350);
        registerDialog.setLocationRelativeTo(parent);
        registerDialog.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(46, 204, 113));
        headerPanel.setPreferredSize(new Dimension(450, 60));
        JLabel titleLabel = new JLabel("📝 DAFTAR AKUN BARU", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);

        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"toko", "sales"});

        // Add form components
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(confirmPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(roleCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton registerButton = new JButton("✅ Daftar");
        JButton cancelButton = new JButton("❌ Batal");
        
        registerButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(registerDialog, "Username dan password harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(registerDialog, "Password dan konfirmasi password tidak cocok!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authService.register(username, password, role)) {
                JOptionPane.showMessageDialog(registerDialog, "Registrasi berhasil! Silakan login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                registerDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(registerDialog, "Username sudah terdaftar!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> registerDialog.dispose());

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        registerDialog.add(headerPanel, BorderLayout.NORTH);
        registerDialog.add(formPanel, BorderLayout.CENTER);
        registerDialog.add(buttonPanel, BorderLayout.SOUTH);
        registerDialog.setVisible(true);
    }

    private void showMainInterface() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main content based on role
        JPanel mainPanel = createMainPanel();
        add(mainPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);

        revalidate();
        repaint();
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, getWidth(), 0, SECONDARY_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        headerPanel.setPreferredSize(new Dimension(1000, 88));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("🏢 SISTEM DISTRIBUSI GALON");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("👤 " + currentUser.toUpperCase() + " (" + currentRole.toUpperCase() + ")");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(new Color(255, 255, 255, 230));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(239, 68, 68));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        logoutButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin logout?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                currentUser = null;
                currentRole = null;
                getContentPane().removeAll();
                showLoginDialog();
            }
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.CENTER);
        headerPanel.add(logoutButton, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        mainPanel.setBackground(PAGE_BG);

        // Use Factory pattern to decide which panel to show
        JPanel rolePanel = PanelFactory.createForRole(currentRole, this);
        if (rolePanel == null) {
            // Fallback to existing behavior if factory returns null
            if ("distributor".equals(currentRole)) {
                rolePanel = createDistributorPanel();
            } else {
                rolePanel = createCustomerPanel();
            }
        }
        mainPanel.add(rolePanel, BorderLayout.CENTER);

        return mainPanel;
    }

    public JPanel createDistributorPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 18, 18));
        panel.setOpaque(false);
        
        // Create menu buttons
        JButton[] buttons = {
            createMenuButton("📥 Terima Barang\ndari Pabrik", "Tambah stok baru dari pabrik", e -> showTerimaBarangDialog()),
            createMenuButton("🔄 Terima Barang\nBekas/Pecah", "Terima barang dari toko/sales", e -> showTerimaBarangBekasDialog()),
            createMenuButton("📦 Kelola Stok\nGudang", "Lihat dan kelola stok", e -> showStokGudangDialog()),
            createMenuButton("⚡ Proses Pesanan\nToko/Sales", "Proses pesanan masuk", e -> showProsesPesananDialog()),
            createMenuButton("🚛 Kirim Barang\nke Pabrik", "Kirim barang bekas/pecah", e -> showKirimBarangDialog()),
            createMenuButton("📋 Lihat Semua\nPesanan", "Monitor semua pesanan", e -> showSemuaPesananDialog()),
            createMenuButton("📊 Generate\nLaporan", "Buat laporan distribusi", e -> showLaporanDialog()),
            createMenuButton("❌ Exit", "Keluar dari sistem", e -> System.exit(0))
        };

        for (JButton button : buttons) {
            panel.add(button);
        }

        return panel;
    }

    public JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 15, 15));
        
        JButton[] buttons = {
            createMenuButton("🛒 Pesan Barang\ndari Distributor", "Buat pesanan baru", e -> showPesanBarangDialog()),
            createMenuButton("📋 Cek Status\nPesanan Saya", "Lihat status pesanan", e -> showStatusPesananDialog()),
            createMenuButton("💰 Bayar\nTransaksi", "Bayar pesanan yang diproses", e -> showBayarTransaksiDialog()),
            createMenuButton("♻️ Serahkan Barang\nBekas/Pecah", "Serahkan barang ke distributor", e -> showSerahBarangDialog()),
            createMenuButton("📖 Lihat Katalog\nBarang", "Lihat barang tersedia", e -> showKatalogBarangDialog()),
            createMenuButton("❌ Exit", "Keluar dari sistem", e -> System.exit(0))
        };

        for (JButton button : buttons) {
            panel.add(button);
        }

        return panel;
    }

    private JButton createMenuButton(String text, String tooltip, ActionListener action) {
        JButton button = new JButton("<html><center>" + text.replace("\n", "<br>") + "</center></html>");
        button.setPreferredSize(new Dimension(160, 90));
        button.setToolTipText(tooltip);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(CARD_BG);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(248, 250, 252));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(CARD_BG);
            }
        });

        return button;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(71, 85, 105), getWidth(), 0, new Color(51, 65, 85));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        footerPanel.setPreferredSize(new Dimension(1000, 56));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JLabel left = new JLabel("© 2025 Sistem Distribusi Galon");
        left.setForeground(new Color(203, 213, 225));
        left.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel center = new JLabel("Professional UI • Java Swing", JLabel.CENTER);
        center.setForeground(new Color(148, 163, 184));
        center.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JLabel right = new JLabel("Build: Stable");
        right.setForeground(new Color(148, 163, 184));
        right.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        footerPanel.add(left, BorderLayout.WEST);
        footerPanel.add(center, BorderLayout.CENTER);
        footerPanel.add(right, BorderLayout.EAST);
        return footerPanel;
    }

    // Dialog methods for different functionalities
    private void showTerimaBarangDialog() {
        DialogHelper.showTerimaBarangDialog(this, barangService);
    }

    private void showTerimaBarangBekasDialog() {
        showTerimaBarangBekasCustomDialog();
    }

    private void showStokGudangDialog() {
        String summary = buildBekasTutupSummary();
        JOptionPane.showMessageDialog(this, summary, "Ringkasan Stok Bekas/Tutup", JOptionPane.INFORMATION_MESSAGE);
        DialogHelper.showStokGudangDialog(this, barangService);
    }

    private void showProsesPesananDialog() {
        DialogHelper.showProsesPesananDialog(this, pesananService, barangService);
    }

    private void showKirimBarangDialog() {
        showKirimBarangCustomDialog();
    }

    private void showSemuaPesananDialog() {
        showSemuaPesananCustomDialog();
    }

    private void showLaporanDialog() {
        showLaporanCustomDialog();
    }

    private void showPesanBarangDialog() {
        DialogHelper.showPesanBarangDialog(this, currentUser, barangService, pesananService);
    }

    private void showStatusPesananDialog() {
        DialogHelper.showStatusPesananDialog(this, currentUser, pesananService, barangService);
    }

    private void showBayarTransaksiDialog() {
        showBayarTransaksiCustomDialog();
    }

    private void showSerahBarangDialog() {
        showSerahBarangCustomDialog();
    }

    private void showKatalogBarangDialog() {
        showKatalogBarangCustomDialog();
    }
    
    // Additional custom dialog implementations
    private void showTerimaBarangBekasCustomDialog() {
        try {
            // Pilih jenis barang bekas yang diterima
            Object[] jenisOptions = {"Galon bekas", "Tutup bekas", "Batal"};
            int jenisChoice = JOptionPane.showOptionDialog(this, "Pilih jenis barang bekas yang diterima:", "Terima Barang Bekas",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, jenisOptions, jenisOptions[0]);
            if (jenisChoice == 2 || jenisChoice == JOptionPane.CLOSED_OPTION) return;

            boolean galon = (jenisChoice == 0);
            String jenis = galon ? "Galon" : "Tutup";
            String jenisLabel = galon ? "galon bekas" : "tutup bekas";

            // Input jumlah
            String qtyStr = JOptionPane.showInputDialog(this, "Jumlah " + jenisLabel + " yang diterima:");
            if (qtyStr == null || qtyStr.trim().isEmpty()) return;
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update stok untuk semua barang dengan jenis yang dipilih
            ArrayList<Barang> allBarang = barangService.getAllBarang();
            int totalUpdated = 0;
            for (Barang b : allBarang) {
                if (b.getJenis() != null && b.getJenis().equalsIgnoreCase(jenis)) {
                    if (galon) {
                        barangService.updateStok(b.getId(), 0, qty, 0);
                    } else {
                        barangService.updateStok(b.getId(), 0, 0, qty);
                    }
                    totalUpdated++;
                }
            }

            if (totalUpdated > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("✅ Penerimaan berhasil! %d unit %s telah diterima.", qty, jenisLabel),
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Tidak ada barang dengan jenis '" + jenis + "'.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Input harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showKirimBarangCustomDialog() {
        String globalSummary = buildBekasTutupSummary();
        JOptionPane.showMessageDialog(this, globalSummary, "Ringkasan Stok Bekas/Tutup", JOptionPane.INFORMATION_MESSAGE);
        
        try {
            // Pilih jenis barang bekas yang akan dikirim
            Object[] jenisOptions = {"Galon bekas", "Tutup bekas", "Batal"};
            int jenisChoice = JOptionPane.showOptionDialog(this, "Pilih jenis yang akan dikirim ke pabrik:", "Kirim ke Pabrik",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, jenisOptions, jenisOptions[0]);
            if (jenisChoice == 2 || jenisChoice == JOptionPane.CLOSED_OPTION) return;

            boolean galon = (jenisChoice == 0);
            String jenis = galon ? "Galon" : "Tutup";
            String jenisLabel = galon ? "galon bekas" : "tutup bekas";

            // Hitung total stok bekas untuk jenis yang dipilih
            ArrayList<Barang> allBarang = barangService.getAllBarang();
            int totalAvailable = 0;
            for (Barang b : allBarang) {
                if (b.getJenis() != null && b.getJenis().equalsIgnoreCase(jenis)) {
                    totalAvailable += galon ? b.getStokBekas() : b.getStokPecah();
                }
            }

            if (totalAvailable <= 0) {
                JOptionPane.showMessageDialog(this, "❌ Tidak ada " + jenisLabel + " untuk dikirim!", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String qtyStr = JOptionPane.showInputDialog(this, "Masukkan jumlah " + jenisLabel + " untuk dikirim (tersedia: " + totalAvailable + "):");
            if (qtyStr == null || qtyStr.trim().isEmpty()) return;

            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (qty > totalAvailable) {
                JOptionPane.showMessageDialog(this, "Jumlah melebihi ketersediaan!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Kurangi stok secara proporsional dari semua barang dengan jenis tersebut
            int remaining = qty;
            for (Barang b : allBarang) {
                if (b.getJenis() != null && b.getJenis().equalsIgnoreCase(jenis) && remaining > 0) {
                    int stokBarang = galon ? b.getStokBekas() : b.getStokPecah();
                    if (stokBarang > 0) {
                        int toDeduct = Math.min(stokBarang, remaining);
                        if (galon) {
                            barangService.updateStok(b.getId(), 0, -toDeduct, 0);
                        } else {
                            barangService.updateStok(b.getId(), 0, 0, -toDeduct);
                        }
                        remaining -= toDeduct;
                    }
                }
            }

            JOptionPane.showMessageDialog(this, String.format("✅ %d unit %s berhasil dikirim ke pabrik!", qty, jenisLabel),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Input harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String buildBekasTutupSummary() {
        int totalGalonBekas = 0;
        int totalTutupBekas = 0; // mapped to stokPecah
        ArrayList<Barang> list = barangService.getAllBarang();
        for (Barang b : list) {
            totalGalonBekas += Math.max(0, b.getStokBekas());
            totalTutupBekas += Math.max(0, b.getStokPecah());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== Ringkasan Stok Bekas ===\n\n");
        sb.append(String.format("Galon bekas: %d unit\n", totalGalonBekas));
        sb.append(String.format("Tutup bekas: %d unit\n", totalTutupBekas));
        sb.append("\nTip: Gunakan 'Kirim ke Pabrik' untuk mengurangi stok bekas sesuai jenis.");
        return sb.toString();
    }
    
    private void showSemuaPesananCustomDialog() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SEMUA PESANAN ===\n\n");
        
        ArrayList<Pesanan> listPesanan = pesananService.getAllPesanan();
        if (listPesanan.isEmpty()) {
            sb.append("Belum ada pesanan.");
        } else {
            for (Pesanan p : listPesanan) {
                Barang b = barangService.cariBarang(p.getBarangId());
                String namaBarang = (b != null) ? b.getNama() : "ID " + p.getBarangId();
                
                sb.append(String.format("ID: %d | Barang: %s | Jumlah: %d\n", p.getId(), namaBarang, p.getJumlah()));
                sb.append(String.format("Pemesan: %s | Status: %s\n", p.getPemesan(), p.getStatus()));
                sb.append(String.format("Waktu: %s\n", p.getWaktu().toString().replace("T", " ").substring(0, 19)));
                sb.append("-------------------\n");
            }
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Semua Pesanan", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showLaporanCustomDialog() {
        try {
            // Create ReportService instance and generate report
            ReportService reportService = new ReportService();
            
            // Generate report without observer registration (simplified)
            String reportContent = reportService.generateReport(barangService, pesananService);

            // Decorate report with a summary section
            ReportDecorator decorated = new SummaryReportDecorator(barangService, pesananService);
            reportContent = decorated.decorate(reportContent);
            
            JTextArea textArea = new JTextArea(reportContent);
            textArea.setEditable(false);
            textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 500));
            
            JOptionPane.showMessageDialog(this, scrollPane, "Laporan Distribusi", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showBayarTransaksiCustomDialog() {
        String input = JOptionPane.showInputDialog(this, "Masukkan ID pesanan yang akan dibayar:");
        if (input != null && !input.trim().isEmpty()) {
            try {
                int idPesanan = Integer.parseInt(input.trim());
                Pesanan p = pesananService.cariPesanan(idPesanan);
                
                if (p == null) {
                    JOptionPane.showMessageDialog(this, "❌ Pesanan tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (!p.getPemesan().equals(currentUser)) {
                    JOptionPane.showMessageDialog(this, "❌ Anda tidak berhak membayar pesanan ini!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Barang b = barangService.cariBarang(p.getBarangId());
                if (b != null) {
                    // Use Strategy pattern to calculate total payment
                    double totalBayar = pricingStrategy.calculateTotal(b.getHarga(), p.getJumlah(), Objects.toString(currentRole, ""));
                    
                    int confirm = JOptionPane.showConfirmDialog(this, 
                        String.format("Konfirmasi Pembayaran:\n\nPesanan ID: %d\nBarang: %s\nJumlah: %d unit\nTotal: Rp %.0f\n\nLanjutkan pembayaran?", 
                            p.getId(), b.getNama(), p.getJumlah(), totalBayar),
                        "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION);
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        boolean success = pesananService.bayarPesanan(idPesanan);
                        if (success) {
                            JOptionPane.showMessageDialog(this, "✅ Pembayaran berhasil!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID pesanan harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showSerahBarangCustomDialog() {
        try {
            Object[] jenisOptions = {"Galon bekas", "Tutup bekas", "Batal"};
            int jenisChoice = JOptionPane.showOptionDialog(this, "Pilih jenis yang diserahkan:", "Serah Barang Bekas",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, jenisOptions, jenisOptions[0]);
            if (jenisChoice == 2 || jenisChoice == JOptionPane.CLOSED_OPTION) return;

            boolean galon = (jenisChoice == 0);
            String jenis = galon ? "Galon" : "Tutup";
            String jenisLabel = galon ? "galon bekas" : "tutup bekas";

            String qtyStr = JOptionPane.showInputDialog(this, "Jumlah " + jenisLabel + ":");
            if (qtyStr == null || qtyStr.trim().isEmpty()) return;
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update stok untuk semua barang dengan jenis yang dipilih
            ArrayList<Barang> allBarang = barangService.getAllBarang();
            int totalUpdated = 0;
            for (Barang b : allBarang) {
                if (b.getJenis() != null && b.getJenis().equalsIgnoreCase(jenis)) {
                    if (galon) {
                        barangService.updateStok(b.getId(), 0, qty, 0);
                    } else {
                        barangService.updateStok(b.getId(), 0, 0, qty);
                    }
                    totalUpdated++;
                }
            }

            if (totalUpdated > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("✅ Penyerahan berhasil! %d unit %s diterima.\n♻️ Terima kasih!", qty, jenisLabel),
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Tidak ada barang dengan jenis '" + jenis + "'.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Input harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showKatalogBarangCustomDialog() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== KATALOG BARANG TERSEDIA ===\n\n");
        
        ArrayList<Barang> listBarang = barangService.getAllBarang();
        if (listBarang.isEmpty()) {
            sb.append("Belum ada barang tersedia.");
        } else {
            for (Barang b : listBarang) {
                if (b.getStokBaru() > 0) {
                    sb.append(String.format("ID: %d | %s (%s)\n", b.getId(), b.getNama(), b.getJenis()));
                    sb.append(String.format("Stok: %d unit | Harga: Rp %.0f/unit\n", b.getStokBaru(), b.getHarga()));
                    sb.append("-------------------\n");
                }
            }
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Katalog Barang", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainGUI();
        });
    }
}