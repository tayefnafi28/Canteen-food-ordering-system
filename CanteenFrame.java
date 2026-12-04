package canteenfoodordering;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CanteenFrame extends JFrame {

    private final FoodMenu foodMenu = new FoodMenu();
    private final ShoppingCart cart = new ShoppingCart();

    private final DefaultListModel<FoodItem> menuModel = new DefaultListModel<>();
    private final JList<FoodItem> menuList = new JList<>(menuModel);

    private final DefaultTableModel cartModel = new DefaultTableModel(
            new Object[]{"Food Item", "Qty", "Price", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel totalLabel = new JLabel("", SwingConstants.CENTER);

    public CanteenFrame() {
        setTitle("Campus Canteen - Food Ordering System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setMinimumSize(new Dimension(880, 580));
        setLocationRelativeTo(null);

        foodMenu.getItems().forEach(menuModel::addElement);
        buildInterface();
        refreshCart();
    }

    // ------------------------------------------------------------ layout

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 18, 8, 18));
        content.add(buildMenuPanel());
        content.add(buildCartPanel());
        root.add(content, BorderLayout.CENTER);

        JLabel footer = new JLabel("☕ Java OOP Project  •  Campus Canteen  •  Made with ❤️",
                SwingConstants.CENTER);
        footer.setFont(Theme.font(Font.PLAIN, 12));
        footer.setForeground(Theme.MUTED);
        footer.setBorder(new EmptyBorder(4, 0, 12, 0));
        root.add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), 0, Theme.ACCENT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(16, 10, 16, 10));

        JLabel title = new JLabel("🍽️  CAMPUS CANTEEN  🍽️", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Fresh food  •  Fast service  •  Happy students 😋",
                SwingConstants.CENTER);
        subtitle.setFont(Theme.font(Font.PLAIN, 14));
        subtitle.setForeground(new Color(255, 245, 235));

        header.add(title);
        header.add(subtitle);
        return header;
    }

    private JPanel buildMenuPanel() {
        JPanel panel = createCard("📋  Today's Menu");

        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuList.setCellRenderer(new MenuCellRenderer());
        menuList.setFixedCellHeight(46);
        menuList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addSelectedItem();
                }
            }
        });
        panel.add(scroll(menuList), BorderLayout.CENTER);

        JButton add = Theme.button("➕  Add to Cart", Theme.PRIMARY);
        add.addActionListener(e -> addSelectedItem());
        panel.add(row(add), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCartPanel() {
        JPanel panel = createCard("🛒  Your Cart");

        styleCartTable();
        panel.add(scroll(cartTable), BorderLayout.CENTER);

        JButton plus     = Theme.button("➕ Qty",    Theme.BLUE);
        JButton minus    = Theme.button("➖ Qty",    Theme.AMBER);
        JButton remove   = Theme.button("🗑️ Remove", Theme.RED);
        JButton checkout = Theme.button("✅  Place Order", Theme.GREEN);
        JButton clear    = Theme.button("🧹  Clear Cart",  Theme.GRAY);

        plus.addActionListener(e -> changeQuantity(true));
        minus.addActionListener(e -> changeQuantity(false));
        remove.addActionListener(e -> removeSelectedItem());
        checkout.addActionListener(e -> checkout());
        clear.addActionListener(e -> {
            cart.clear();
            refreshCart();
        });

        totalLabel.setFont(Theme.font(Font.BOLD, 22));
        totalLabel.setForeground(Theme.GREEN);
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        totalLabel.setBorder(new EmptyBorder(6, 0, 6, 0));

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(row(plus, minus, remove));
        bottom.add(totalLabel);
        bottom.add(row(checkout, clear));
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // ------------------------------------------------------------ helpers

    private JPanel createCard(String heading) {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 2, true),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel label = new JLabel(heading);
        label.setFont(Theme.font(Font.BOLD, 19));
        label.setForeground(Theme.TEXT);
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    private JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private JPanel row(JComponent... components) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        p.setOpaque(false);
        for (JComponent c : components) {
            p.add(c);
        }
        return p;
    }

    private void styleCartTable() {
        cartTable.setRowHeight(36);
        cartTable.setFont(Theme.font(Font.PLAIN, 14));
        cartTable.setShowGrid(false);
        cartTable.setIntercellSpacing(new Dimension(0, 0));
        cartTable.setFillsViewportHeight(true);
        cartTable.setSelectionBackground(Theme.SELECT);
        cartTable.setSelectionForeground(Theme.TEXT);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(190);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(50);

        cartTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setHorizontalAlignment(col == 0 ? LEFT : col == 1 ? CENTER : RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setForeground(Theme.TEXT);
                setBackground(sel ? Theme.SELECT : row % 2 == 0 ? Color.WHITE : Theme.ZEBRA);
                return this;
            }
        });

        cartTable.getTableHeader().setReorderingAllowed(false);
        cartTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, false, false, row, col);
                setHorizontalAlignment(col == 0 ? LEFT : col == 1 ? CENTER : RIGHT);
                setFont(Theme.font(Font.BOLD, 14));
                setBorder(new EmptyBorder(8, 10, 8, 10));
                setBackground(Theme.PRIMARY);
                setForeground(Color.WHITE);
                return this;
            }
        });
    }

    private void info(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Campus Canteen", type);
    }

    // ------------------------------------------------------------ actions

    private void addSelectedItem() {
        FoodItem selected = menuList.getSelectedValue();
        if (selected == null) {
            info("👆 Please select a food item first.", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        cart.addItem(selected);
        refreshCart();
    }

    private void changeQuantity(boolean increase) {
        int index = cartTable.getSelectedRow();
        if (index == -1) {
            info("👆 Please select an item from your cart.", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (increase) {
            cart.increaseItem(index);
        } else {
            cart.decreaseItem(index);
        }
        refreshCart();
        cartTable.setRowSelectionInterval(index, index);
    }

    private void removeSelectedItem() {
        int index = cartTable.getSelectedRow();
        if (index == -1) {
            info("👆 Please select an item from your cart.", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        cart.removeItem(index);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem item : cart.getItems()) {
            FoodItem food = item.getFoodItem();
            cartModel.addRow(new Object[]{
                    food.getEmoji() + "  " + food.getName(),
                    item.getQuantity(),
                    Theme.money(food.getPrice()),
                    Theme.money(item.getLineTotal())});
        }
        totalLabel.setText("💰 Total: " + Theme.money(cart.getTotal()));
    }

    private void checkout() {
        if (cart.isEmpty()) {
            info("🛒 Your cart is empty. Add some food first!", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = JOptionPane.showInputDialog(this, "👤 Enter customer name:",
                "Checkout", JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return;
        }
        if (name.trim().isEmpty()) {
            info("⚠️ Customer name cannot be empty.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextArea receipt = new JTextArea(Receipt.generate(new Order(name, cart)));
        receipt.setEditable(false);
        receipt.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receipt.setBackground(new Color(255, 253, 231));
        receipt.setBorder(new EmptyBorder(10, 14, 10, 14));
        receipt.setCaretPosition(0);

        JScrollPane pane = new JScrollPane(receipt);
        pane.setPreferredSize(new Dimension(380, 340));

        JOptionPane.showMessageDialog(this, pane,
                "🎉 Order Confirmed - Receipt", JOptionPane.PLAIN_MESSAGE);

        cart.clear();
        refreshCart();
    }

    // ------------------------------------------------------------ menu row

    /** Draws each menu item as: emoji + name + badge on the left, price on the right. */
    private static class MenuCellRenderer extends JPanel implements ListCellRenderer<FoodItem> {

        private final JLabel name  = new JLabel();
        private final JLabel badge = new JLabel();
        private final JLabel price = new JLabel();

        MenuCellRenderer() {
            super(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(0, 12, 0, 12));

            name.setFont(Theme.font(Font.BOLD, 15));
            name.setForeground(Theme.TEXT);
            badge.setFont(Theme.font(Font.PLAIN, 12));
            badge.setForeground(Theme.MUTED);
            price.setFont(Theme.font(Font.BOLD, 15));
            price.setForeground(Theme.PRIMARY);

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            left.setOpaque(false);
            left.add(name);
            left.add(badge);
            add(left, BorderLayout.CENTER);
            add(price, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends FoodItem> list,
                                                      FoodItem item, int index, boolean selected, boolean focus) {
            name.setText(item.getEmoji() + "  " + item.getName());
            badge.setText(item.getBadge());
            price.setText(Theme.money(item.getPrice()));
            setBackground(selected ? Theme.SELECT : index % 2 == 0 ? Color.WHITE : Theme.ZEBRA);
            return this;
        }
    }
}