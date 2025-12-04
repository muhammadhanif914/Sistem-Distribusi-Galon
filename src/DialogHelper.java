import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class DialogHelper {
    
    // Dialog untuk menambah barang baru dari pabrik (Distributor)
    public static void showTerimaBarangDialog(Component parent, BarangService barangService) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Terima Barang dari Pabrik", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        // Seed default Tutup items so the table has initial content if missing
        barangService.seedDefaultTutupIfMissing();

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setPreferredSize(new Dimension(450, 60));
        JLabel titleLabel = new JLabel("📥 TERIMA BARANG DARI PABRIK", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);

        JTextField namaField = new JTextField(20);
        JComboBox<String> jenisCombo = new JComboBox<>(new String[]{"Galon", "Tutup"});
        JTextField jumlahField = new JTextField(20);
        JTextField hargaField = new JTextField(20);

        // Add components
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Nama Barang:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(namaField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Jenis:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(jenisCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Jumlah:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(jumlahField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Harga/unit:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(hargaField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton simpanButton = new JButton("✅ Simpan");
        JButton batalButton = new JButton("❌ Batal");

        simpanButton.addActionListener(e -> {
            try {
                String nama = namaField.getText().trim();
                String jenis = (String) jenisCombo.getSelectedItem();
                int jumlah = Integer.parseInt(jumlahField.getText().trim());
                double harga = Double.parseDouble(hargaField.getText().trim());

                if (nama.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Nama barang harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (jumlah <= 0 || harga <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Jumlah dan harga harus lebih dari 0!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Barang barang = barangService.tambahBarang(nama, jenis, jumlah, harga);
                JOptionPane.showMessageDialog(dialog, 
                    "✅ Barang berhasil ditambahkan!\n" +
                    "ID: " + barang.getId() + "\n" +
                    "Nama: " + barang.getNama() + "\n" +
                    "Jumlah: " + jumlah + " unit", 
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Jumlah dan harga harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        batalButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(simpanButton);
        buttonPanel.add(batalButton);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // Dialog untuk melihat dan mengelola stok gudang
    public static void showStokGudangDialog(Component parent, BarangService barangService) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Kelola Stok Gudang", true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(155, 89, 182));
        headerPanel.setPreferredSize(new Dimension(700, 60));
        JLabel titleLabel = new JLabel("📦 KELOLA STOK GUDANG", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Table panel (compact view like spec)
        String[] columnNames = {"No", "Jenis Galon / Tutup", "Isi per Karung", "Harga per Karung", "Stok Baru"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Populate table and keep reference list to resolve selections
        final ArrayList<Barang>[] currentRows = new ArrayList[]{ refreshStokTableCompact(tableModel, barangService) };

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("🔄 Refresh");
        JButton updateHargaButton = new JButton("💰 Update Harga (per pcs)");
        JButton closeButton = new JButton("❌ Tutup");

        refreshButton.addActionListener(e -> currentRows[0] = refreshStokTableCompact(tableModel, barangService));
        
        updateHargaButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Pilih barang yang akan diupdate harganya!", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            Barang barang = currentRows[0].get(selectedRow);
            int id = barang.getId();
            String nama = barang.getNama();
            double hargaPerPcsSekarang = barang.getHarga();

            String input = JOptionPane.showInputDialog(dialog,
                    "Update harga per pcs untuk " + nama +
                            "\nHarga sekarang: Rp " + String.format("%.0f", hargaPerPcsSekarang) +
                            "\n\nHarga baru per pcs:",
                    String.format("%.0f", hargaPerPcsSekarang));

            if (input != null && !input.trim().isEmpty()) {
                try {
                    double hargaBaru = Double.parseDouble(input.trim());
                    if (hargaBaru <= 0) {
                        JOptionPane.showMessageDialog(dialog, "Harga harus lebih dari 0!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    boolean ok = barangService.updateHarga(id, hargaBaru);
                    if (ok) {
                        currentRows[0] = refreshStokTableCompact(tableModel, barangService);
                        JOptionPane.showMessageDialog(dialog, "✅ Harga berhasil diupdate.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "❌ Barang tidak ditemukan.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Harga harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        closeButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(updateHargaButton);
        buttonPanel.add(closeButton);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // Compact stock table population (No, Jenis, Isi per Karung, Harga per Karung, Stok Baru)
    private static ArrayList<Barang> refreshStokTableCompact(DefaultTableModel tableModel, BarangService barangService) {
        tableModel.setRowCount(0);
        ArrayList<Barang> listBarang = barangService.getAllBarang();
        ArrayList<Barang> displayed = new ArrayList<>();
        int no = 1;
        final int PACK_TUTUP = 1000;

        for (Barang barang : listBarang) {
            String jenis = barang.getJenis() != null ? barang.getJenis() : "";
            if (!jenis.equalsIgnoreCase("Galon") && !jenis.equalsIgnoreCase("Tutup")) continue;

            boolean isTutup = jenis.equalsIgnoreCase("Tutup");
            int packSize = isTutup ? PACK_TUTUP : 1;
            String isiPerKarung = isTutup ? "1.000 pcs" : "1 pcs";
            double hargaPerKarung = barang.getHarga() * packSize;
            String hargaLabel = "Rp " + String.format("%,.0f", hargaPerKarung).replace(',', '.');
            String stokLabel = isTutup
                    ? (barang.getStokBaru() / PACK_TUTUP) + " karung"
                    : barang.getStokBaru() + " unit";

            Object[] row = {
                    no++,
                    barang.getNama(),
                    isiPerKarung,
                    hargaLabel,
                    stokLabel
            };
            tableModel.addRow(row);
            displayed.add(barang);
        }

        return displayed;
    }

    private static void refreshStokTable(DefaultTableModel tableModel, BarangService barangService) {
        tableModel.setRowCount(0); // Clear existing data
        ArrayList<Barang> listBarang = barangService.getAllBarang();
        
        for (Barang barang : listBarang) {
            // hanya jenis Galon dan Tutup yang ditampilkan
            String jenis = barang.getJenis() != null ? barang.getJenis() : "";
            if (!jenis.equalsIgnoreCase("Galon") && !jenis.equalsIgnoreCase("Tutup")) continue;
            Object[] row = {
                barang.getId(),
                barang.getNama(),
                barang.getJenis(),
                barang.getStokBaru(),
                barang.getStokBekas(),
                barang.getStokPecah(),
                barang.getHarga()
            };
            tableModel.addRow(row);
        }
    }

    // Dialog untuk proses pesanan (Distributor)
    public static void showProsesPesananDialog(Component parent, PesananService pesananService, BarangService barangService) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Proses Pesanan Toko/Sales", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(231, 76, 60));
        headerPanel.setPreferredSize(new Dimension(800, 60));
        JLabel titleLabel = new JLabel("⚡ PROSES PESANAN TOKO/SALES", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Table panel
        String[] columnNames = {"ID", "Barang", "Jumlah", "Pemesan", "Status", "Waktu Pesan", "Detail Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        refreshPesananTable(tableModel, pesananService, barangService);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton prosesButton = new JButton("⚡ Proses Pesanan");
        JButton kirimButton = new JButton("🚛 Kirim Barang");
        JButton refreshButton = new JButton("🔄 Refresh");
        JButton closeButton = new JButton("❌ Tutup");

        prosesButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Pilih pesanan yang akan diproses!", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int idPesanan = (Integer) tableModel.getValueAt(selectedRow, 0);
            String status = (String) tableModel.getValueAt(selectedRow, 4);

            if (!"Pending".equals(status)) {
                JOptionPane.showMessageDialog(dialog, "Hanya pesanan dengan status 'Pending' yang dapat diproses!", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            boolean success = pesananService.prosesPesanan(idPesanan);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "✅ Pesanan berhasil diproses!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshPesananTable(tableModel, pesananService, barangService);
            }
        });

        kirimButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Pilih pesanan yang akan dikirim!", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int idPesanan = (Integer) tableModel.getValueAt(selectedRow, 0);
            String status = (String) tableModel.getValueAt(selectedRow, 4);

            if (!"Diproses".equals(status)) {
                JOptionPane.showMessageDialog(dialog, "Hanya pesanan dengan status 'Diproses' yang dapat dikirim!", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            boolean success = pesananService.kirimBarang(idPesanan);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "✅ Barang berhasil dikirim!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshPesananTable(tableModel, pesananService, barangService);
            }
        });

        refreshButton.addActionListener(e -> refreshPesananTable(tableModel, pesananService, barangService));
        closeButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(prosesButton);
        buttonPanel.add(kirimButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private static void refreshPesananTable(DefaultTableModel tableModel, PesananService pesananService, BarangService barangService) {
        tableModel.setRowCount(0);
        ArrayList<Pesanan> listPesanan = pesananService.getAllPesanan();
        
        for (Pesanan pesanan : listPesanan) {
            Barang barang = barangService.cariBarang(pesanan.getBarangId());
            String namaBarang = (barang != null) ? barang.getNama() : "ID " + pesanan.getBarangId();
            
            Object[] row = {
                pesanan.getId(),
                namaBarang,
                pesanan.getJumlah(),
                pesanan.getPemesan(),
                pesanan.getStatus(),
                pesanan.getWaktu().toString().replace("T", " ").substring(0, 19),
                pesanan.getDetailStatus() != null ? pesanan.getDetailStatus() : "-"
            };
            tableModel.addRow(row);
        }
    }

    // Dialog untuk customer pesan barang
    public static void showPesanBarangDialog(Component parent, String username, BarangService barangService, PesananService pesananService) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Pesan Barang dari Distributor", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(46, 204, 113));
        headerPanel.setPreferredSize(new Dimension(600, 60));
        JLabel titleLabel = new JLabel("🛒 PESAN BARANG DARI DISTRIBUTOR", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Catalog table
        String[] columnNames = {"ID", "Nama Barang", "Jenis", "Stok Tersedia", "Harga/unit"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Populate catalog
        ArrayList<Barang> listBarang = barangService.getAllBarang();
        for (Barang barang : listBarang) {
            if (barang.getStokBaru() > 0) { // Only show available items
                Object[] row = {
                    barang.getId(),
                    barang.getNama(),
                    barang.getJenis(),
                    barang.getStokBaru(),
                    String.format("Rp %.0f", barang.getHarga())
                };
                tableModel.addRow(row);
            }
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(580, 300));

        // Order panel
        JPanel orderPanel = new JPanel(new FlowLayout());
        orderPanel.setBorder(BorderFactory.createTitledBorder("Buat Pesanan"));
        
        JLabel jumlahLabel = new JLabel("Jumlah:");
        JTextField jumlahField = new JTextField(10);
        JButton pesanButton = new JButton("🛒 Pesan");
        JButton batalButton = new JButton("❌ Batal");

        pesanButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Pilih barang yang ingin dipesan!", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            try {
                int idBarang = (Integer) tableModel.getValueAt(selectedRow, 0);
                String namaBarang = (String) tableModel.getValueAt(selectedRow, 1);
                int stokTersedia = (Integer) tableModel.getValueAt(selectedRow, 3);
                int jumlahPesan = Integer.parseInt(jumlahField.getText().trim());

                if (jumlahPesan <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Jumlah pesanan harus lebih dari 0!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (jumlahPesan > stokTersedia) {
                    JOptionPane.showMessageDialog(dialog, "Jumlah pesanan melebihi stok tersedia!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Barang barang = barangService.cariBarang(idBarang);
                double estimasiTotal = barang.getHarga() * jumlahPesan;

                int confirm = JOptionPane.showConfirmDialog(dialog, 
                    "Konfirmasi Pesanan:\n" +
                    "Barang: " + namaBarang + "\n" +
                    "Jumlah: " + jumlahPesan + " unit\n" +
                    "Estimasi Total: Rp " + String.format("%.0f", estimasiTotal) + "\n\n" +
                    "Lanjutkan pesanan?", 
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    Pesanan pesanan = pesananService.buatPesanan(idBarang, jumlahPesan, username);
                    if (pesanan != null) {
                        JOptionPane.showMessageDialog(dialog, 
                            "✅ Pesanan berhasil dibuat!\n" +
                            "ID Pesanan: " + pesanan.getId() + "\n" +
                            "Status: Menunggu pemrosesan distributor", 
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                    }
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Jumlah harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        batalButton.addActionListener(e -> dialog.dispose());

        orderPanel.add(jumlahLabel);
        orderPanel.add(jumlahField);
        orderPanel.add(pesanButton);
        orderPanel.add(batalButton);

        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(orderPanel, BorderLayout.SOUTH);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    // Dialog untuk cek status pesanan customer
    public static void showStatusPesananDialog(Component parent, String username, PesananService pesananService, BarangService barangService) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Status Pesanan Saya", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(142, 68, 173));
        headerPanel.setPreferredSize(new Dimension(800, 60));
        JLabel titleLabel = new JLabel("📋 STATUS PESANAN - " + username.toUpperCase(), JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Table
        String[] columnNames = {"ID", "Barang", "Jumlah", "Status", "Total Harga", "Waktu Pesan", "Detail Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Populate user's orders
        ArrayList<Pesanan> listPesanan = pesananService.getAllPesanan();
        for (Pesanan pesanan : listPesanan) {
            if (pesanan.getPemesan().equals(username)) {
                Barang barang = barangService.cariBarang(pesanan.getBarangId());
                String namaBarang = (barang != null) ? barang.getNama() : "ID " + pesanan.getBarangId();
                double totalHarga = (barang != null) ? barang.getHarga() * pesanan.getJumlah() : 0;
                
                Object[] row = {
                    pesanan.getId(),
                    namaBarang,
                    pesanan.getJumlah(),
                    pesanan.getStatus(),
                    String.format("Rp %.0f", totalHarga),
                    pesanan.getWaktu().toString().replace("T", " ").substring(0, 19),
                    pesanan.getDetailStatus() != null ? pesanan.getDetailStatus() : "-"
                };
                tableModel.addRow(row);
            }
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("🔄 Refresh");
        JButton closeButton = new JButton("❌ Tutup");

        refreshButton.addActionListener(e -> {
            tableModel.setRowCount(0);
            ArrayList<Pesanan> updatedList = pesananService.getAllPesanan();
            for (Pesanan pesanan : updatedList) {
                if (pesanan.getPemesan().equals(username)) {
                    Barang barang = barangService.cariBarang(pesanan.getBarangId());
                    String namaBarang = (barang != null) ? barang.getNama() : "ID " + pesanan.getBarangId();
                    double totalHarga = (barang != null) ? barang.getHarga() * pesanan.getJumlah() : 0;
                    
                    Object[] row = {
                        pesanan.getId(),
                        namaBarang,
                        pesanan.getJumlah(),
                        pesanan.getStatus(),
                        String.format("Rp %.0f", totalHarga),
                        pesanan.getWaktu().toString().replace("T", " ").substring(0, 19),
                        pesanan.getDetailStatus() != null ? pesanan.getDetailStatus() : "-"
                    };
                    tableModel.addRow(row);
                }
            }
        });

        closeButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}