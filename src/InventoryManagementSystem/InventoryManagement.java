package InventoryManagementSystem;

import java.util.HashMap;
import java.util.Map;

// location can have list of products stored there -> Map of location to products
// inventory should have list of locations and products at those locations

enum PRODUCT_CATEGORY {
    GROCERIES, ELECTRONICS, COSMETICS, FURNITURE;
}

enum PRODUCT_STATUS {
    IN_STOCK, OUT_OF_STOCK, LOW_STOCK;
}

enum Location {
    WAREHOUSE,STORE;
}

class Product {
    String sku;
    String name;
    PRODUCT_CATEGORY category;
    PRODUCT_STATUS status;
    int totalStock;
    int reservedStock;
    int thresholdStock;

    public Product(String sku, String name, PRODUCT_CATEGORY category, int totalStock, int thresholdStock) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.totalStock = totalStock;
        this.thresholdStock = thresholdStock;
        this.reservedStock = 0;
        this.status = PRODUCT_STATUS.IN_STOCK;
    }

    public String getSku() {
        return sku;
    }

    public int getTotalStock() {
        return totalStock;
    }

    public int getReservedStock() {
        return reservedStock;
    }

    public int getAvailableStock() {
        return totalStock - reservedStock;
    }

    public int getThresholdStock() {
        return thresholdStock;
    }

    public void setReservedStock(int reservedStock) {
        this.reservedStock = reservedStock;
    }

    public void setTotalStock(int totalStock) {
        this.totalStock = totalStock;
    }
}

class InventoryItem {
    String sku;
    Location location;
    private int totalStock;
    private int reservedStock;
}

class  InventoryService{
    Map<String, Product> products;

    public InventoryService() {
        products = new HashMap<>();
    }

    public void addProductToInventory(Product product) {
        String sku = product.getSku();
        if (products.containsKey(sku)) {
            System.out.println("Product already exists in inventory");
            return;
        }
        products.put(sku, product);
    }

    public void removeProductFromInventory(String sku) {
        if (!products.containsKey(sku)) {
            System.out.println("Product does not exist in inventory");
        }
        products.remove(sku);
    }

    public synchronized void reserveStock(String sku, int quantity) {
        Product product = products.get(sku);
        int availableStock = product.getAvailableStock();
        int reservedStock = product.getReservedStock();

        if (availableStock < quantity) {
            System.out.println("Not enough stock to reserve product");
            return;
        }
        product.setReservedStock(reservedStock + quantity);
        System.out.println(sku + ": Reserved stock: " + product.getReservedStock() + ", available stock: " + product.getAvailableStock() +
                ", total stock: " + product.getTotalStock());
    }

    public synchronized void releaseStock(String sku, int quantity) {
        Product product = products.get(sku);
        int reservedStock = product.getReservedStock();

        if(reservedStock < quantity) {
            System.out.println("Not enough reserved stock to release");
            return;
        }
        product.setReservedStock(reservedStock - quantity);
        System.out.println(sku + ": Reserved stock: " + product.getReservedStock() + ", available stock: " + product.getAvailableStock() +
                ", total stock: " + product.getTotalStock());
    }

    public synchronized void consumeStock(String sku, int quantity) {
        Product product = products.get(sku);
        int reservedStock = product.getReservedStock();
        int totalStock = product.getTotalStock();

        if(reservedStock < quantity) {
            System.out.println("Not enough reserved stock to consume");
            return;
        }

        product.setReservedStock(reservedStock - quantity);
        product.setTotalStock(totalStock - quantity);
        System.out.println(sku + ": Reserved stock: " + product.getReservedStock() + ", available stock: " + product.getAvailableStock() +
                ", total stock: " + product.getTotalStock());
    }

    public synchronized void restock(String sku, int quantity) {
        Product product = products.get(sku);
        int totalStock = product.getTotalStock();
        product.setTotalStock(totalStock + quantity);
        System.out.println(sku + ": Total stock updated to: " + product.getTotalStock());
    }

    public int getAvailableStock(String sku) {
        Product product = products.get(sku);
        return product.getAvailableStock();
    }

}


public class InventoryManagement {
    public static void main(String[] args) {
        InventoryService inventoryService = new InventoryService();

        Product chair = new Product("SKU1", "Chairs", PRODUCT_CATEGORY.FURNITURE, 100, 10);
        Product milk = new Product("SKU2", "Milk", PRODUCT_CATEGORY.GROCERIES, 50, 10);

        inventoryService.addProductToInventory(chair);
        inventoryService.addProductToInventory(milk);

//        inventoryService.reserveStock("SKU1", 5);
        inventoryService.reserveStock("SKU2", 10);

//        inventoryService.consumeStock("SKU1", 5);
        inventoryService.consumeStock("SKU2", 15);

        inventoryService.restock("SKU2", 10);
        inventoryService.reserveStock("SKU2", 20);
        inventoryService.consumeStock("SKU2", 15);

    }
}
