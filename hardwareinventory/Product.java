package hardwareinventory;

public class Product {

private int productID;
private String sku;
private String productName;
private String category;
private String manufacturer;
private String model;
private String specifications;
private double price;
private int quantity;

public Product(int productID, String sku, String productName, String category, 
                String manufacturer, String model, String specifications, double price, int quantity) {
    this.productID = productID;
    this.sku = sku;
    this.productName = productName;
    this.category = category;
    this.manufacturer = manufacturer;
    this.model = model;
    this.specifications = specifications;
    this.price = price;
    this.quantity = quantity;
}

public int getProductID() {
    return productID;
}
public String getSKU() {
    return sku;
}
public String getProductName() {
    return productName;
}
public String getCategory() {
    return category;
}
public String getManufacturer() {
    return manufacturer;
}
public String getModel() {
    return model;
}
public String getSpecifications() {
    return specifications;
}
public double getPrice() {
    return price;
}
public int getQuantity() {
    return quantity;
}

public void setSKU(String SKU) {
    this.sku = SKU;
}
public void setProductName(String productName) {
    this.productName = productName;
}
public void setCategory(String category) {
    this.category = category;
}
public void setManufacturer(String manufacturer) {
    this.manufacturer = manufacturer;
}
public void setModel(String model) {
    this.model = model;
}
public void setSpecifications(String specifications) {
    this.specifications = specifications;
}
public void setPrice(double price) {
    this.price = price;
}
public void setQuantity(int quantity) {
    this.quantity = quantity;
}

}