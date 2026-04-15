package GPT;
import java.util.HashMap;
import java.util.Map;

/*
=========================================================
TESCO INTERVIEW GRADE MULTI-LOCATION INVENTORY SYSTEM
(Extended from your original code)
=========================================================

CHANGES MADE ON TOP OF YOUR DESIGN

CHANGE 1:
Product now stores only metadata.
(stock removed)

CHANGE 2:
Added Location class.
Supports multiple warehouses/stores.

CHANGE 3:
InventoryItem now stores stock per location.

CHANGE 4:
InventoryService now uses:

products map
locations map
inventory map

CHANGE 5:
Added reserveStock(sku, locationId, qty)

CHANGE 6:
Added reserveFromBestLocation(...)
(Highest stock strategy)

CHANGE 7:
Added total stock across locations

=========================================================
*/

enum PRODUCT_CATEGORY {
    GROCERIES, ELECTRONICS, COSMETICS, FURNITURE
}

enum LOCATION_TYPE {
    WAREHOUSE, STORE
}

/* =====================================
   PRODUCT (CATALOG ONLY)
===================================== */

class Product {

    String sku;
    String name;
    PRODUCT_CATEGORY category;

    public Product(String sku,
                   String name,
                   PRODUCT_CATEGORY category) {
        this.sku = sku;
        this.name = name;
        this.category = category;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }
}

/* =====================================
   LOCATION
===================================== */

class Location {

    String locationId;
    String name;
    LOCATION_TYPE type;

    public Location(String locationId,
                    String name,
                    LOCATION_TYPE type) {
        this.locationId = locationId;
        this.name = name;
        this.type = type;
    }

    public String getLocationId() {
        return locationId;
    }

    public String getName() {
        return name;
    }
}

/* =====================================
   INVENTORY ITEM
   (sku at one location)
===================================== */

class InventoryItem {

    String sku;
    String locationId;

    int totalStock;
    int reservedStock;

    public InventoryItem(String sku,
                         String locationId,
                         int totalStock) {
        this.sku = sku;
        this.locationId = locationId;
        this.totalStock = totalStock;
        this.reservedStock = 0;
    }

    public int getAvailableStock() {
        return totalStock - reservedStock;
    }
}

/* =====================================
   INVENTORY SERVICE
===================================== */

class InventoryService {

    Map<String, Product> products = new HashMap<>();

    Map<String, Location> locations = new HashMap<>();

    // key = locationId + "_" + sku
    Map<String, InventoryItem> inventoryMap =
            new HashMap<>();

    /* ------------------------------
       Product APIs
    ------------------------------ */

    public void addProduct(Product product) {
        products.put(product.getSku(), product);
    }

    /* ------------------------------
       Location APIs
    ------------------------------ */

    public void addLocation(Location location) {
        locations.put(location.getLocationId(),
                location);
    }

    /* ------------------------------
       Add Stock
    ------------------------------ */

    public void addStock(String sku,
                         String locationId,
                         int quantity) {

        validateProduct(sku);
        validateLocation(locationId);

        String key = buildKey(sku, locationId);

        if (!inventoryMap.containsKey(key)) {
            inventoryMap.put(
                    key,
                    new InventoryItem(
                            sku,
                            locationId,
                            quantity
                    )
            );
        } else {
            InventoryItem item =
                    inventoryMap.get(key);

            item.totalStock += quantity;
        }

        System.out.println(quantity +
                " units added for " +
                sku + " at " + locationId);
    }

    /* ------------------------------
       Reserve Stock from location
    ------------------------------ */

    public synchronized void reserveStock(
            String sku,
            String locationId,
            int quantity) {

        String key = buildKey(sku, locationId);

        InventoryItem item =
                inventoryMap.get(key);

        if (item == null) {
            System.out.println(
                    "Inventory not found");
            return;
        }

        if (item.getAvailableStock() <
                quantity) {
            System.out.println(
                    "Insufficient stock");
            return;
        }

        item.reservedStock += quantity;

        printState(item);
    }

    /* ------------------------------
       Consume Reserved Stock
    ------------------------------ */

    public synchronized void consumeStock(
            String sku,
            String locationId,
            int quantity) {

        String key = buildKey(sku, locationId);

        InventoryItem item =
                inventoryMap.get(key);

        if (item.reservedStock <
                quantity) {
            System.out.println(
                    "Not enough reserved stock");
            return;
        }

        item.reservedStock -= quantity;
        item.totalStock -= quantity;

        printState(item);
    }

    /* ------------------------------
       Release Reserved Stock
    ------------------------------ */

    public synchronized void releaseStock(
            String sku,
            String locationId,
            int quantity) {

        String key = buildKey(sku, locationId);

        InventoryItem item =
                inventoryMap.get(key);

        if (item.reservedStock <
                quantity) {
            System.out.println(
                    "Not enough reserved stock");
            return;
        }

        item.reservedStock -= quantity;

        printState(item);
    }

    /* ------------------------------
       Reserve From Best Location
       (Highest available stock)
    ------------------------------ */

    public synchronized void reserveFromBestLocation(
            String sku,
            int quantity) {

        InventoryItem best = null;

        for (InventoryItem item :
                inventoryMap.values()) {

            if (!item.sku.equals(sku)) {
                continue;
            }

            if (best == null ||
                    item.getAvailableStock() >
                            best.getAvailableStock()) {

                best = item;
            }
        }

        if (best == null) {
            System.out.println(
                    "No stock found");
            return;
        }

        reserveStock(
                sku,
                best.locationId,
                quantity
        );
    }

    /* ------------------------------
       Total Stock Across Locations
    ------------------------------ */

    public int getTotalStock(String sku) {

        int total = 0;

        for (InventoryItem item :
                inventoryMap.values()) {

            if (item.sku.equals(sku)) {
                total += item.totalStock;
            }
        }

        return total;
    }

    /* ------------------------------
       Helpers
    ------------------------------ */

    private String buildKey(String sku,
                            String locationId) {
        return locationId + "_" + sku;
    }

    private void validateProduct(String sku) {
        if (!products.containsKey(sku)) {
            throw new RuntimeException(
                    "Product not found");
        }
    }

    private void validateLocation(
            String locationId) {

        if (!locations.containsKey(
                locationId)) {
            throw new RuntimeException(
                    "Location not found");
        }
    }

    private void printState(
            InventoryItem item) {

        System.out.println(
                "Location: " +
                        item.locationId +
                        ", SKU: " + item.sku +
                        ", Total: " +
                        item.totalStock +
                        ", Reserved: " +
                        item.reservedStock +
                        ", Available: " +
                        item.getAvailableStock()
        );
    }
}

/* =====================================
   MAIN
===================================== */

public class InventoryManagement {

    public static void main(String[] args) {

        InventoryService service =
                new InventoryService();

        /* Add Products */
        service.addProduct(
                new Product(
                        "SKU1",
                        "Milk",
                        PRODUCT_CATEGORY.GROCERIES
                )
        );

        service.addProduct(
                new Product(
                        "SKU2",
                        "Chair",
                        PRODUCT_CATEGORY.FURNITURE
                )
        );

        /* Add Locations */
        service.addLocation(
                new Location(
                        "WH_BLR",
                        "Bangalore Warehouse",
                        LOCATION_TYPE.WAREHOUSE
                )
        );

        service.addLocation(
                new Location(
                        "STORE_BLR",
                        "Bangalore Store",
                        LOCATION_TYPE.STORE
                )
        );

        /* Add Stock */
        service.addStock(
                "SKU1",
                "WH_BLR",
                50
        );

        service.addStock(
                "SKU1",
                "STORE_BLR",
                20
        );

        service.addStock(
                "SKU2",
                "WH_BLR",
                10
        );

        /* Reserve Specific Location */
        service.reserveStock(
                "SKU1",
                "STORE_BLR",
                5
        );

        /* Reserve From Best Location */
        service.reserveFromBestLocation(
                "SKU1",
                10
        );

        /* Consume */
        service.consumeStock(
                "SKU1",
                "WH_BLR",
                5
        );

        /* Total */
        System.out.println(
                "Total SKU1 stock = " +
                        service.getTotalStock("SKU1")
        );
    }
}
