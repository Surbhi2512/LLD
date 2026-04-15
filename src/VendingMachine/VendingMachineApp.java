package VendingMachine;

import java.util.*;

class Product {
    String name;
    double price;

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public double getPrice() {
        return price;
    }
}

class Slot {
    String id;
    Product product;
    int quantity;

    public Slot(String id, Product product, int quantity) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void reduceQuantity(int q) {
        quantity -= q;
    }
}

class InventoryService {

    Map<String, Slot> slotMap = new HashMap<>();

    public InventoryService(Map<String, Slot> slotMap) {
        this.slotMap = slotMap;
    }

    public boolean selectProduct(String id, int quantity) {
        Slot slot = slotMap.get(id);

        if (slot == null) {
            System.out.println("Invalid Slot");
            return false;
        }

        if (slot.getQuantity() < quantity) {
            System.out.println("Out of Stock");
            return false;
        }

        System.out.println("Product Selected");
        return true;
    }

    public double insertMoney(String id, int quantity, double amount) {
        Slot slot = slotMap.get(id);

        double total = slot.getProduct().getPrice() * quantity;

        if (amount < total) {
            System.out.println("Insufficient money");
            return -1;
        }

        return amount - total;
    }

    public void dispense(String id, int quantity) {
        Slot slot = slotMap.get(id);
        slot.reduceQuantity(quantity);
        System.out.println("Dispensed: " + slot.product.name);
    }
}

interface State {
    void selectItem(VendingMachine vm, String slotId, int qty);
    void insertMoney(VendingMachine vm, String slotId, int qty, double amount);
    void dispense(VendingMachine vm, String slotId, int qty);
}

class IdleState implements State {

    public void selectItem(VendingMachine vm, String slotId, int qty) {
        if (vm.doSelect(slotId, qty)) {
            vm.setState(new ItemSelectedState());
        }
    }

    public void insertMoney(VendingMachine vm, String slotId, int qty, double amount) {
        System.out.println("Select item first");
    }

    public void dispense(VendingMachine vm, String slotId, int qty) {
        System.out.println("Select item first");
    }
}

class ItemSelectedState implements State {

    public void selectItem(VendingMachine vm, String slotId, int qty) {
        System.out.println("Already selected");
    }

    public void insertMoney(VendingMachine vm, String slotId, int qty, double amount) {
        double change = vm.doInsertMoney(slotId, qty, amount);

        if (change >= 0) {
            System.out.println("Change returned: " + change);
            vm.setState(new MoneyInsertedState());
        }
    }

    public void dispense(VendingMachine vm, String slotId, int qty) {
        System.out.println("Insert money first");
    }
}

class MoneyInsertedState implements State {

    public void selectItem(VendingMachine vm, String slotId, int qty) {
        System.out.println("Transaction in progress");
    }

    public void insertMoney(VendingMachine vm, String slotId, int qty, double amount) {
        System.out.println("Already paid");
    }

    public void dispense(VendingMachine vm, String slotId, int qty) {
        vm.doDispense(slotId, qty);
        vm.setState(new IdleState());
    }
}

class VendingMachine {

    private State state;
    private InventoryService inventoryService;

    public VendingMachine(Map<String, Slot> slotMap) {
        this.inventoryService = new InventoryService(slotMap);
        this.state = new IdleState();
    }

    public void setState(State state) {
        this.state = state;
    }

    // Public APIs
    public void selectItem(String slotId, int qty) {
        state.selectItem(this, slotId, qty);
    }

    public void insertMoney(String slotId, int qty, double amount) {
        state.insertMoney(this, slotId, qty, amount);
    }

    public void dispense(String slotId, int qty) {
        state.dispense(this, slotId, qty);
    }

    // Internal methods
    public boolean doSelect(String slotId, int qty) {
        return inventoryService.selectProduct(slotId, qty);
    }

    public double doInsertMoney(String slotId, int qty, double amount) {
        return inventoryService.insertMoney(slotId, qty, amount);
    }

    public void doDispense(String slotId, int qty) {
        inventoryService.dispense(slotId, qty);
    }
}

public class VendingMachineApp {
    public static void main(String[] args) {

        Product p1 = new Product("Chocolate", 10);
        Product p2 = new Product("Chips", 20);

        Map<String, Slot> map = new HashMap<>();
        map.put("s1", new Slot("s1", p1, 5));
        map.put("s2", new Slot("s2", p2, 10));

        VendingMachine vm = new VendingMachine(map);

        vm.selectItem("s1", 2);
        vm.insertMoney("s1", 2, 50);
        vm.dispense("s1", 2);
    }
}