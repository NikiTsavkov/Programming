package hardwareinventory;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.awt.*;
import javax.swing.table.JTableHeader;
import javax.swing.JTextField;
import javax.swing.table.TableRowSorter;

public class MainFrame extends JFrame {

    private final ProductDAO productDAO = new ProductDAO();
    
    private JLabel totalProductsValue;
    private JLabel totalUnitsValue;
    private JLabel inventoryValueLabel;
    private JLabel lowStockValue;
    private JLabel outOfStockValue;

    private DefaultTableModel lowStockModel;

    private CardLayout cardLayout;
    private JPanel content;

    private void setActiveNavigationButton(JButton activeButton, JButton[] buttons) {

        for (JButton button : buttons) {

            button.setBackground(AppColours.SIDEBAR);
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBorderPainted(true);

            if (button == activeButton) {
                button.setFont(new Font("Arial", Font.BOLD, 15));

                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppColours.WHITE, 1),
                    BorderFactory.createEmptyBorder(13, 18, 13, 8)
                ));

            } else {
                button.setFont(new Font("Arial", Font.PLAIN, 15));
                button.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 10));
            }
        }
    }

    public MainFrame() {

        setTitle("Hardware Inventory Management");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(AppColours.HEADER);
        header.setPreferredSize(new Dimension(1200, 80));
        header.setLayout(new BorderLayout());

        JLabel title = new JLabel("Hardware Inventory Management");
        title.setForeground(AppColours.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 0));

        header.add(title, BorderLayout.WEST);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(AppColours.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 670));
        sidebar.setLayout(new BorderLayout());

        JLabel navigation = new JLabel("NAVIGATION");
        navigation.setForeground(AppColours.WHITE);
        navigation.setFont(new Font("Arial", Font.BOLD, 16));
        navigation.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 10));

        sidebar.add(navigation, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        content = new JPanel(cardLayout);
        content.setBackground(AppColours.BACKGROUND);

        // DASHBOARD PANEL
        JPanel dashboardPanel = new JPanel(new BorderLayout());
        dashboardPanel.setBackground(AppColours.BACKGROUND);

        // DASHBOARD HEADER
        JPanel dashboardHeader = new JPanel(new BorderLayout());
        dashboardHeader.setBackground(AppColours.BACKGROUND);
        dashboardHeader.setBorder(BorderFactory.createEmptyBorder(25, 30, 10, 30));

        JLabel dashboardTitle = new JLabel("Dashboard");
        dashboardTitle.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel dashboardSubtitle = new JLabel("Inventory overview and stock insights");
        dashboardSubtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        dashboardSubtitle.setForeground(AppColours.TEXT_SECONDARY);

        JPanel dashboardHeading = new JPanel(new GridLayout(2, 1, 0, 5));
        dashboardHeading.setBackground(AppColours.BACKGROUND);

        dashboardHeading.add(dashboardTitle);
        dashboardHeading.add(dashboardSubtitle);

        dashboardHeader.add(dashboardHeading, BorderLayout.WEST);

        dashboardPanel.add(dashboardHeader, BorderLayout.NORTH);

        // RETRIEVE DASHBOARD STATISTICS

        DashboardStatistics statistics;

        try {

            statistics = productDAO.getDashboardStatistics();

        } catch (java.sql.SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Failed to retrieve dashboard statistics.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();

            statistics = new DashboardStatistics(0, 0, 0.0, 0, 0);
        }

        // STATISTICS CARDS
        JPanel statisticsPanel = new JPanel(new GridLayout(1, 5, 15, 0));
        statisticsPanel.setBackground(AppColours.BACKGROUND);
        statisticsPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 20, 30));

        totalProductsValue = new JLabel(String.valueOf(statistics.getTotalProducts()));
        totalUnitsValue = new JLabel(String.valueOf(statistics.getTotalUnits()));
        inventoryValueLabel = new JLabel(String.format("%.0f €", statistics.getInventoryValue()));
        lowStockValue = new JLabel(String.valueOf(statistics.getLowStock()));
        outOfStockValue = new JLabel(String.valueOf(statistics.getOutOfStock()));

        statisticsPanel.add(createStatCard("Total Products", totalProductsValue, AppColours.ACCENT_BLUE));
        statisticsPanel.add(createStatCard("Total Units", totalUnitsValue, AppColours.ACCENT_GREEN));
        statisticsPanel.add(createStatCard("Inventory Value", inventoryValueLabel, AppColours.ACCENT_PURPLE));
        statisticsPanel.add(createStatCard("Low Stock", lowStockValue, AppColours.ACCENT_ORANGE));
        statisticsPanel.add(createStatCard("Out of Stock", outOfStockValue, AppColours.ACCENT_RED));

        // DASHBOARD CONTENT
        JPanel dashboardContent = new JPanel(new BorderLayout());
        dashboardContent.setBackground(AppColours.BACKGROUND);

        dashboardContent.add(statisticsPanel, BorderLayout.NORTH);

        // LOW STOCK SECTION
        JPanel lowStockPanel = new JPanel(new BorderLayout());
        lowStockPanel.setBackground(AppColours.BACKGROUND);
        lowStockPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 25, 30));

        // SECTION HEADER
        JLabel lowStockTitle = new JLabel("Products Requiring Restocking");
        lowStockTitle.setFont(new Font("Arial", Font.BOLD, 19));
        lowStockTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        lowStockPanel.add(lowStockTitle, BorderLayout.NORTH);

        // TABLE COLUMNS
        String[] lowStockColumns = {
            "ID", "Product Name", "Manufacturer", "Model", "Price", "Quantity"
        };

        lowStockModel = new DefaultTableModel(lowStockColumns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {

                return switch (columnIndex) {

                    case 0, 5 -> Integer.class;
                    case 4 -> Double.class;

                    default -> String.class;
                };
            }
        };

        // CREATE TABLE
        JTable lowStockTable = new JTable(lowStockModel);

        lowStockTable.setFont(new Font("Arial", Font.PLAIN, 14));
        lowStockTable.setRowHeight(32);
        lowStockTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        lowStockTable.setGridColor(AppColours.TABLE_GRID);
        lowStockTable.setShowVerticalLines(true);
        lowStockTable.setFillsViewportHeight(true);

        lowStockTable.setBackground(AppColours.CARD_BACKGROUND);
        lowStockTable.setForeground(AppColours.TEXT_BODY);
        lowStockTable.setSelectionBackground(AppColours.ACCENT_BLUE);
        lowStockTable.setSelectionForeground(AppColours.WHITE);

        // CELL PADDING
        javax.swing.table.DefaultTableCellRenderer lowStockRenderer =
            new javax.swing.table.DefaultTableCellRenderer();

        lowStockRenderer.setBorder(
            BorderFactory.createEmptyBorder(0, 6, 0, 6)
        );

        for (int i = 0; i < lowStockTable.getColumnCount(); i++) {
            lowStockTable.getColumnModel().getColumn(i)
                .setCellRenderer(lowStockRenderer);
        }

        // PRICE COLUMN FORMATTING
        javax.swing.table.DefaultTableCellRenderer lowStockPriceRenderer =
            new javax.swing.table.DefaultTableCellRenderer() {

                @Override
                public void setValue(Object value) {
                    if (value instanceof Number number) {
                        setText(String.format("%.2f €", number.doubleValue()));
                    } else {
                        setText("");
                    }
                }
            };

        lowStockPriceRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        lowStockPriceRenderer.setBorder(
            BorderFactory.createEmptyBorder(0, 6, 0, 6)
        );

        lowStockTable.getColumnModel().getColumn(4)
            .setCellRenderer(lowStockPriceRenderer);


        // QUANTITY COLUMN FORMATTING
        javax.swing.table.DefaultTableCellRenderer lowStockQuantityRenderer =
            new javax.swing.table.DefaultTableCellRenderer();

        lowStockQuantityRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        lowStockQuantityRenderer.setBorder(
            BorderFactory.createEmptyBorder(0, 6, 0, 6)
        );

        lowStockTable.getColumnModel().getColumn(5)
            .setCellRenderer(lowStockQuantityRenderer);

        // TABLE HEADER
        JTableHeader lowStockHeader = lowStockTable.getTableHeader();
        lowStockHeader.setFont(new Font("Arial", Font.BOLD, 14));
        lowStockHeader.setBackground(AppColours.TABLE_HEADER);
        lowStockHeader.setForeground(AppColours.TEXT_PRIMARY);
        lowStockHeader.setPreferredSize(new Dimension(0, 35));

        // COLUMN WIDTHS
        lowStockTable.getColumnModel().getColumn(0).setPreferredWidth(45); //ID
        lowStockTable.getColumnModel().getColumn(1).setPreferredWidth(160); //Product Name
        lowStockTable.getColumnModel().getColumn(2).setPreferredWidth(145); //Manufacturer
        lowStockTable.getColumnModel().getColumn(3).setPreferredWidth(180); //Model
        lowStockTable.getColumnModel().getColumn(4).setPreferredWidth(100); //Price
        lowStockTable.getColumnModel().getColumn(5).setPreferredWidth(85); //Quantity

        // RETRIEVE LOW-STOCK PRODUCTS
        try {

            List<Product> lowStockProducts = productDAO.getLowStockProducts();

            for (Product product : lowStockProducts) {

                Object[] row = {
                    product.getProductID(),
                    product.getProductName(),
                    product.getManufacturer(),
                    product.getModel(),
                    product.getPrice(),
                    product.getQuantity()
                };

                lowStockModel.addRow(row);
            }

        } catch (java.sql.SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Failed to retrieve low-stock products.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }

        // ADD TABLE TO PANEL
        JScrollPane lowStockScrollPane = new JScrollPane(lowStockTable);
        lowStockPanel.add(lowStockScrollPane, BorderLayout.CENTER);

        // ADD SECTION TO DASHBOARD
        dashboardContent.add(lowStockPanel, BorderLayout.CENTER);
        dashboardPanel.add(dashboardContent, BorderLayout.CENTER);

        // PRODUCTS PANEL
        JPanel productsPanel = new JPanel(new BorderLayout());
        productsPanel.setBackground(AppColours.BACKGROUND);

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(300, 36));
        searchField.setToolTipText("Search products...");

        JPanel productsHeader = new JPanel(new BorderLayout());
        productsHeader.setBackground(AppColours.BACKGROUND);
        productsHeader.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));

        JLabel productsTitle = new JLabel("Product Inventory");
        productsTitle.setFont(new Font("Arial", Font.BOLD, 22));
        productsTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JButton addProductButton = new JButton("Add Product");
        addProductButton.setBackground(AppColours.ACCENT_GREEN);
        addProductButton.setForeground(AppColours.WHITE);

        JButton editProductButton = new JButton("Edit Product");
        editProductButton.setBackground(AppColours.ACCENT_BLUE);
        editProductButton.setForeground(AppColours.WHITE);

        JButton deleteProductButton = new JButton("Delete Product");
        deleteProductButton.setBackground(AppColours.ACCENT_RED);
        deleteProductButton.setForeground(AppColours.WHITE);

        JButton[] productButtons = {
            editProductButton, deleteProductButton, addProductButton
        };

        for (JButton button : productButtons) {
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setMargin(new Insets(5, 6, 5, 6));
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(AppColours.BACKGROUND);

        JPanel actionButtons = new JPanel(new GridLayout(1, 3, 8, 0));
        actionButtons.setBackground(AppColours.BACKGROUND);
        actionButtons.setPreferredSize(new Dimension(390, 36));

        actionButtons.add(editProductButton);
        actionButtons.add(deleteProductButton);
        actionButtons.add(addProductButton);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(actionButtons, BorderLayout.EAST);

        searchPanel.setPreferredSize(new Dimension(700, 36));
        
        productsTitle.setVerticalAlignment(SwingConstants.CENTER);
        productsHeader.add(productsTitle, BorderLayout.WEST);

        JPanel searchWrapper = new JPanel(new GridBagLayout());
        searchWrapper.setBackground(AppColours.BACKGROUND);
        searchWrapper.add(searchPanel);

        productsHeader.add(searchWrapper, BorderLayout.EAST);

        productsPanel.add(productsHeader, BorderLayout.NORTH);
        // TABLE COLUMNS 
        String[] columns = {"ID", "SKU", "Product Name", "Category", "Manufacturer", "Model", "Specifications", "Price", "Quantity"};

        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all cells non-editable
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {

                return switch (columnIndex) {

                    case 0, 8 -> Integer.class;
                    case 7 -> Double.class;

                    default -> String.class;
                };
            }
        };
        JTable productTable = new JTable(tableModel);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);

        // DISABLE SORTING ON SELECTED COLUMNS
        sorter.setSortable(5, false); // Model
        sorter.setSortable(6, false); // Specifications
        sorter.setSortable(7, false); // Price

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }

            private void filterProducts() {

                String searchText = searchField.getText();

                if (searchText.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                        javax.swing.RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(searchText))
                    );
                }
            }
        });

        productTable.setFont(new Font("Arial", Font.PLAIN, 14));
        productTable.setRowHeight(32);
        productTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        productTable.setGridColor(AppColours.TABLE_GRID);
        productTable.setShowVerticalLines(true);
        productTable.setFillsViewportHeight(true);

        productTable.setBackground(AppColours.CARD_BACKGROUND);
        productTable.setForeground(AppColours.TEXT_BODY);
        productTable.setSelectionBackground(AppColours.ACCENT_BLUE);
        productTable.setSelectionForeground(AppColours.WHITE);

        javax.swing.table.DefaultTableCellRenderer renderer =
            new javax.swing.table.DefaultTableCellRenderer();

        renderer.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        for (int i = 0; i < productTable.getColumnCount(); i++) {
            productTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // PRICE COLUMN FORMATTING
        javax.swing.table.DefaultTableCellRenderer priceRenderer =
            new javax.swing.table.DefaultTableCellRenderer() {

                @Override
                public void setValue(Object value) {
                    if (value instanceof Number number) {
                        setText(String.format("%.2f €", number.doubleValue()));
                    } else {
                        setText("");
                    }
                }
            };

        priceRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        priceRenderer.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        productTable.getColumnModel().getColumn(7).setCellRenderer(priceRenderer);

        javax.swing.table.DefaultTableCellRenderer quantityRenderer =
            new javax.swing.table.DefaultTableCellRenderer();

        quantityRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        quantityRenderer.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        productTable.getColumnModel().getColumn(8).setCellRenderer(quantityRenderer);

        //HEADER APPEARANCE
        JTableHeader tableHeader = productTable.getTableHeader();
        tableHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tableHeader.setBackground(AppColours.TABLE_HEADER);
        tableHeader.setForeground(AppColours.TEXT_PRIMARY);
        tableHeader.setPreferredSize(new Dimension(0, 38));

        // COLUMN WIDTHS
        productTable.getColumnModel().getColumn(0).setPreferredWidth(45);  // ID
        productTable.getColumnModel().getColumn(1).setPreferredWidth(100); // SKU
        productTable.getColumnModel().getColumn(2).setPreferredWidth(125); // Product Name
        productTable.getColumnModel().getColumn(3).setPreferredWidth(95); // Category
        productTable.getColumnModel().getColumn(4).setPreferredWidth(110); // Manufacturer
        productTable.getColumnModel().getColumn(5).setPreferredWidth(125); // Model
        productTable.getColumnModel().getColumn(6).setPreferredWidth(220); // Specifications
        productTable.getColumnModel().getColumn(7).setPreferredWidth(75);  // Price
        productTable.getColumnModel().getColumn(8).setPreferredWidth(75);  // Quantity
        
        // DATABASE AND TABLE MODEL
        List<Product> products = productDAO.getAllProducts();

        for (Product product : products) {
            Object[] row = {
                product.getProductID(),
                product.getSKU(),
                product.getProductName(),
                product.getCategory(),
                product.getManufacturer(),
                product.getModel(),
                product.getSpecifications(),
                product.getPrice(),
                product.getQuantity()
            };
            tableModel.addRow(row);
        }
        JScrollPane scrollPane = new JScrollPane(productTable);

        productsPanel.add(scrollPane, BorderLayout.CENTER);

        // ADD PRODUCT BUTTON ACTION
        addProductButton.addActionListener(e -> {

            AddProductDialog dialog = new AddProductDialog(this, () -> {

                // CLEAR EXISTING TABLE DATA
                tableModel.setRowCount(0);

                // RETRIEVE UPDATED PRODUCT LIST
                List<Product> updatedProducts = productDAO.getAllProducts();

                // POPULATE TABLE AGAIN
                for (Product product : updatedProducts) {

                    Object[] row = {
                        product.getProductID(),
                        product.getSKU(),
                        product.getProductName(),
                        product.getCategory(),
                        product.getManufacturer(),
                        product.getModel(),
                        product.getSpecifications(),
                        product.getPrice(),
                        product.getQuantity()
                    };

                    tableModel.addRow(row);
                }
                refreshDashboard();
            });

            dialog.setVisible(true);
        });

        editProductButton.addActionListener(e -> {

            int selectedViewRow = productTable.getSelectedRow();

            if (selectedViewRow == -1) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please select a product to edit.",
                    "No Product Selected",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            int selectedModelRow = productTable.convertRowIndexToModel(selectedViewRow);

            int selectedProductID = (int) tableModel.getValueAt(selectedModelRow, 0);

            Product selectedProduct = null;

            for (Product product : productDAO.getAllProducts()) {

                if (product.getProductID() == selectedProductID) {

                    selectedProduct = product;
                    break;
                }
            }

            if (selectedProduct == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Could not find the selected product.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            EditProductDialog dialog = new EditProductDialog(
                this,
                selectedProduct,
                () -> {

                    tableModel.setRowCount(0);

                    List<Product> updatedProducts = productDAO.getAllProducts();

                    for (Product product : updatedProducts) {

                        Object[] row = {
                            product.getProductID(),
                            product.getSKU(),
                            product.getProductName(),
                            product.getCategory(),
                            product.getManufacturer(),
                            product.getModel(),
                            product.getSpecifications(),
                            product.getPrice(),
                            product.getQuantity()
                        };

                        tableModel.addRow(row);
                    }
                    refreshDashboard();
                }
            );

            dialog.setVisible(true);
        });

        // DELETE PRODUCT BUTTON ACTION
        deleteProductButton.addActionListener(e -> {

            int selectedViewRow = productTable.getSelectedRow();

            if (selectedViewRow == -1) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please select a product to delete.",
                    "No Product Selected",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            int selectedModelRow = productTable.convertRowIndexToModel(selectedViewRow);

            int selectedProductID = (int) tableModel.getValueAt(selectedModelRow, 0);

            String selectedSKU = (String) tableModel.getValueAt(selectedModelRow, 1);

            Object[] options = {"Delete", "Cancel"};

            int confirmation = JOptionPane.showOptionDialog(
                this,
                "Are you sure you want to delete \"" + selectedSKU + "\"?\n\n"
                + "This action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[1]
            );

            if (confirmation != 0) {
                return;
            }

            if (productDAO.deleteProduct(selectedProductID)) {

                JOptionPane.showMessageDialog(
                    this,
                    "\"" + selectedSKU + "\" was deleted successfully.",
                    "Deletion Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );

                tableModel.setRowCount(0);

                List<Product> updatedProducts = productDAO.getAllProducts();

                for (Product product : updatedProducts) {

                    Object[] row = {
                        product.getProductID(),
                        product.getSKU(),
                        product.getProductName(),
                        product.getCategory(),
                        product.getManufacturer(),
                        product.getModel(),
                        product.getSpecifications(),
                        product.getPrice(),
                        product.getQuantity()
                    };

                    tableModel.addRow(row);
                }
                refreshDashboard();

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Failed to delete product.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // ABOUT PANEL
        JPanel aboutPanel = new JPanel(new BorderLayout());
        aboutPanel.setBackground(AppColours.BACKGROUND);

        // ABOUT HEADER
        JPanel aboutHeader = new JPanel(new BorderLayout());
        aboutHeader.setBackground(AppColours.BACKGROUND);
        aboutHeader.setBorder(BorderFactory.createEmptyBorder(25, 30, 20, 30));

        JLabel aboutTitle = new JLabel("About");
        aboutTitle.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel aboutSubtitle = new JLabel("Application information and technical details");
        aboutSubtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        aboutSubtitle.setForeground(AppColours.TEXT_SECONDARY);

        JPanel aboutHeading = new JPanel(new GridLayout(2, 1, 0, 5));
        aboutHeading.setBackground(AppColours.BACKGROUND);
        aboutHeading.add(aboutTitle);
        aboutHeading.add(aboutSubtitle);

        aboutHeader.add(aboutHeading, BorderLayout.WEST);
        aboutPanel.add(aboutHeader, BorderLayout.NORTH);

        // ABOUT CONTENT
        JPanel aboutContent = new JPanel(new GridBagLayout());
        aboutContent.setBackground(AppColours.BACKGROUND);
        aboutContent.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JPanel informationCard = new JPanel();
        informationCard.setLayout(new BoxLayout(informationCard, BoxLayout.Y_AXIS));
        informationCard.setBackground(AppColours.CARD_BACKGROUND);
        informationCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, AppColours.ACCENT_BLUE),
            BorderFactory.createEmptyBorder(30, 35, 30, 35)
        ));

        // APPLICATION NAME
        JLabel applicationName = new JLabel("Hardware Inventory Manager");
        applicationName.setFont(new Font("Arial", Font.BOLD, 25));
        applicationName.setForeground(AppColours.TEXT_PRIMARY);
        applicationName.setAlignmentX(Component.LEFT_ALIGNMENT);

        // VERSION
        JLabel version = new JLabel("Version 1.0.0");
        version.setFont(new Font("Arial", Font.PLAIN, 14));
        version.setForeground(AppColours.TEXT_SECONDARY);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);

        // DESCRIPTION
        JLabel description = new JLabel(
            "<html><div style='width:450px;'>"
            + "A desktop application designed to manage hardware inventory, "
            + "monitor stock levels, and maintain product records. "
            + "The application provides functionality for adding, editing, "
            + "deleting, searching, and monitoring inventory items."
            + "</div></html>"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 15));
        description.setForeground(AppColours.TEXT_BODY);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        // TECHNOLOGIES
        JLabel technologiesTitle = new JLabel("Technologies Used");
        technologiesTitle.setFont(new Font("Arial", Font.BOLD, 17));
        technologiesTitle.setForeground(AppColours.TEXT_PRIMARY);
        technologiesTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel technologies = new JLabel(
            "<html><div style='width:450px;'>"
            + "• Java 21<br>"
            + "• Java Swing (Graphical User Interface)<br>"
            + "• JDBC (Database Connectivity)<br>"
            + "• Microsoft SQL Server<br>"
            + "• SQL"
            + "</div></html>"
        );
        technologies.setFont(new Font("Arial", Font.PLAIN, 15));
        technologies.setForeground(AppColours.TEXT_BODY);
        technologies.setAlignmentX(Component.LEFT_ALIGNMENT);

        // PROJECT INFORMATION
        JLabel projectTitle = new JLabel("Project Information");
        projectTitle.setFont(new Font("Arial", Font.BOLD, 17));
        projectTitle.setForeground(AppColours.TEXT_PRIMARY);
        projectTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel projectInformation = new JLabel(
            "<html><div style='width:450px;'>"
            + "Developed as a university coursework project. "
            + "The application demonstrates object-oriented programming, "
            + "database integration, and desktop application development."
            + "</div></html>"
        );
        projectInformation.setFont(new Font("Arial", Font.PLAIN, 15));
        projectInformation.setForeground(AppColours.TEXT_BODY);
        projectInformation.setAlignmentX(Component.LEFT_ALIGNMENT);

        // STUDENT INFORMATION
        JLabel studentTitle = new JLabel("Student Information");
        studentTitle.setFont(new Font("Arial", Font.BOLD, 17));
        studentTitle.setForeground(AppColours.TEXT_PRIMARY);
        studentTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel studentInformation = new JLabel(
            "<html><div style='width:450px;'>"
            + "Name: Nikolay Evgeniev Tsavkov<br>"
            + "Faculty Number: 24180221<br>"
            + "Project Title: Hardware Inventory Management System"
            + "</div></html>"
        );
        studentInformation.setFont(new Font("Arial", Font.PLAIN, 15));
        studentInformation.setForeground(AppColours.TEXT_BODY);
        studentInformation.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ADD COMPONENTS TO CARD
        informationCard.add(applicationName);
        informationCard.add(Box.createVerticalStrut(5));
        informationCard.add(version);
        informationCard.add(Box.createVerticalStrut(25));
        informationCard.add(description);
        informationCard.add(Box.createVerticalStrut(25));
        informationCard.add(technologiesTitle);
        informationCard.add(Box.createVerticalStrut(10));
        informationCard.add(technologies);
        informationCard.add(Box.createVerticalStrut(25));
        informationCard.add(projectTitle);
        informationCard.add(Box.createVerticalStrut(10));
        informationCard.add(projectInformation);
        informationCard.add(Box.createVerticalStrut(25));
        informationCard.add(studentTitle);
        informationCard.add(Box.createVerticalStrut(10));
        informationCard.add(studentInformation);

        // ADD CARD TO CONTENT
        aboutContent.add(informationCard);
        aboutPanel.add(aboutContent, BorderLayout.CENTER);

        // Register panels with CardLayout
        content.add(dashboardPanel, "Dashboard");
        content.add(productsPanel, "Products");
        content.add(aboutPanel, "About");

        // NAVIGATION BUTTONS
        JButton dashboardButton = new JButton("Dashboard");
        JButton productsButton = new JButton("Products");
        JButton aboutButton = new JButton("About");

        JButton[] buttons = {dashboardButton, productsButton, aboutButton};

        for (JButton button : buttons) {
            button.setForeground(AppColours.WHITE);
            button.setBackground(AppColours.SIDEBAR);
            button.setFont(new Font("Arial", Font.PLAIN, 15));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 10));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setPreferredSize(new Dimension(200, 50));
            button.setMinimumSize(new Dimension(200, 50));
            button.setMaximumSize(new Dimension(200, 50));
        }

        // Arrange buttons vertically
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(AppColours.SIDEBAR);
        buttonPanel.setLayout(new javax.swing.BoxLayout(buttonPanel, javax.swing.BoxLayout.Y_AXIS));

        buttonPanel.add(dashboardButton);
        buttonPanel.add(productsButton);
        buttonPanel.add(aboutButton);

        sidebar.add(buttonPanel, BorderLayout.CENTER);

        // Button actions
        dashboardButton.addActionListener(e -> {
            cardLayout.show(content, "Dashboard");
            setActiveNavigationButton(dashboardButton, buttons);
        });

        productsButton.addActionListener(e -> {
            cardLayout.show(content, "Products");
            setActiveNavigationButton(productsButton, buttons);
        });

        aboutButton.addActionListener(e -> {
            cardLayout.show(content, "About");
            setActiveNavigationButton(aboutButton, buttons);
        });

        setActiveNavigationButton(dashboardButton, buttons);

        // Assemble the interface
        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(AppColours.CARD_BACKGROUND);

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(AppColours.TEXT_SECONDARY);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(AppColours.TEXT_PRIMARY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void refreshDashboard() {

        try {
            // REFRESH STATISTICS
            DashboardStatistics statistics = productDAO.getDashboardStatistics();

            totalProductsValue.setText(String.valueOf(statistics.getTotalProducts()));
            totalUnitsValue.setText(String.valueOf(statistics.getTotalUnits()));
            inventoryValueLabel.setText(String.format("%.0f €", statistics.getInventoryValue()));
            lowStockValue.setText(String.valueOf(statistics.getLowStock()));
            outOfStockValue.setText(String.valueOf(statistics.getOutOfStock()));

            // REFRESH LOW-STOCK TABLE
            lowStockModel.setRowCount(0);

            List<Product> lowStockProducts = productDAO.getLowStockProducts();

            for (Product product : lowStockProducts) {
                Object[] row = {
                    product.getProductID(),
                    product.getProductName(),
                    product.getManufacturer(),
                    product.getModel(),
                    product.getPrice(),
                    product.getQuantity()
                };

                lowStockModel.addRow(row);
            }

        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to refresh dashboard data.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE);

            e.printStackTrace();
        }
    }
}
