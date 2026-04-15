//package GPT;
//
//import java.math.BigDecimal;
//import java.util.*;
//
///*
//=========================================================
//TESCO INTERVIEW-GRADE PROMOTION ENGINE
//(Refactored from your original code)
//=========================================================
//
//CHANGES MADE ON TOP OF YOUR DESIGN
//
//CHANGE 1:
//Retained Chain of Responsibility pattern.
//
//CHANGE 2:
//Cart is input only.
//Bill stores subtotal / discounts / final amount.
//
//CHANGE 3:
//Corrected Buy 2 Get 1 logic.
//
//CHANGE 4:
//Category discount applies only on category subtotal.
//
//CHANGE 5:
//Added BasketOfferEngine
//
//CHANGE 6:
//Added applied offers tracking.
//
//=========================================================
//*/
//
//enum Category {
//    GROCERIES, ELECTRONICS, MAKEUP
//}
//
///* =====================================
//   PRODUCT
//===================================== */
//
//class Product {
//
//    private String id;
//    private String name;
//    private BigDecimal price;
//    private Category category;
//
//    public Product(String id,
//                   String name,
//                   BigDecimal price,
//                   Category category) {
//        this.id = id;
//        this.name = name;
//        this.price = price;
//        this.category = category;
//    }
//
//    public String getId() {
//        return id;
//    }
//
//    public String getName() {
//        return name;
//    }
//
//    public BigDecimal getPrice() {
//        return price;
//    }
//
//    public Category getCategory() {
//        return category;
//    }
//}
//
///* =====================================
//   CART ITEM
//===================================== */
//
//class CartItem {
//
//    private Product product;
//    private int quantity;
//
//    public CartItem(Product product,
//                    int quantity) {
//        this.product = product;
//        this.quantity = quantity;
//    }
//
//    public Product getProduct() {
//        return product;
//    }
//
//    public int getQuantity() {
//        return quantity;
//    }
//
//    public void addQuantity(int qty) {
//        this.quantity += qty;
//    }
//}
//
///* =====================================
//   CART
//===================================== */
//
//class Cart {
//
//    private Map<String, CartItem> items =
//            new HashMap<>();
//
//    public void addToCart(Product product,
//                          int quantity) {
//
//        String id = product.getId();
//
//        if (items.containsKey(id)) {
//            items.get(id).addQuantity(quantity);
//        } else {
//            items.put(id,
//                    new CartItem(product,
//                            quantity));
//        }
//    }
//
//    public Collection<CartItem> getItems() {
//        return items.values();
//    }
//
//    public BigDecimal getSubtotal() {
//
//        BigDecimal total =
//                BigDecimal.ZERO;
//
//        for (CartItem item : items.values()) {
//
//            BigDecimal lineTotal =
//                    item.getProduct()
//                            .getPrice()
//                            .multiply(
//                                    BigDecimal.valueOf(
//                                            item.getQuantity()
//                                    )
//                            );
//
//            total = total.add(lineTotal);
//        }
//
//        return total;
//    }
//
//    public void display() {
//
//        System.out.println(
//                "Cart Items:"
//        );
//
//        for (CartItem item : items.values()) {
//
//            System.out.println(
//                    item.getProduct().getName()
//                            + " x "
//                            + item.getQuantity()
//            );
//        }
//    }
//}
//
///* =====================================
//   BILL
//===================================== */
//
//class Bill {
//
//    BigDecimal subtotal;
//    BigDecimal totalDiscount;
//    BigDecimal finalAmount;
//
//    List<String> appliedOffers =
//            new ArrayList<>();
//
//    public Bill(BigDecimal subtotal) {
//        this.subtotal = subtotal;
//        this.totalDiscount =
//                BigDecimal.ZERO;
//        this.finalAmount = subtotal;
//    }
//
//    public void addDiscount(
//            String reason,
//            BigDecimal amount) {
//
//        if (amount.compareTo(
//                BigDecimal.ZERO) <= 0) {
//            return;
//        }
//
//        totalDiscount =
//                totalDiscount.add(amount);
//
//        finalAmount =
//                finalAmount.subtract(amount);
//
//        appliedOffers.add(
//                reason + " : " + amount
//        );
//    }
//
//    public void printBill() {
//
//        System.out.println(
//                "Subtotal = " + subtotal
//        );
//
//        System.out.println(
//                "Discounts:"
//        );
//
//        for (String offer :
//                appliedOffers) {
//            System.out.println(offer);
//        }
//
//        System.out.println(
//                "Total Discount = "
//                        + totalDiscount
//        );
//
//        System.out.println(
//                "Final Amount = "
//                        + finalAmount
//        );
//    }
//}
//
///* =====================================
//   CHAIN OF RESPONSIBILITY
//===================================== */
//
//interface DiscountEngine {
//
//    void apply(Cart cart, Bill bill);
//
//    void setNext(
//            DiscountEngine next
//    );
//}
//
//abstract class BaseDiscountEngine
//        implements DiscountEngine {
//
//    private DiscountEngine next;
//
//    public void setNext(
//            DiscountEngine next) {
//        this.next = next;
//    }
//
//    public void forward(
//            Cart cart,
//            Bill bill) {
//
//        if (next != null) {
//            next.apply(cart, bill);
//        }
//    }
//}
//
///* =====================================
//   PRODUCT OFFER
//   Buy 2 Get 1 Free for Milk
//===================================== */
//
//class ProductOfferEngine
//        extends BaseDiscountEngine {
//
//    public void apply(
//            Cart cart,
//            Bill bill) {
//
//        for (CartItem item :
//                cart.getItems()) {
//
//            if (item.getProduct()
//                    .getName()
//                    .equalsIgnoreCase(
//                            "Milk")) {
//
//                int freeItems =
//                        item.getQuantity() / 3;
//
//                BigDecimal discount =
//                        item.getProduct()
//                                .getPrice()
//                                .multiply(
//                                        BigDecimal.valueOf(
//                                                freeItems
//                                        )
//                                );
//
//                bill.addDiscount(
//                        "Buy2Get1 Milk",
//                        discount
//                );
//            }
//        }
//
//        forward(cart, bill);
//    }
//}
//
///* =====================================
//   CATEGORY OFFER
//   10% off groceries only
//===================================== */
//
//class CategoryOfferEngine
//        extends BaseDiscountEngine {
//
//    public void apply(
//            Cart cart,
//            Bill bill) {
//
//        BigDecimal groceryTotal =
//                BigDecimal.ZERO;
//
//        for (CartItem item :
//                cart.getItems()) {
//
//            if (item.getProduct()
//                    .getCategory()
//                    == Category.GROCERIES) {
//
//                BigDecimal line =
//                        item.getProduct()
//                                .getPrice()
//                                .multiply(
//                                        BigDecimal.valueOf(
//                                                item.getQuantity()
//                                        )
//                                );
//
//                groceryTotal =
//                        groceryTotal.add(line);
//            }
//        }
//
//        BigDecimal discount =
//                groceryTotal.multiply(
//                        new BigDecimal("0.10")
//                );
//
//        bill.addDiscount(
//                "10% Grocery Discount",
//                discount
//        );
//
//        forward(cart, bill);
//    }
//}
//
///* =====================================
//   BASKET OFFER
//===================================== */
//
//class BasketOfferEngine
//        extends BaseDiscountEngine {
//
//    public void apply(
//            Cart cart,
//            Bill bill) {
//
//        if (bill.subtotal.compareTo(
//                new BigDecimal("500")
//        ) > 0) {
//
//            bill.addDiscount(
//                    "Basket > 500",
//                    new BigDecimal("50")
//            );
//        }
//
//        forward(cart, bill);
//    }
//}
//
///* =====================================
//   MAIN
//===================================== */
//
//public class PromotionEngine {
//
//    public static void main(
//            String[] args) {
//
//        Product milk =
//                new Product(
//                        "1",
//                        "Milk",
//                        new BigDecimal("100"),
//                        Category.GROCERIES
//                );
//
//        Product phone =
//                new Product(
//                        "2",
//                        "Phone",
//                        new BigDecimal("1000"),
//                        Category.ELECTRONICS
//                );
//
//        Product soap =
//                new Product(
//                        "3",
//                        "Soap",
//                        new BigDecimal("50"),
//                        Category.GROCERIES
//                );
//
//        Cart cart = new Cart();
//
//        cart.addToCart(milk, 3);
//        cart.addToCart(phone, 1);
//        cart.addToCart(soap, 2);
//
//        cart.display();
//
//        Bill bill =
//                new Bill(
//                        cart.getSubtotal()
//                );
//
//        DiscountEngine d1 =
//                new ProductOfferEngine();
//
//        DiscountEngine d2 =
//                new CategoryOfferEngine();
//
//        DiscountEngine d3 =
//                new BasketOfferEngine();
//
//        d1.setNext(d2);
//        d2.setNext(d3);
//
//        d1.apply(cart, bill);
//
//        System.out.println();
//        bill.printBill();
//    }
//}
