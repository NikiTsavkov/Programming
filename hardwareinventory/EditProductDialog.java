package hardwareinventory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class EditProductDialog extends JDialog {

    private final Product product;
    private final Runnable onProductUpdated;

    public EditProductDialog(JFrame parent, Product product, Runnable onProductUpdated) {

        super(parent, "Edit Product", true);

        this.product = product;
        this.onProductUpdated = onProductUpdated;

        setSize(450, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColours.BACKGROUND);

        // FORM HEADER
        JLabel formTitle = new JLabel("Edit Product Details");
        formTitle.setFont(new Font("Arial", Font.BOLD, 20));
        formTitle.setForeground(AppColours.TEXT_PRIMARY);
        formTitle.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));

        add(formTitle, BorderLayout.NORTH);

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 12, 15));
        formPanel.setBackground(AppColours.CARD_BACKGROUND);

        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 15, 0, 15),
            BorderFactory.createEmptyBorder(23, 25, 23, 25)
        ));

        // INPUT FIELDS
        JTextField skuField = new JTextField(this.product.getSKU());
        JTextField productNameField = new JTextField(this.product.getProductName());
        JTextField categoryField = new JTextField(this.product.getCategory());
        JTextField manufacturerField = new JTextField(this.product.getManufacturer());
        JTextField modelField = new JTextField(this.product.getModel());
        JTextField specificationsField = new JTextField(this.product.getSpecifications());
        JTextField priceField = new JTextField(String.valueOf(this.product.getPrice()));
        JTextField quantityField = new JTextField(String.valueOf(this.product.getQuantity()));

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

        JButton saveButton = new JButton("Save Changes");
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

                String sku = skuField.getText().trim();
                String productName = productNameField.getText().trim();
                String category = categoryField.getText().trim();
                String manufacturer = manufacturerField.getText().trim();
                String model = modelField.getText().trim();
                String specifications = specificationsField.getText().trim();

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

                double price = Double.parseDouble(priceField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());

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

                if (productDAO.skuExistsForAnotherProduct(sku, this.product.getProductID())) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Another product already uses this SKU.",
                        "Duplicate SKU",
                        JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                // UPDATE EXISTING PRODUCT OBJECT
                this.product.setSKU(sku);
                this.product.setProductName(productName);
                this.product.setCategory(category);
                this.product.setManufacturer(manufacturer);
                this.product.setModel(model);
                this.product.setSpecifications(specifications);
                this.product.setPrice(price);
                this.product.setQuantity(quantity);
                
                if (productDAO.updateProduct(this.product)) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Product with SKU \"" + sku + "\" was updated successfully.",
                        "Product Updated",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    this.onProductUpdated.run();
                    dispose();

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        "Failed to update product.",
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