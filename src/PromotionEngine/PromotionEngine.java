package PromotionEngine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

enum Category {
    GROCERIES, ELECTRONICS, MAKEUP;
}

class Product {
    private String id;
    private String name;
    private double price;
    private Category category;

    public Product(String id, String name, double price, Category category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public double getPrice() {
        return price;
    }

    public Category getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }
}

class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}

class Cart {
    Map<String, CartItem> cartItems;
    double cartAmount;
    public Cart() {
        this.cartItems = new HashMap<>();
        this.cartAmount = 0;
    }

    public void displayCartItems() {
        System.out.println("Cart state:");
        for (CartItem cartItem : cartItems.values()) {
            int quantity = cartItem.getQuantity();
            System.out.println("Product: " + cartItem.getProduct().getName() + " Quantity: " + quantity);
        }
    }

    public void addToCart(CartItem cartItem) {
        String productId = cartItem.getProduct().getId();
        cartItems.put(productId, cartItem);
        cartAmount += cartItem.getQuantity() * cartItem.getProduct().getPrice();
    }

    public double getTotalPrice() {
        return cartAmount;
    }

    public void setCartAmount(double cartAmount) {
        this.cartAmount = cartAmount;
    }

    public Map<String, CartItem> getCartItems() {
        return cartItems;
    }

    public void applyOffers(DiscountEngine discountEngine) {
        discountEngine.handle(this);
    }
}



interface DiscountEngine {
    void handle(Cart cart);
    void setNext(DiscountEngine next);
}

abstract class BaseDiscountEngine implements DiscountEngine {
    DiscountEngine nextDiscountEngine;

    public void setNext(DiscountEngine next) {
        this.nextDiscountEngine = next;
    }

    public void forward(Cart cart) {
        if(nextDiscountEngine != null) {
            nextDiscountEngine.handle(cart);
        }
    }

}

class ProductOfferEngine extends BaseDiscountEngine {

    @Override
    public void handle(Cart cart) {
        Map<String, CartItem> cartItems = cart.getCartItems();

        for(String id: cartItems.keySet()) {
            CartItem currentItem = cartItems.get(id);
            int quantity = currentItem.getQuantity();
            if(quantity > 2) {
                currentItem.setQuantity(quantity + 1);
                cartItems.put(id, currentItem);
            }
        }
        forward(cart);
    }
}

class CategoryOfferEngine extends BaseDiscountEngine {

    @Override
    public void handle(Cart cart) {
        Map<String, CartItem> cartItems = cart.getCartItems();
        double amount = cart.getTotalPrice();

        for(String id: cartItems.keySet()) {
            CartItem currentItem = cartItems.get(id);
            Category category = currentItem.getProduct().getCategory();
            if(category == Category.GROCERIES) {
                cart.setCartAmount(0.9 * amount);
                break;
            }
        }
        forward(cart);
    }
}

class BasketOfferEngine extends BaseDiscountEngine {

    @Override
    public void handle(Cart cart) {

    }
}

class CouponOfferEngine extends BaseDiscountEngine {

    @Override
    public void handle(Cart cart) {

    }
}

public class PromotionEngine {
    public static void main(String[] args) {
        Product product = new Product("1", "Milk", 100, Category.GROCERIES);
        Product product2 = new Product("2", "Phone", 1000, Category.ELECTRONICS);

        Cart cart = new Cart();
        cart.addToCart(new CartItem(product, 3));
        cart.addToCart(new CartItem(product2, 2));
        cart.displayCartItems();

        System.out.println(cart.getTotalPrice());

        DiscountEngine productOfferEngine = new ProductOfferEngine();
        DiscountEngine categoryOfferEngine = new CategoryOfferEngine();

        productOfferEngine.setNext(categoryOfferEngine);
        cart.applyOffers(productOfferEngine);

        cart.displayCartItems();
        System.out.println(cart.getTotalPrice());

    }

}
