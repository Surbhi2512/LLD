package VendingMachine;

/*
===============================================================================
                    VENDING MACHINE LLD (FAANG LEVEL - CASH ONLY)
===============================================================================

Problem Statement
-----------------
Design a vending machine system that:

1. Displays available products
2. Allows user to select product
3. Accepts cash
4. Dispenses product after successful payment
5. Returns change
6. Handles out of stock
7. Allows cancellation + refund

===============================================================================
DESIGN GOALS
===============================================================================

✔ Strong Encapsulation
✔ Clean Object Oriented Design
✔ State Pattern
✔ Single Responsibility Principle
✔ Open for future extensions
✔ Interview Friendly
✔ Production Style Code Quality

===============================================================================
DESIGN PATTERNS USED
===============================================================================

1. State Pattern
   - IdleState
   - ProductSelectedState
   - PaymentCompletedState

2. Strategy Friendly Design
   - Can later add Card / UPI easily

===============================================================================
HIGH LEVEL FLOW
===============================================================================

Idle
 └── selectProduct()

ProductSelected
 ├── insertCash()
 ├── cancel()
 └── enough payment -> PaymentCompleted

PaymentCompleted
 ├── dispense()
 └── reset -> Idle

===============================================================================
*/

import java.util.*;

public class VendingMachineSystem {

    // =========================================================================
    // DOMAIN MODEL
    // =========================================================================

    static class Product {
        private final String name;
        private final int price; // in rupees

        public Product(String name, int price) {
            this.name = name;
            this.price = price;
        }

        public String getName() {
            return name;
        }

        public int getPrice() {
            return price;
        }
    }

    // =========================================================================

    static class Slot {
        private final String code;
        private final Product product;
        private int quantity;

        public Slot(String code, Product product, int quantity) {
            this.code = code;
            this.product = product;
            this.quantity = quantity;
        }

        public String getCode() {
            return code;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public boolean isAvailable() {
            return quantity > 0;
        }

        public void decrementStock() {
            if (quantity <= 0) {
                throw new IllegalStateException("No stock available");
            }
            quantity--;
        }
    }

    // =========================================================================
    // INVENTORY SERVICE
    // =========================================================================

    static class InventoryService {

        private final Map<String, Slot> slots = new LinkedHashMap<>();

        public void addSlot(Slot slot) {
            slots.put(slot.getCode(), slot);
        }

        public Optional<Slot> findSlot(String code) {
            return Optional.ofNullable(slots.get(code));
        }

        public void displayProducts() {
            System.out.println("\n================ AVAILABLE PRODUCTS ================");

            for (Slot slot : slots.values()) {
                System.out.printf(
                        "%-3s | %-12s | Price: ₹%-3d | Qty: %d%n",
                        slot.getCode(),
                        slot.getProduct().getName(),
                        slot.getProduct().getPrice(),
                        slot.getQuantity()
                );
            }

            System.out.println("====================================================\n");
        }
    }

    // =========================================================================
    // TRANSACTION CONTEXT
    // =========================================================================

    static class Transaction {

        private Slot selectedSlot;
        private int insertedAmount;

        public void selectSlot(Slot slot) {
            this.selectedSlot = slot;
        }

        public Slot getSelectedSlot() {
            validateSelection();
            return selectedSlot;
        }

        public void addMoney(int amount) {
            insertedAmount += amount;
        }

        public int getProductPrice() {
            validateSelection();
            return selectedSlot.getProduct().getPrice();
        }

        public int getPendingAmount() {
            return Math.max(0, getProductPrice() - insertedAmount);
        }

        public boolean isPaymentComplete() {
            return insertedAmount >= getProductPrice();
        }

        public int getChangeAmount() {
            return insertedAmount - getProductPrice();
        }

        public int refundAmount() {
            int refund = insertedAmount;
            insertedAmount = 0;
            selectedSlot = null;
            return refund;
        }

        public void clear() {
            insertedAmount = 0;
            selectedSlot = null;
        }

        private void validateSelection() {
            if (selectedSlot == null) {
                throw new IllegalStateException("No product selected");
            }
        }
    }

    // =========================================================================
    // STATE PATTERN
    // =========================================================================

    interface State {

        void selectProduct(VendingMachine machine, String code);

        void insertCash(VendingMachine machine, int amount);

        void dispense(VendingMachine machine);

        void cancel(VendingMachine machine);
    }

    // =========================================================================
    // IDLE STATE
    // =========================================================================

    static class IdleState implements State {

        @Override
        public void selectProduct(VendingMachine machine, String code) {

            Optional<Slot> slotOptional = machine.getInventory().findSlot(code);

            if (slotOptional.isEmpty()) {
                System.out.println("Invalid product code.");
                return;
            }

            Slot slot = slotOptional.get();

            if (!slot.isAvailable()) {
                System.out.println("Selected product is out of stock.");
                return;
            }

            machine.selectSlot(slot);

            System.out.println("Selected Product : " + slot.getProduct().getName());
            System.out.println("Price            : ₹" + slot.getProduct().getPrice());

            machine.changeState(new ProductSelectedState());
        }

        @Override
        public void insertCash(VendingMachine machine, int amount) {
            System.out.println("Please select product first.");
        }

        @Override
        public void dispense(VendingMachine machine) {
            System.out.println("Please select product first.");
        }

        @Override
        public void cancel(VendingMachine machine) {
            System.out.println("No active transaction.");
        }
    }

    // =========================================================================
    // PRODUCT SELECTED STATE
    // =========================================================================

    static class ProductSelectedState implements State {

        @Override
        public void selectProduct(VendingMachine machine, String code) {
            System.out.println("Product already selected.");
        }

        @Override
        public void insertCash(VendingMachine machine, int amount) {

            machine.addCash(amount);

            System.out.println("Inserted: ₹" + amount);

            if (machine.isPaymentComplete()) {
                System.out.println("Payment completed.");
                machine.changeState(new PaymentCompletedState());
            } else {
                System.out.println("Pending amount: ₹" + machine.getPendingAmount());
            }
        }

        @Override
        public void dispense(VendingMachine machine) {
            System.out.println("Please complete payment first.");
        }

        @Override
        public void cancel(VendingMachine machine) {

            int refund = machine.cancelAndRefund();

            System.out.println("Transaction cancelled.");
            System.out.println("Refund returned: ₹" + refund);

            machine.changeState(new IdleState());
        }
    }

    // =========================================================================
    // PAYMENT COMPLETED STATE
    // =========================================================================

    static class PaymentCompletedState implements State {

        @Override
        public void selectProduct(VendingMachine machine, String code) {
            System.out.println("Current transaction in progress.");
        }

        @Override
        public void insertCash(VendingMachine machine, int amount) {
            System.out.println("Payment already completed.");
        }

        @Override
        public void dispense(VendingMachine machine) {

            Slot slot = machine.getSelectedSlot();

            slot.decrementStock();

            System.out.println("Dispensing: " + slot.getProduct().getName());

            int change = machine.getChangeAmount();

            if (change > 0) {
                System.out.println("Returning change: ₹" + change);
            }

            machine.completeTransaction();
            machine.changeState(new IdleState());
        }

        @Override
        public void cancel(VendingMachine machine) {

            int refund = machine.cancelAndRefund();

            System.out.println("Transaction cancelled.");
            System.out.println("Refund returned: ₹" + refund);

            machine.changeState(new IdleState());
        }
    }

    // =========================================================================
    // MAIN VENDING MACHINE
    // =========================================================================

    static class VendingMachine {

        private final InventoryService inventory;
        private final Transaction transaction;
        private State currentState;

        public VendingMachine() {
            this.inventory = new InventoryService();
            this.transaction = new Transaction();
            this.currentState = new IdleState();
        }

        // ---------------- Public APIs ----------------

        public void displayProducts() {
            inventory.displayProducts();
        }

        public void addSlot(String code, Product product, int quantity) {
            inventory.addSlot(new Slot(code, product, quantity));
        }

        public void selectProduct(String code) {
            currentState.selectProduct(this, code);
        }

        public void insertCash(int amount) {
            currentState.insertCash(this, amount);
        }

        public void dispense() {
            currentState.dispense(this);
        }

        public void cancel() {
            currentState.cancel(this);
        }

        // ---------------- Internal Behaviors ----------------

        private InventoryService getInventory() {
            return inventory;
        }

        private void changeState(State state) {
            this.currentState = state;
        }

        private void selectSlot(Slot slot) {
            transaction.selectSlot(slot);
        }

        private void addCash(int amount) {
            transaction.addMoney(amount);
        }

        private boolean isPaymentComplete() {
            return transaction.isPaymentComplete();
        }

        private int getPendingAmount() {
            return transaction.getPendingAmount();
        }

        private Slot getSelectedSlot() {
            return transaction.getSelectedSlot();
        }

        private int getChangeAmount() {
            return transaction.getChangeAmount();
        }

        private int cancelAndRefund() {
            return transaction.refundAmount();
        }

        private void completeTransaction() {
            transaction.clear();
        }
    }

    // =========================================================================
    // DRIVER CODE
    // =========================================================================

    public static void main(String[] args) {

        VendingMachine machine = new VendingMachine();

        machine.addSlot("A1", new Product("Coke", 40), 5);
        machine.addSlot("A2", new Product("Pepsi", 35), 3);
        machine.addSlot("B1", new Product("Chips", 20), 4);
        machine.addSlot("B2", new Product("Chocolate", 25), 2);

        machine.displayProducts();

        // =====================================================
        // FLOW 1 : Buy Coke
        // =====================================================

        machine.selectProduct("A1");
        machine.insertCash(10);
        machine.insertCash(20);
        machine.insertCash(20);
        machine.dispense();

        // =====================================================
        // FLOW 2 : Cancel transaction
        // =====================================================

        machine.selectProduct("B2");
        machine.insertCash(10);
        machine.cancel();

        // =====================================================
        // FLOW 3 : Show inventory again
        // =====================================================

        machine.displayProducts();
    }
}
