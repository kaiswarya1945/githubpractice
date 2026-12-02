package com.shop;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Desktop e-commerce demo: browse, search, filter, cart, checkout. */
public class ShopApp extends JFrame {
    private final Cart cart = new Cart();
    private List<Product> visible = Catalog.PRODUCTS;

    private final JTextField search = new JTextField(14);
    private final JComboBox<String> category =
        new JComboBox<>(new String[] {"All", "Mugs", "Bowls", "Plates", "Vases"});
    private final DefaultTableModel productModel = readOnlyModel("Name", "Category", "Price");
    private final JTable productTable = new JTable(productModel);
    private final DefaultTableModel cartModel = readOnlyModel("Item", "Qty", "Line total");
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel subtotalLabel = new JLabel();
    private final JLabel shippingLabel = new JLabel();
    private final JLabel taxLabel = new JLabel();
    private final JLabel totalLabel = new JLabel();

    public ShopApp() {
        super("Glaze & Grain - Ceramics Shop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(buildCatalogPanel(), BorderLayout.CENTER);
        add(buildCartPanel(), BorderLayout.EAST);
        refreshProducts();
        refreshCart();
        setSize(960, 560);
        setLocationRelativeTo(null);
    }

    private JPanel buildCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Search:"));
        filters.add(search);
        filters.add(new JLabel("Category:"));
        filters.add(category);
        search.getDocument().addDocumentListener((SimpleDocListener) this::refreshProducts);
        category.addActionListener(e -> refreshProducts());

        productTable.setRowHeight(26);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton add = new JButton("Add to cart");
        add.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row < 0) { toast("Select a product first."); return; }
            cart.add(visible.get(row));
            refreshCart();
        });

        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(add, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(380, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Your cart"));

        cartTable.setRowHeight(26);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton minus = new JButton("-");
        JButton plus = new JButton("+");
        JButton remove = new JButton("Remove");
        minus.addActionListener(e -> changeSelected(-1));
        plus.addActionListener(e -> changeSelected(1));
        remove.addActionListener(e -> {
            Product p = selectedCartProduct();
            if (p != null) { cart.remove(p); refreshCart(); }
        });
        JPanel editRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        editRow.add(minus); editRow.add(plus); editRow.add(remove);

        JPanel totals = new JPanel(new GridLayout(0, 2));
        totals.add(new JLabel("Subtotal")); totals.add(subtotalLabel);
        totals.add(new JLabel("Shipping (free over $75)")); totals.add(shippingLabel);
        totals.add(new JLabel("Tax (8%)")); totals.add(taxLabel);
        totals.add(new JLabel("Total")); totals.add(totalLabel);
        totalLabel.setFont(totalLabel.getFont().deriveFont(java.awt.Font.BOLD));

        JButton checkout = new JButton("Checkout");
        checkout.addActionListener(e -> checkout());

        JPanel south = new JPanel(new BorderLayout(6, 6));
        south.add(totals, BorderLayout.NORTH);
        south.add(checkout, BorderLayout.SOUTH);

        panel.add(editRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshProducts() {
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        String cat = (String) category.getSelectedItem();
        visible = Catalog.PRODUCTS.stream()
            .filter(p -> "All".equals(cat) || p.category().equals(cat))
            .filter(p -> p.name().toLowerCase(Locale.ROOT).contains(q))
            .toList();
        productModel.setRowCount(0);
        for (Product p : visible) {
            productModel.addRow(new Object[] {p.name(), p.category(), money(p.price())});
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        cart.items().forEach((p, qty) ->
            cartModel.addRow(new Object[] {p.name(), qty, money(p.price() * qty)}));
        subtotalLabel.setText(money(cart.subtotal()));
        shippingLabel.setText(cart.shipping() == 0 ? "Free" : money(cart.shipping()));
        taxLabel.setText(money(cart.tax()));
        totalLabel.setText(money(cart.total()));
    }

    private Product selectedCartProduct() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { toast("Select an item in the cart first."); return null; }
        return List.copyOf(cart.items().keySet()).get(row);
    }

    private void changeSelected(int delta) {
        int row = cartTable.getSelectedRow();
        Product p = selectedCartProduct();
        if (p == null) return;
        cart.change(p, delta);
        refreshCart();
        if (row < cartTable.getRowCount()) cartTable.setRowSelectionInterval(row, row);
    }

    private void checkout() {
        if (cart.isEmpty()) { toast("Your cart is empty. Add a product to get started."); return; }
        JTextField name = new JTextField(), email = new JTextField(), address = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.add(new JLabel("Full name")); form.add(name);
        form.add(new JLabel("Email")); form.add(email);
        form.add(new JLabel("Shipping address")); form.add(address);
        form.add(new JLabel("Total: " + money(cart.total()) + " (demo, no payment is taken)"));

        int choice = JOptionPane.showConfirmDialog(this, form, "Checkout",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;
        if (name.getText().isBlank() || !email.getText().contains("@") || address.getText().isBlank()) {
            toast("Enter your name, a valid email and a shipping address.");
            return;
        }
        String orderNo = "GG-" + (10000 + new Random().nextInt(90000));
        saveOrder(orderNo, name.getText().trim(), email.getText().trim());
        toast("Thank you, " + name.getText().trim() + ".\nOrder " + orderNo + " for "
            + money(cart.total()) + " is confirmed.\nSaved to orders.txt.");
        cart.clear();
        refreshCart();
    }

    /** Appends the order to orders.txt in the folder you launched the app from. */
    private void saveOrder(String orderNo, String name, String email) {
        StringBuilder sb = new StringBuilder();
        sb.append(LocalDateTime.now()).append(" | ").append(orderNo).append(" | ")
          .append(name).append(" <").append(email).append("> | ");
        cart.items().forEach((p, q) -> sb.append(q).append("x ").append(p.name()).append("; "));
        sb.append("total ").append(money(cart.total())).append(System.lineSeparator());
        try {
            Files.writeString(Path.of("orders.txt"), sb.toString(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            toast("Could not save the order file: " + ex.getMessage());
        }
    }

    private void toast(String message) { JOptionPane.showMessageDialog(this, message); }

    private static String money(double v) { return String.format(Locale.US, "$%.2f", v); }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Lets us pass a lambda to addDocumentListener. */
    @FunctionalInterface
    private interface SimpleDocListener extends javax.swing.event.DocumentListener {
        void changed();
        @Override default void insertUpdate(javax.swing.event.DocumentEvent e) { changed(); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent e) { changed(); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent e) { changed(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShopApp().setVisible(true));
    }
}
