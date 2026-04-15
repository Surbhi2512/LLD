//package GPT;
//
///*
//
//Design the Low-Level Design (LLD) for the core backend of an e-commerce platform similar to Amazon shopping app.
//
//Functional Requirements:
//1. Register users
//2. User should be able to search, add to cart, buy
//3. Payment strategies
//
//===========================================================
//CHANGES MADE ON TOP OF YOUR EXISTING DESIGN
//===========================================================
//
//CHANGE 1:
//Fixed InventoryService stock map
//Old: Map<Product, Integer>
//New: Map<String, Integer>
//
//Reason:
//Product object as HashMap key is risky without equals/hashCode.
//
//-----------------------------------------------------------
//
//CHANGE 2:
//Added search APIs in InventoryService
//
//searchByName()
//searchByCategory()
//
//-----------------------------------------------------------
//
//CHANGE 3:
//Improved Cart.addToCart()
//
//If item already exists -> increase quantity
//Else create new item
//
//-----------------------------------------------------------
//
//CHANGE 4:
//Added clearCart() and getItems()
//
//Needed after checkout.
//
//-----------------------------------------------------------
//
//CHANGE 5:
//Added CartService
//
//Maintains per-user carts:
//Map<String, Cart>
//
//Earlier one global cart existed.
//
//-----------------------------------------------------------
//
//CHANGE 6:
//Added Order + OrderService
//
//Needed for completed purchase flow.
//
//-----------------------------------------------------------
//
//CHANGE 7:
//Added ShoppingCartService orchestration
//
//Now links:
//Inventory -> Cart -> Checkout -> Order
//
//-----------------------------------------------------------
//
//CHANGE 8:
//Added main() demo flow
//
//===========================================================
//
//*/
//
//import java.util.*;
//
///* ===========================
//   USER
//=========================== */
//
//class User {
//    String id;
//    String name;
//
//    public User(String id, String name) {
//        this.id = id;
//        this.name = name;
//    }
//
//    public String getId() { return id; }
//
//    public String getName() { return name; }
//}
//
//class UserService {
//    Map<String, User> users = new HashMap<>();
//
//    public void addUser(User user) {
//        users.put(user.getId(), user);
//    }
//
//    public User getUser(String userId) {
//        return users.get(userId);
//    }
//}
//
///* ===========================
//   PRODUCT
//=========================== */
//
//enum PRODUCT_CATEGORY {
//    GROCERIES,
//    ELECTRONICS,
//    COSMETICS
//}
//
//class Product {
//    String id;
//    String name;
//    PRODUCT_CATEGORY category;
//    int price;
//
//    public Product(String id, String name,
//                   PRODUCT_CATEGORY category,
//                   int price) {
//        this.id = id;
//        this.name = name;
//        this.category = category;
//        this.price = price;
//    }
//
//    public String getId() { return id; }
//
//    public String getName() { return name; }
//
//    public int getPrice() { return price; }
//
//    public PRODUCT_CATEGORY getCategory() { return category; }
//}
//
///* ===========================
//   INVENTORY SERVICE
//=========================== */
//
//class InventoryService {
//
//    Map<String, Product> productMap = new HashMap<>();
//
//    // CHANGE 1
//    Map<String, Integer> stockMap = new HashMap<>();
//
//    public void addProduct(Product product, int quantity) {
//        productMap.put(product.getId(), product);
//        stockMap.put(product.getId(), quantity);
//    }
//
//    public Product getProduct(String productId) {
//        return productMap.get(productId);
//    }
//
//    public int getStock(String productId) {
//        return stockMap.getOrDefault(productId, 0);
//    }
//
//    public void reduceStock(String productId, int quantity) {
//        int current = getStock(productId);
//
//        if (current < quantity) {
//            throw new RuntimeException("Insufficient stock");
//        }
//
//        stockMap.put(productId, current - quantity);
//    }
//
//    public void increaseStock(String productId, int quantity) {
//        stockMap.put(productId, getStock(productId) + quantity);
//    }
//
//    // CHANGE 2
//    public List<Product> searchByName(String keyword) {
//        List<Product> result = new ArrayList<>();
//
//        for (Product product : productMap.values()) {
//            if (product.getName().toLowerCase()
//                    .contains(keyword.toLowerCase())) {
//                result.add(product);
//            }
//        }
//
//        return result;
//    }
//
//    public List<Product> searchByCategory(PRODUCT_CATEGORY category) {
//        List<Product> result = new ArrayList<>();
//
//        for (Product product : productMap.values()) {
//            if (product.getCategory() == category) {
//                result.add(product);
//            }
//        }
//
//        return result;
//    }
//}
//
///* ===========================
//   CART
//=========================== */
//
//class CartItem {
//    Product product;
//    int quantity;
//
//    public CartItem(Product product, int quantity) {
//        this.product = product;
//        this.quantity = quantity;
//    }
//
//    public Product getProduct() { return product; }
//
//    public int getQuantity() { return quantity; }
//
//    public void setQuantity(int quantity) {
//        this.quantity = quantity;
//    }
//}
//
//class Cart {
//
//    String userId;
//    Map<String, CartItem> items = new HashMap<>();
//
//    public Cart(String userId) {
//        this.userId = userId;
//    }
//
//    // CHANGE 3
//    public void addToCart(Product product, int quantity) {
//
//        if (items.containsKey(product.getId())) {
//            CartItem item = items.get(product.getId());
//            item.setQuantity(item.getQuantity() + quantity);
//        } else {
//            items.put(product.getId(),
//                    new CartItem(product, quantity));
//        }
//    }
//
//    public void removeFromCart(String productId) {
//        items.remove(productId);
//    }
//
//    public int getCartTotal() {
//
//        int total = 0;
//
//        for (CartItem item : items.values()) {
//            total += item.getQuantity() *
//                    item.getProduct().getPrice();
//        }
//
//        return total;
//    }
//
//    public Collection<CartItem> getItems() {
//        return items.values();
//    }
//
//    // CHANGE 4
//    public void clearCart() {
//        items.clear();
//    }
//
//    public boolean isEmpty() {
//        return items.isEmpty();
//    }
//}
//
///* ===========================
//   CART SERVICE
//=========================== */
//
//// CHANGE 5
//class CartService {
//
//    Map<String, Cart> userCarts = new HashMap<>();
//
//    public Cart getCart(String userId) {
//        userCarts.putIfAbsent(userId, new Cart(userId));
//        return userCarts.get(userId);
//    }
//}
//
///* ===========================
//   PAYMENT STRATEGY
//=========================== */
//
//interface PaymentStrategy {
//    void pay(double amount);
//}
//
//class CreditCardPaymentStrategy implements PaymentStrategy {
//    public void pay(double amount) {
//        System.out.println("Paid " + amount + " via Credit Card");
//    }
//}
//
//class CashPaymentStrategy implements PaymentStrategy {
//    public void pay(double amount) {
//        System.out.println("Paid " + amount + " via Cash");
//    }
//}
//
///* ===========================
//   CHECKOUT SERVICE
//=========================== */
//
//class CheckoutService {
//
//    PaymentStrategy paymentStrategy =
//            new CashPaymentStrategy();
//
//    public void setPaymentStrategy(
//            PaymentStrategy paymentStrategy) {
//        this.paymentStrategy = paymentStrategy;
//    }
//
//    public void pay(int amount) {
//        paymentStrategy.pay(amount);
//    }
//}
//
///* ===========================
//   ORDER
//=========================== */
//
//// CHANGE 6
//class Order {
//
//    String orderId;
//    String userId;
//    int total;
//
//    public Order(String orderId,
//                 String userId,
//                 int total) {
//        this.orderId = orderId;
//        this.userId = userId;
//        this.total = total;
//    }
//
//    public String toString() {
//        return "Order Id = " + orderId +
//                ", User = " + userId +
//                ", Total = " + total;
//    }
//}
//
//class OrderService {
//
//    List<Order> orders = new ArrayList<>();
//
//    public Order createOrder(String userId, int total) {
//
//        Order order = new Order(
//                UUID.randomUUID().toString(),
//                userId,
//                total
//        );
//
//        orders.add(order);
//        return order;
//    }
//}
//
///* ===========================
//   MAIN ORCHESTRATOR
//=========================== */
//
//// CHANGE 7
//class ShoppingCartService {
//
//    InventoryService inventoryService;
//    CartService cartService;
//    CheckoutService checkoutService;
//    OrderService orderService;
//
//    public ShoppingCartService(
//            InventoryService inventoryService,
//            CartService cartService,
//            CheckoutService checkoutService,
//            OrderService orderService) {
//
//        this.inventoryService = inventoryService;
//        this.cartService = cartService;
//        this.checkoutService = checkoutService;
//        this.orderService = orderService;
//    }
//
//    public void addToCart(String userId,
//                          String productId,
//                          int quantity) {
//
//        Product product =
//                inventoryService.getProduct(productId);
//
//        if (product == null) {
//            throw new RuntimeException("Product not found");
//        }
//
//        if (inventoryService.getStock(productId) < quantity) {
//            throw new RuntimeException("Insufficient stock");
//        }
//
//        Cart cart = cartService.getCart(userId);
//        cart.addToCart(product, quantity);
//
//        System.out.println("Added to cart: "
//                + product.getName());
//    }
//
//    public void checkout(String userId) {
//
//        Cart cart = cartService.getCart(userId);
//
//        if (cart.isEmpty()) {
//            throw new RuntimeException("Cart is empty");
//        }
//
//        // validate + deduct stock
//        for (CartItem item : cart.getItems()) {
//
//            inventoryService.reduceStock(
//                    item.getProduct().getId(),
//                    item.getQuantity()
//            );
//        }
//
//        int total = cart.getCartTotal();
//
//        checkoutService.pay(total);
//
//        Order order =
//                orderService.createOrder(userId, total);
//
//        cart.clearCart();
//
//        System.out.println("Checkout Success");
//        System.out.println(order);
//    }
//}
//
///* ===========================
//   MAIN
//=========================== */
//
//public class AmazonApp {
//
//    // CHANGE 8
//    public static void main(String[] args) {
//
//        UserService userService =
//                new UserService();
//
//        InventoryService inventoryService =
//                new InventoryService();
//
//        CartService cartService =
//                new CartService();
//
//        CheckoutService checkoutService =
//                new CheckoutService();
//
//        OrderService orderService =
//                new OrderService();
//
//        ShoppingCartService shoppingService =
//                new ShoppingCartService(
//                        inventoryService,
//                        cartService,
//                        checkoutService,
//                        orderService
//                );
//
//        // Add User
//        userService.addUser(
//                new User("U1", "Prateek")
//        );
//
//        // Add Products
//        inventoryService.addProduct(
//                new Product("P1", "Milk",
//                        PRODUCT_CATEGORY.GROCERIES, 50),
//                10
//        );
//
//        inventoryService.addProduct(
//                new Product("P2", "Soap",
//                        PRODUCT_CATEGORY.COSMETICS, 30),
//                20
//        );
//
//        // Add to cart
//        shoppingService.addToCart("U1", "P1", 2);
//        shoppingService.addToCart("U1", "P2", 3);
//
//        // Payment method
//        checkoutService.setPaymentStrategy(
//                new CreditCardPaymentStrategy()
//        );
//
//        // Checkout
//        shoppingService.checkout("U1");
//    }
//}