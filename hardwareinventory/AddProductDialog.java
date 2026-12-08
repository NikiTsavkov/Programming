package hardwareinventory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AddProductDialog extends JDialog {

    public AddProductDialog(JFrame parent, Runnable onProductAdded) {

        super(parent, "Add New Product", true);

        setSize(450, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        getContentPane().setBackground(AppColours.BACKGROUND);

        // FORM HEADER
        JLabel formTitle = new JLabel("Enter Product Details");
        formTitle.setFont(new Font("Arial", Font.BOLD, 20));
        formTitle.setForeground(AppColours.TEXT_PRIMARY);
        formTitle.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));

        add(formTitle, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 12, 15));
        formPanel.setBackground(AppColours.CARD_BACKGROUND);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 15, 0, 15),
            BorderFactory.createEmptyBorder(23, 25, 23, 25)
        ));

        // INPUT FIELDS
        JTextField skuField = new JTextField();
        JTextField productNameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField manufacturerField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField specificationsField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();

        // INPUT FIELD APPEARANCE
        JTextField[] fields = {
            skuField, productNameField, categoryField, manufacturerField,
            modelField, specificationsField, priceField, quantityField
        };

        for (JTextField field : fields) {
            field.setFont(new Font("Arial", Font.PLAIN, 14));
            field.setPreferredSize(new Dimension(200, 30));

            field.setForeground(AppColours.TEXT_PRIMARY);
            field.setBackground(AppColours.CARD_BACKGROUND);

            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColours.BLACK),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
            ));
        }

        // FORM LABELS AND FIELDS
        formPanel.add(new JLabel("SKU:"));
        formPanel.add(skuField);

        formPanel.add(new JLabel("Product Name:"));
        formPanel.add(productNameField);

        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryField);

        formPanel.add(new JLabel("Manufacturer:"));
        formPanel.add(manufacturerField);

        formPanel.add(new JLabel("Model:"));
        formPanel.add(modelField);

        formPanel.add(new JLabel("Specifications:"));
        formPanel.add(specificationsField);

        formPanel.add(new JLabel("Price:"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        // LABEL APPEARANCE
        for (Component component : formPanel.getComponents()) {
            if (component instanceof JLabel label) {
                label.setFont(new Font("Arial", Font.PLAIN, 14));
                label.setForeground(AppColours.TEXT_BODY);
            }
        }

        add(formPanel, BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.setBackground(AppColours.ACCENT_GREEN);
        saveButton.setForeground(AppColours.WHITE);

        cancelButton.setBackground(AppColours.SIDEBAR);
        cancelButton.setForeground(AppColours.WHITE);

        for (JButton button : new JButton[] { saveButton, cancelButton }) {
            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setOpaque(true);
        }

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // CANCEL BUTTON
        cancelButton.addActionListener(e -> dispose());
        
        // SAVE BUTTON
        saveButton.addActionListener(e -> {

            try {

                // READ INPUT VALUES
                String sku = skuField.getText().trim();
                String productName = productNameField.getText().trim();
                String category = categoryField.getText().trim();
                String manufacturer = manufacturerField.getText().trim();
                String model = modelField.getText().trim();
                String specifications = specificationsField.getText().trim();

                // VALIDATE REQUIRED FIELDS
                if (sku.isEmpty() || productName.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        this,
                        "SKU and Product Name are required.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                    );
                return;
                }

                // VALIDATE TEXT FIELD LENGTHS
                if (sku.length() > 20 ||
                    productName.length() > 100 ||
                    category.length() > 50 ||
                    manufacturer.length() > 50 ||
                    model.length() > 100 ||
                    specifications.length() > 200) {

                    JOptionPane.showMessageDialog(
                        this,
                        "One or more fields exceed their maximum allowed length.",
                        "Input Too Long",
                        JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                // VALIDATE EMPTY NUMERIC FIELDS
                if (priceField.getText().trim().isEmpty() ||
                    quantityField.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Price and Quantity are required.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                // CONVERT NUMERIC VALUES
                double price = Double.parseDouble(priceField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());

                // VALIDATE NUMERIC VALUES
                if (!Double.isFinite(price) || price < 0 || quantity < 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Price and Quantity cannot be negative.",
                        "Invalid Values",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                ProductDAO productDAO = new ProductDAO();

                if (productDAO.skuExists(sku)) {

                    JOptionPane.showMessageDialog(
                        this,
                        "A product with this SKU already exists.",
                        "Duplicate SKU",
                        JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }
            
            

                // CREATE PRODUCT OBJECT
                Product product = new Product(
                    0,
                    sku,
                    productName,
                    category,
                    manufacturer,
                    model,
                    specifications,
                    price,
                    quantity
                );

                // SAVE TO DATABASE

                if (productDAO.addProduct(product)) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Product with SKU \"" + sku + "\" was added successfully.",
                        "Product Added",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    onProductAdded.run();
                    dispose();

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        "Failed to add product.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Price must be a valid decimal number and Quantity must be a whole number.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
                );
            }

            catch (SQLException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "A database error occurred while checking or saving the product.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );

                ex.printStackTrace();
            }
        });
    }
}