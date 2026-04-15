package amazon;

/*

Design the Low-Level Design (LLD) for the core backend of an e-commerce platform similar to Amazon shopping app.

Functional Requirements:
1. Register users
2. User should be able to search, add to cart, buy
3. Payment strategies

 */

import java.util.HashMap;
import java.util.Map;

class User {
    String id;
    String name;

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

enum PRODUCT_CATEGORY {
    GROCERIES, ELECTRONICS, COSMETICS;
}

class UserService {
    Map<String, User> users = new HashMap<>();

    public UserService() {
        this.users = new HashMap<>();
    }

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public void removeUser(String id) {
        users.remove(id);
    }
}

class InventoryService {
    Map<String, Product> productMap;
    Map<Product, Integer> productQuantity;

    public InventoryService() {
        this.productMap = new HashMap<>();
        this.productQuantity = new HashMap<>();
    }

    public void addProduct(Product product, int quantity) {
        productMap.put(product.getId(), product);
        productQuantity.put(product, quantity);
    }

    public void removeProduct(Product product) {
        productMap.remove(product.getId());
    }

    public int getProductStock(Product product) {
        return productQuantity.getOrDefault(product, 0);
    }

    public void addProductQuantity(Product product, int quantity) {
        productQuantity.put(product, productQuantity.getOrDefault(product, 0) + quantity);
    }
}

class Product {
    String id;
    String name;
    PRODUCT_CATEGORY category;
    int price;

    public Product(String id, String name, PRODUCT_CATEGORY category, int price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public int getPrice() {
        return price;
    }

    public String getName() {
        return name;
    }
}

class CartItem {
    Product product;
    int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }
}


class Cart {
    String userId;
    Map<String, CartItem> cart;

    public Cart(String userId) {
        this.userId = userId;
        cart = new HashMap<>();
    }

    public Cart() {
        cart = new HashMap<>();
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void addToCart(Product product, int quantity) {
        CartItem item = new CartItem(product, quantity);
        cart.put(product.getId(), item);
    }

    public void removeFromCart(Product product) {
        CartItem item = cart.get(product.getId());
        cart.remove(product.getId());
    }

    public void addQuantityToCart(Product product, int quantity) {
        CartItem item = cart.get(product.getId());
        int currentQuantity = item.getQuantity();
        item.setQuantity(currentQuantity + quantity);
    }

    public void removeQuantityFromCart(Product product, int quantity) {
        CartItem item = cart.get(product.getId());
        int currentQuantity = item.getQuantity();
        if (quantity <= currentQuantity) {
            item.setQuantity(currentQuantity - quantity);
        } else {
            throw new IllegalArgumentException("Quantity exceeds maximum quantity");
        }
    }

    public int getCartTotal() {
        int total = 0;
        for (CartItem item : cart.values()) {
            int itemPrice = item.getProduct().getPrice();
            total = total + (item.getQuantity() * itemPrice);
        }
        return total;
    }
}

interface PaymentStrategy {
    void pay(double amount);
}

class CreditCardPaymentStrategy implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Credit card payment is about " + amount + " rupees");
    }
}

class CashPaymentStrategy implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Cash payment is about " + amount + " rupees");
    }
}

class CheckoutService {
    PaymentStrategy paymentStrategy;

    public CheckoutService() {
        this.paymentStrategy = new CashPaymentStrategy();
    }

    public void updatePaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public void checkoutAndPay(double amount) {
        paymentStrategy.pay(amount);
    }
}

class ShoppingCartService {
    InventoryService inventoryService;
    Cart cart;
    CheckoutService checkoutService;

    public ShoppingCartService() {
        this.inventoryService = new InventoryService();
        this.cart = new Cart();
        this.checkoutService = new CheckoutService();
    }


}


public class AmazonApp {
}
