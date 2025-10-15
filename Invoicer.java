package labs.lab9;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Invoicer {
    private JFrame frame;
    private JTextArea billToArea, shipToArea;
    private JComboBox<String> stateComboBox;
    private JCheckBox premiumCheckBox;
    private JRadioButton noneCoupon, fiveCoupon, tenCoupon, fifteenCoupon, twentyCoupon;
    private DefaultListModel<String> itemListModel;
    private JLabel subtotalLabel, taxLabel, discountLabel, totalLabel;
    private JLabel invoiceNumberLabel, invoiceDateLabel, dueDateLabel;
    private List<Item> items;
    private int invoiceNumber = 1;
    private DecimalFormat df = new DecimalFormat("$#,##0.00");
    
    private static final String[] STATES = {"AK", "CA", "HI", "ID", "IL", "IN", "LA", "MI", "NY", "WI"};
    private static final double[] TAX_RATES = {0.0182, 0.0885, 0.045, 0.0603, 0.0885, 0.07, 0.0956, 0.06, 0.0853, 0.057};
    
    public Invoicer() {
        frame = new JFrame("Invoicer - LAKSHYA MALIK- 12345678");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 700);
        
        // Create menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu invoiceMenu = new JMenu("Invoice");
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        JMenuItem newInvoiceItem = new JMenuItem("New Invoice");
        newInvoiceItem.addActionListener(e -> createNewInvoice());
        invoiceMenu.add(newInvoiceItem);
        
        menuBar.add(fileMenu);
        menuBar.add(invoiceMenu);
        frame.setJMenuBar(menuBar);
        
        // Main panel with border layout
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        
        // Customer Info Section
        JPanel customerPanel = new JPanel(new BorderLayout());
        customerPanel.setBorder(BorderFactory.createTitledBorder("Customer Info"));
        
        JPanel addressPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        
        // Bill To panel
        JPanel billToPanel = new JPanel(new BorderLayout());
        billToPanel.add(new JLabel("Bill To:"), BorderLayout.NORTH);
        billToArea = new JTextArea(5, 20);
        billToArea.setText("Emily Navarro\nP.O. Box 283\nHappy Hills, CA 12345");
        billToPanel.add(new JScrollPane(billToArea), BorderLayout.CENTER);
        
        // Ship To panel
        JPanel shipToPanel = new JPanel(new BorderLayout());
        shipToPanel.add(new JLabel("Ship To:"), BorderLayout.NORTH);
        shipToArea = new JTextArea(5, 20);
        shipToArea.setText("Robert's Pet Store\n0101 Furry Friends Dr.\nSuite 203\nWagville, CA 54321\nUSA");
        shipToPanel.add(new JScrollPane(shipToArea), BorderLayout.CENTER);
        
        addressPanel.add(billToPanel);
        addressPanel.add(shipToPanel);
        customerPanel.add(addressPanel, BorderLayout.NORTH);
        
        // Customer options panel
        JPanel customerOptionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // State selection
        JPanel statePanel = new JPanel();
        statePanel.add(new JLabel("State:"));
        stateComboBox = new JComboBox<>(STATES);
        stateComboBox.addActionListener(e -> updateInvoice());
        statePanel.add(stateComboBox);
        customerOptionsPanel.add(statePanel);
        
        // Premium customer checkbox
        premiumCheckBox = new JCheckBox("Premium Customer?");
        premiumCheckBox.addActionListener(e -> updateInvoice());
        customerOptionsPanel.add(premiumCheckBox);
        
        customerPanel.add(customerOptionsPanel, BorderLayout.CENTER);
        
        // Coupon panel
        JPanel couponPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        couponPanel.add(new JLabel("Coupon:"));
        ButtonGroup couponGroup = new ButtonGroup();
        noneCoupon = new JRadioButton("None", true);
        fiveCoupon = new JRadioButton("5%");
        tenCoupon = new JRadioButton("10%");
        fifteenCoupon = new JRadioButton("15%");
        twentyCoupon = new JRadioButton("20%");
        
        couponGroup.add(noneCoupon);
        couponGroup.add(fiveCoupon);
        couponGroup.add(tenCoupon);
        couponGroup.add(fifteenCoupon);
        couponGroup.add(twentyCoupon);
        
        couponPanel.add(noneCoupon);
        couponPanel.add(fiveCoupon);
        couponPanel.add(tenCoupon);
        couponPanel.add(fifteenCoupon);
        couponPanel.add(twentyCoupon);
        
        noneCoupon.addActionListener(e -> updateInvoice());
        fiveCoupon.addActionListener(e -> updateInvoice());
        tenCoupon.addActionListener(e -> updateInvoice());
        fifteenCoupon.addActionListener(e -> updateInvoice());
        twentyCoupon.addActionListener(e -> updateInvoice());
        
        customerPanel.add(couponPanel, BorderLayout.SOUTH);
        
        // Invoice Info Section
        JPanel invoiceInfoPanel = new JPanel(new BorderLayout());
        invoiceInfoPanel.setBorder(BorderFactory.createTitledBorder("Invoice Info"));
        
        JPanel invoiceDetailsPanel = new JPanel();
        invoiceDetailsPanel.setLayout(new BoxLayout(invoiceDetailsPanel, BoxLayout.Y_AXIS));
        
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        invoiceNumberLabel = new JLabel("Invoice Number: " + invoiceNumber);
        invoiceDateLabel = new JLabel("Invoice Date: " + today.format(formatter));
        dueDateLabel = new JLabel("Due Date: " + today.plusDays(30).format(formatter));
        
        invoiceDetailsPanel.add(invoiceNumberLabel);
        invoiceDetailsPanel.add(Box.createVerticalStrut(5));
        invoiceDetailsPanel.add(invoiceDateLabel);
        invoiceDetailsPanel.add(Box.createVerticalStrut(5));
        invoiceDetailsPanel.add(dueDateLabel);
        
        invoiceInfoPanel.add(invoiceDetailsPanel, BorderLayout.NORTH);
        
        // Items Section
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setBorder(BorderFactory.createTitledBorder("Items"));
        
        items = new ArrayList<>();
        itemListModel = new DefaultListModel<>();
        JList<String> itemList = new JList<>(itemListModel);
        JScrollPane itemScrollPane = new JScrollPane(itemList);
        itemScrollPane.setPreferredSize(new Dimension(700, 200));
        
        itemsPanel.add(itemScrollPane, BorderLayout.CENTER);
        
        JPanel addItemPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addItemButton = new JButton("Add Item");
        addItemButton.addActionListener(e -> addItem());
        addItemPanel.add(addItemButton);
        
        // Add some items for demonstration
        items.add(new Item("stuffed elephant", 14.00, 5));
        items.add(new Item("twisted rope toy", 9.54, 11));
        items.add(new Item("Pumpkin doggie treats", 5.40, 19));
        items.add(new Item("Turkey jerky", 1.50, 250));
        items.add(new Item("Snuggly fleece blanket", 1500.49, 1));
        items.add(new Item("Diamond-encrusted collar", 4000.00, 1));
        items.add(new Item("Ugly Christmas sweater for dog", 19.99, 4));
        
        for (Item item : items) {
            itemListModel.addElement(item.toString());
        }
        
        // Totals Section
        JPanel totalsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(2, 5, 2, 5);
        
        // Labels with right alignment
        subtotalLabel = new JLabel();
        taxLabel = new JLabel();
        discountLabel = new JLabel();
        totalLabel = new JLabel();
        
        // Add labels to panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        totalsPanel.add(new JLabel("Subtotal:"), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        totalsPanel.add(new JLabel("Sales Tax:"), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        totalsPanel.add(new JLabel("Discount:"), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        totalsPanel.add(new JLabel("TOTAL:"), gbc);
        
        // Add values
        gbc.gridx = 1;
        gbc.gridy = 0;
        totalsPanel.add(subtotalLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        totalsPanel.add(taxLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        totalsPanel.add(discountLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        totalsPanel.add(totalLabel, gbc);
        
        itemsPanel.add(totalsPanel, BorderLayout.EAST);
        itemsPanel.add(addItemPanel, BorderLayout.SOUTH);
        
        // Add all sections to main panel
        mainPanel.add(customerPanel);
        mainPanel.add(invoiceInfoPanel);
        mainPanel.add(itemsPanel);
        
        // Add main panel to frame
        frame.add(new JScrollPane(mainPanel));
        
        updateInvoice();
        frame.setVisible(true);
    }
    
    private void createNewInvoice() {
        invoiceNumber++;
        invoiceNumberLabel.setText("Invoice Number: " + invoiceNumber);
        
        // Reset fields
        stateComboBox.setSelectedIndex(0);
        premiumCheckBox.setSelected(false);
        noneCoupon.setSelected(true);
        
        // Clear items
        items.clear();
        itemListModel.clear();
        
        // Update dates
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        invoiceDateLabel.setText("Invoice Date: " + today.format(formatter));
        dueDateLabel.setText("Due Date: " + today.plusDays(30).format(formatter));
        
        updateInvoice();
    }
    
    private void addItem() {
        JTextField descField = new JTextField(20);
        JTextField priceField = new JTextField(10);
        JTextField quantityField = new JTextField(10);
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Unit Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        
        int option = JOptionPane.showConfirmDialog(frame, panel, "Add Item", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String description = descField.getText().trim();
                double unitPrice = Double.parseDouble(priceField.getText());
                int quantity = Integer.parseInt(quantityField.getText());
                
                if (!description.isEmpty() && unitPrice > 0 && quantity > 0) {
                    Item item = new Item(description, unitPrice, quantity);
                    items.add(item);
                    itemListModel.addElement(item.toString());
                    updateInvoice();
                } else {
                    JOptionPane.showMessageDialog(frame, "Please enter valid item details.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    addItem();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers for price and quantity.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                addItem();
            }
        }
    }
    
    private void updateInvoice() {
        double subtotal = items.stream().mapToDouble(Item::getTotal).sum();
        double taxRate = TAX_RATES[stateComboBox.getSelectedIndex()];
        double tax = subtotal * taxRate;
        
        double discount = 0;
        if (premiumCheckBox.isSelected()) {
            discount += 10;
        }
        
        if (fiveCoupon.isSelected()) {
            discount += subtotal * 0.05;
        } else if (tenCoupon.isSelected()) {
            discount += subtotal * 0.10;
        } else if (fifteenCoupon.isSelected()) {
            discount += subtotal * 0.15;
        } else if (twentyCoupon.isSelected()) {
            discount += subtotal * 0.20;
        }
        
        double total = subtotal + tax - discount;
        
        subtotalLabel.setText(df.format(subtotal));
        taxLabel.setText(df.format(tax));
        discountLabel.setText("-" + df.format(discount));
        totalLabel.setText(df.format(total));
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Invoicer());
    }
}