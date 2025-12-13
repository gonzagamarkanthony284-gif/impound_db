import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ImpoundSystem extends JFrame {
    private DatabaseHandler db = new DatabaseHandler();
    private JTable lotTable, historyTable;
    private DefaultTableModel lotModel, historyModel;

    // Inputs
    JTextField txtPlate, txtOwner, txtBaseFine, txtDailyFee;
    JComboBox<String> cmbType;
    JTextField txtSearchActive, txtSearchHistory;

    // --- THEME COLORS ---
    final Color BG_DARK = new Color(45, 45, 48);       // Main Background
    final Color BG_LIGHT = new Color(60, 60, 60);      // Panel Background
    final Color TEXT_COLOR = new Color(230, 230, 230); // White/Grey Text (For labels)
    final Color ACCENT_GREEN = new Color(40, 167, 69);
    final Color ACCENT_RED = new Color(200, 50, 50);
    final Color ACCENT_BLUE = new Color(0, 122, 204);
    final Color BORDER_COLOR = new Color(80, 80, 80);
    
    // --- TAB COLORS (UPDATED) ---
    final Color TAB_INACTIVE_BG = Color.WHITE;
    final Color TAB_INACTIVE_FG = Color.BLACK; // Text is always Black
    
    // I made the Active Tab a Light Gray so the Black text is readable
    final Color TAB_ACTIVE_BG = new Color(180, 180, 180); 
    final Color TAB_ACTIVE_FG = Color.BLACK;   // Text is always Black

    final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);

    public ImpoundSystem() {
        setTitle("Impound Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        
        getContentPane().setBackground(BG_DARK);
        
        // Custom Tabbed Pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(HEADER_FONT);
        tabs.setBackground(BG_DARK);

        // --- TAB 1: IMPOUND FORM ---
        JPanel panelImpound = new JPanel(new GridBagLayout());
        panelImpound.setBackground(BG_DARK);
        
        JPanel formCard = new JPanel(new GridLayout(7, 2, 15, 15));
        formCard.setBackground(BG_LIGHT);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1), 
            new EmptyBorder(30, 30, 30, 30)
        ));

        txtPlate = createStyledField();
        txtOwner = createStyledField();
        String[] types = {"Motorcycle", "Tricycle", "Sedan", "SUV", "AUV/Van", "Jeepney", "Truck", "Bus"};
        cmbType = new JComboBox<>(types);
        cmbType.setFont(MAIN_FONT);
        txtBaseFine = createStyledField(); txtBaseFine.setText("1500");
        txtDailyFee = createStyledField(); txtDailyFee.setText("200");

        addFormRow(formCard, "Plate Number:", txtPlate);
        addFormRow(formCard, "Owner Name:", txtOwner);
        addFormRow(formCard, "Vehicle Type:", cmbType);
        addFormRow(formCard, "Violation Fee (₱):", txtBaseFine);
        addFormRow(formCard, "Daily Storage (₱):", txtDailyFee);

        JButton btnImpound = createStyledButton("IMPOUND VEHICLE", ACCENT_RED);
        btnImpound.addActionListener(e -> impoundVehicle());
        formCard.add(new JLabel("")); 
        formCard.add(btnImpound);

        panelImpound.add(formCard);
        tabs.addTab("  Impound Vehicle  ", panelImpound);

        // --- TAB 2: ACTIVE LOT ---
        JPanel panelLot = new JPanel(new BorderLayout(10, 10));
        panelLot.setBackground(BG_DARK);
        panelLot.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topLot = new JPanel(new BorderLayout(10, 10));
        topLot.setBackground(BG_DARK);

        JButton btnRelease = createStyledButton("COMPUTE BILL & RELEASE SELECTED", ACCENT_GREEN);
        btnRelease.setPreferredSize(new Dimension(200, 50));
        btnRelease.addActionListener(e -> processRelease());

        JPanel searchLotPanel = createSearchPanel(e -> {
             if(!txtSearchActive.getText().isEmpty()) db.searchTable(lotModel, "active_lot", txtSearchActive.getText());
        }, e -> {
            txtSearchActive.setText(""); db.loadTable(lotModel, "active_lot");
        });
        txtSearchActive = (JTextField) searchLotPanel.getComponent(1);

        topLot.add(btnRelease, BorderLayout.NORTH);
        topLot.add(searchLotPanel, BorderLayout.SOUTH);

        lotModel = new DefaultTableModel(new String[]{"ID", "Plate", "Owner", "Type", "Base Fine", "Daily Fee", "Date In"}, 0);
        lotTable = createStyledTable(lotModel);
        
        panelLot.add(topLot, BorderLayout.NORTH);
        panelLot.add(createStyledScrollPane(lotTable), BorderLayout.CENTER);
        tabs.addTab("  Active Lot  ", panelLot);

        // --- TAB 3: HISTORY ---
        JPanel panelHistory = new JPanel(new BorderLayout(10, 10));
        panelHistory.setBackground(BG_DARK);
        panelHistory.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel searchHistPanel = createSearchPanel(e -> {
            if(!txtSearchHistory.getText().isEmpty()) db.searchTable(historyModel, "history_log", txtSearchHistory.getText());
        }, e -> {
            txtSearchHistory.setText(""); db.loadTable(historyModel, "history_log");
        });
        txtSearchHistory = (JTextField) searchHistPanel.getComponent(1);

        historyModel = new DefaultTableModel(new String[]{"ID", "Plate", "Owner", "Type", "Days Held", "Total Paid", "Date Released"}, 0);
        historyTable = createStyledTable(historyModel);

        panelHistory.add(searchHistPanel, BorderLayout.NORTH);
        panelHistory.add(createStyledScrollPane(historyTable), BorderLayout.CENTER);
        tabs.addTab("  History Logs  ", panelHistory);

        // --- COLOR LOGIC FOR TABS ---
        updateTabColors(tabs);
        
        tabs.addChangeListener(e -> {
            refreshTables();
            updateTabColors(tabs);
        });

        add(tabs);
        refreshTables();
        setVisible(true);
    }

    // --- TAB COLOR HELPER ---
    private void updateTabColors(JTabbedPane tabs) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            if (i == tabs.getSelectedIndex()) {
                // Active Tab: Light Gray BG, Black Text
                tabs.setBackgroundAt(i, TAB_ACTIVE_BG);
                tabs.setForegroundAt(i, TAB_ACTIVE_FG);
            } else {
                // Inactive Tab: White BG, Black Text
                tabs.setBackgroundAt(i, TAB_INACTIVE_BG);
                tabs.setForegroundAt(i, TAB_INACTIVE_FG);
            }
        }
    }

    // --- UI HELPERS ---
    private void addFormRow(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(MAIN_FONT);
        label.setForeground(TEXT_COLOR);
        panel.add(label);
        panel.add(field);
    }

    private JTextField createStyledField() {
        JTextField field = new JTextField();
        field.setFont(MAIN_FONT);
        field.setBackground(BORDER_COLOR);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return field;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(MAIN_FONT);
        table.setRowHeight(30);
        table.setBackground(BG_LIGHT);
        table.setForeground(TEXT_COLOR);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(ACCENT_BLUE);
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(HEADER_FONT);
        header.setBackground(new Color(30, 30, 30));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        
        return table;
    }

    private JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(BG_DARK); // Dark background behind table
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        return sp;
    }

    private JPanel createSearchPanel(java.awt.event.ActionListener searchAction, java.awt.event.ActionListener resetAction) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(BG_DARK);
        
        JLabel lbl = new JLabel("Search (Plate/Owner): ");
        lbl.setFont(MAIN_FONT);
        lbl.setForeground(TEXT_COLOR);
        
        JTextField txt = createStyledField();
        txt.setPreferredSize(new Dimension(250, 35));
        
        JButton btnSearch = createStyledButton("Search", ACCENT_BLUE);
        btnSearch.addActionListener(searchAction);
        
        JButton btnReset = createStyledButton("Refresh", Color.GRAY);
        btnReset.addActionListener(resetAction);
        
        p.add(lbl); p.add(txt); p.add(btnSearch); p.add(btnReset);
        return p;
    }

    // --- LOGIC ---
   private void impoundVehicle() {
        String plate = txtPlate.getText();
        if(plate.isEmpty()) { 
            JOptionPane.showMessageDialog(this, "Plate Number is required!"); 
            return; 
        }
        
        try {
            double base = Double.parseDouble(txtBaseFine.getText());
            double daily = Double.parseDouble(txtDailyFee.getText());

            // --- ADDED SAFETY CHECK HERE ---
            if (base < 0 || daily < 0) {
                JOptionPane.showMessageDialog(this, "Fees cannot be negative!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return; // Stop the process here
            }
            // -------------------------------

            String result = db.addVehicle(plate, txtOwner.getText(), cmbType.getSelectedItem().toString(), base, daily);
            
            if(result.startsWith("Error")) {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                if(result.startsWith("WARNING")) 
                    JOptionPane.showMessageDialog(this, result, "Warning", JOptionPane.WARNING_MESSAGE);
                else 
                    JOptionPane.showMessageDialog(this, "Vehicle Impounded Successfully!");
                
                // Clear fields
                txtPlate.setText(""); 
                txtOwner.setText("");
            }
        } catch (NumberFormatException ex) { 
            JOptionPane.showMessageDialog(this, "Invalid Fees. Please enter valid numbers."); 
        }
    }

    private void processRelease() {
        int row = lotTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a vehicle first!"); return; }
        int id = Integer.parseInt(lotTable.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "Release this vehicle?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, db.releaseVehicle(id));
            refreshTables(); 
        }
    }

    private void refreshTables() {
        db.loadTable(lotModel, "active_lot");
        db.loadTable(historyModel, "history_log");
    }

    public static void main(String[] args) {
        new ImpoundSystem();
    }
}