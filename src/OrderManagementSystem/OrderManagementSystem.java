package OrderManagementSystem;

/*
Order -> orderId, userId, list of items, time, amount, status,
create order
cancel order
make payment
track order
update order during fulfilment
refund
view all order
filter order by status
 */

import java.time.LocalTime;
import java.util.*;

enum OrderStatus {
     CREATED, PAID, CONFIRMED, PACKED, SHIPPED, DELIVERED, CANCELLED, REFUNDED;
}

class Order {
    String orderID;
    String customerID;
    Map<String, OrderItem> items;
    LocalTime orderTime;
    OrderStatus status;
    double orderAmount;

    public Order(String orderID, String customerID, Map<String, OrderItem> items) {
        this.orderID = orderID;
        this.customerID = customerID;
        this.items = items;
        this.orderTime = LocalTime.now();
        this.status = OrderStatus.CREATED;
    }

    public String getOrderID() {
        return orderID;
    }

    public String getCustomerID() {
        return customerID;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void setOrderAmount(double orderAmount) {
        this.orderAmount = orderAmount;
    }

    public double getOrderAmount() {
        return orderAmount;
    }
}

class OrderService {
    Map<String, Order> orders;

    public OrderService() {
        this.orders = new HashMap<>();
    }

    public Order createOrder(String customerID, List<OrderItem> items) {
        String orderId = UUID.randomUUID().toString();
        Map<String, OrderItem> orderMap = new HashMap<>();
        for(OrderItem orderItem : items) {
            orderMap.put(orderItem.getItem().getItemID(), orderItem);
        }
        Order order = new Order(orderId, customerID, orderMap);
        orders.put(orderId, order);
        return order;
    }
    
    public void payOrder(String orderId, double orderAmount) {
        Order order = orders.get(orderId);
        order.setOrderAmount(orderAmount);
        order.setStatus(OrderStatus.PAID);
    }

    public void cancelOrder(String orderId) {
        Order order = orders.get(orderId);
        order.setStatus(OrderStatus.CANCELLED);
    }

    public void shipOrder(String orderId) {
        Order order = orders.get(orderId);
        order.setStatus(OrderStatus.SHIPPED);
    }

    public double refundOrder(String orderId) {
        Order order = orders.get(orderId);
        order.setStatus(OrderStatus.REFUNDED);
        return order.getOrderAmount();
    }

    public void deliverOrder(String orderId) {
        Order order = orders.get(orderId);
        order.setStatus(OrderStatus.DELIVERED);
    }

    public OrderStatus trackOrder(String orderId) {
        Order order = orders.get(orderId);
        return order.getStatus();
    }
}

class Item {
    String itemID;
    String itemName;
    double price;

    public Item(String itemID, String itemName, double price) {
        this.itemID = itemID;
        this.itemName = itemName;
        this.price = price;
    }

    public String getItemID() {
        return itemID;
    }

    public String getItemName() {
        return itemName;
    }
}

class OrderItem {
    Item item;
    int quantity;

    public OrderItem(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public Item getItem() {
        return item;
    }
}

interface OrderState {
    void placeOrder(OrderStateService context, List<OrderItem> items, String userId);
    void payOrder(OrderStateService context, double amount);
    void shipOrder(OrderStateService context, String orderId);
    void cancelOrder(OrderStateService context, String orderId);
    void refundOrder(OrderStateService context, String orderId);
    void trackOrder(OrderStateService context, String orderId);
    void deliverOrder(OrderStateService context, String orderId);
}

abstract class BaseOrderState implements OrderState {

    public void trackOrder(OrderStateService context, String orderId) {
        OrderService orderService = context.getOrderService();
        System.out.println(orderService.trackOrder(orderId));
    }
}

class PlaceOrderState extends BaseOrderState {

    @Override
    public void placeOrder(OrderStateService context, List<OrderItem> items, String userId) {
        OrderService orderService = context.getOrderService();
        Order order = orderService.createOrder(userId, items);
        context.setCurrentOrderId(order.getOrderID());
        System.out.println("Order placed successfully");
        context.setOrderState(new PaymentPendingState());
    }

    @Override
    public void payOrder(OrderStateService context, double amount) {
        System.out.println("Order not placed yet");
    }

    @Override
    public void shipOrder(OrderStateService context, String orderId) {
        System.out.println("Order not placed yet");
    }

    @Override
    public void cancelOrder(OrderStateService context, String orderId) {
        System.out.println("Order not placed yet");
    }

    @Override
    public void refundOrder(OrderStateService context, String orderId) {
        System.out.println("Order not placed yet");
    }

    @Override
    public void deliverOrder(OrderStateService context, String orderId) {
        System.out.println("Order not placed yet");
    }
}

class PaymentPendingState extends BaseOrderState {

    @Override
    public void placeOrder(OrderStateService context, List<OrderItem> items, String userId) {
        System.out.println("Order already placed");
    }

    @Override
    public void payOrder(OrderStateService context, double amount) {
        OrderService orderService = context.getOrderService();
        String orderId = context.getCurrentOrderId();
        orderService.payOrder(orderId, amount);
        System.out.println("Order paid for successfully");
        context.setOrderState(new PaidState());
    }

    @Override
    public void shipOrder(OrderStateService context, String orderId) {
        System.out.println("Order not paid yet");
    }

    @Override
    public void cancelOrder(OrderStateService context, String orderId) {
        System.out.println("Order not confirmed yet");
    }

    @Override
    public void refundOrder(OrderStateService context, String orderId) {
        System.out.println("Order not confirmed yet");
    }

    @Override
    public void deliverOrder(OrderStateService context, String orderId) {
        System.out.println("Order not confirmed yet");
    }
}

class PaidState extends BaseOrderState {

    @Override
    public void placeOrder(OrderStateService context, List<OrderItem> items, String userId) {
        System.out.println("Order already placed");
    }

    @Override
    public void payOrder(OrderStateService context, double amount) {
        System.out.println("Already paid for given order");
    }

    @Override
    public void shipOrder(OrderStateService context, String orderId) {
        OrderService orderService = context.getOrderService();
        orderService.shipOrder(orderId);
        System.out.println("Order shipped successfully");
        context.setOrderState(new OrderShippedState());
    }

    @Override
    public void cancelOrder(OrderStateService context, String orderId) {
        OrderService orderService = context.getOrderService();
        Order order = orderService.orders.get(orderId);
        orderService.cancelOrder(orderId);
        context.setOrderState(new CancelledOrderState());
    }

    @Override
    public void refundOrder(OrderStateService context, String orderId) {
        System.out.println("Order not cancelled yet");
    }

    @Override
    public void deliverOrder(OrderStateService context, String orderId) {
        System.out.println("Order not shipped yet");
    }
}

class OrderShippedState extends BaseOrderState {

    @Override
    public void placeOrder(OrderStateService context, List<OrderItem> items, String userId) {
        System.out.println("Order already placed");
    }

    @Override
    public void payOrder(OrderStateService context, double amount) {
        System.out.println("Already paid for given order");
    }

    @Override
    public void shipOrder(OrderStateService context, String orderId) {
        System.out.println("Order already shipped");
    }

    @Override
    public void cancelOrder(OrderStateService context, String orderId) {
        OrderService orderService = context.getOrderService();
        orderService.cancelOrder(orderId);
        System.out.println("Order cancelled successfully");
        context.setOrderState(new CancelledOrderState());
    }

    @Override
    public void refundOrder(OrderStateService context, String orderId) {
        System.out.println("Order not cancelled");
    }

    @Override
    public void deliverOrder(OrderStateService context, String orderId) {
        OrderService orderService = context.getOrderService();
        orderService.deliverOrder(orderId);
        System.out.println("Order delivered successfully");
    }
}

class CancelledOrderState extends BaseOrderState {

    @Override
    public void placeOrder(OrderStateService context, List<OrderItem> items, String userId) {
        System.out.println("Order already placed");
    }

    @Override
    public void payOrder(OrderStateService context, double amount) {
        System.out.println("Order already cancelled");
    }

    @Override
    public void shipOrder(OrderStateService context, String orderId) {
        System.out.println("Order already cancelled");
    }

    @Override
    public void cancelOrder(OrderStateService context, String orderId) {
        System.out.println("Order already cancelled");
    }

    @Override
    public void refundOrder(OrderStateService context, String orderId) {
        OrderService orderService = context.getOrderService();
        orderService.refundOrder(orderId);
        System.out.println("Order refunded successfully");
    }

    @Override
    public void deliverOrder(OrderStateService context, String orderId) {
        System.out.println("Order already cancelled");
    }
}


class OrderStateService {
    OrderService orderService;
    OrderState orderState;
    String currentOrderId;

    public OrderStateService() {
        this.orderState = new PlaceOrderState();
        this.orderService = new OrderService();
    }

    public void setOrderState(OrderState orderState) {
        this.orderState = orderState;
    }

    public String getCurrentOrderId() {
        return currentOrderId;
    }

    public void setCurrentOrderId(String currentOrderId) {
        this.currentOrderId = currentOrderId;
    }

    public OrderService getOrderService() {
        return orderService;
    }

    //public methods

    public void placeOrder(List<OrderItem> items, String userId) {
        orderState.placeOrder(this, items, userId);
    }

    public void payOrder(double amount) {
        orderState.payOrder(this, amount);
    }

    public void shipOrder(String orderId) {
        orderState.shipOrder(this, orderId);
    }

    public void cancelOrder(String orderId) {
        orderState.cancelOrder(this, orderId);
    }

    public void deliverOrder(String orderId) {
        orderState.deliverOrder(this, orderId);
    }

    public void refundOrder(String orderId) {
        orderState.refundOrder(this, orderId);
    }

    public void trackOrder(String orderId) {
        orderState.trackOrder(this, orderId);
    }
}


public class OrderManagementSystem {

    public static void main(String[] args) {
        OrderItem orderItem = new OrderItem(new Item("1", "Milk", 100), 2);
        OrderItem orderItem2 = new OrderItem(new Item("2", "Curd", 50), 3);
        List<OrderItem> items = new ArrayList<OrderItem>();
        items.add(orderItem);
        items.add(orderItem2);

        OrderStateService orderStateService = new OrderStateService();

        orderStateService.placeOrder(items, "101");
        System.out.println(orderStateService.getCurrentOrderId());
        orderStateService.trackOrder("101");
        orderStateService.payOrder(500);
        orderStateService.shipOrder(orderStateService.getCurrentOrderId());
        orderStateService.deliverOrder(orderStateService.getCurrentOrderId());
    }
}

/////// GPT

//package OrderManagementSystem;
//
//import java.time.LocalDateTime;
//import java.util.*;
//
///*
//=========================================================
//REFINED ORDER MANAGEMENT SYSTEM
//(Improved version of your code)
//=========================================================
//
//MAJOR CHANGES
//
//1. State moved inside Order (per-order state)
//2. Removed global currentOrderId / global workflow issue
//3. Order amount auto-calculated from items
//4. Better encapsulation
//5. DeliveredState added
//6. OrderService acts as repository + business layer
//7. Cleaner APIs
//
//=========================================================
//*/
//
//enum OrderStatus {
//    CREATED,
//    PAID,
//    SHIPPED,
//    DELIVERED,
//    CANCELLED,
//    REFUNDED
//}
//
///* =====================================================
//   ITEM
//===================================================== */
//
//class Item {
//    private String itemId;
//    private String itemName;
//    private double price;
//
//    public Item(String itemId, String itemName, double price) {
//        this.itemId = itemId;
//        this.itemName = itemName;
//        this.price = price;
//    }
//
//    public String getItemId() {
//        return itemId;
//    }
//
//    public String getItemName() {
//        return itemName;
//    }
//
//    public double getPrice() {
//        return price;
//    }
//}
//
///* =====================================================
//   ORDER ITEM
//===================================================== */
//
//class OrderItem {
//    private Item item;
//    private int quantity;
//
//    public OrderItem(Item item, int quantity) {
//        this.item = item;
//        this.quantity = quantity;
//    }
//
//    public Item getItem() {
//        return item;
//    }
//
//    public int getQuantity() {
//        return quantity;
//    }
//
//    public double getTotalPrice() {
//        return item.getPrice() * quantity;
//    }
//}
//
///* =====================================================
//   STATE PATTERN
//===================================================== */
//
//interface OrderState {
//    void pay(Order order);
//    void ship(Order order);
//    void deliver(Order order);
//    void cancel(Order order);
//    void refund(Order order);
//}
//
///* =====================================================
//   CREATED STATE
//===================================================== */
//
//class CreatedState implements OrderState {
//
//    public void pay(Order order) {
//        order.setStatus(OrderStatus.PAID);
//        order.setState(new PaidState());
//        System.out.println("Payment successful.");
//    }
//
//    public void ship(Order order) {
//        System.out.println("Cannot ship before payment.");
//    }
//
//    public void deliver(Order order) {
//        System.out.println("Cannot deliver before shipping.");
//    }
//
//    public void cancel(Order order) {
//        order.setStatus(OrderStatus.CANCELLED);
//        order.setState(new CancelledState());
//        System.out.println("Order cancelled.");
//    }
//
//    public void refund(Order order) {
//        System.out.println("Refund not allowed.");
//    }
//}
//
///* =====================================================
//   PAID STATE
//===================================================== */
//
//class PaidState implements OrderState {
//
//    public void pay(Order order) {
//        System.out.println("Already paid.");
//    }
//
//    public void ship(Order order) {
//        order.setStatus(OrderStatus.SHIPPED);
//        order.setState(new ShippedState());
//        System.out.println("Order shipped.");
//    }
//
//    public void deliver(Order order) {
//        System.out.println("Ship order first.");
//    }
//
//    public void cancel(Order order) {
//        order.setStatus(OrderStatus.CANCELLED);
//        order.setState(new CancelledState());
//        System.out.println("Order cancelled.");
//    }
//
//    public void refund(Order order) {
//        order.setStatus(OrderStatus.REFUNDED);
//        order.setState(new RefundedState());
//        System.out.println("Refund processed.");
//    }
//}
//
///* =====================================================
//   SHIPPED STATE
//===================================================== */
//
//class ShippedState implements OrderState {
//
//    public void pay(Order order) {
//        System.out.println("Already paid.");
//    }
//
//    public void ship(Order order) {
//        System.out.println("Already shipped.");
//    }
//
//    public void deliver(Order order) {
//        order.setStatus(OrderStatus.DELIVERED);
//        order.setState(new DeliveredState());
//        System.out.println("Order delivered.");
//    }
//
//    public void cancel(Order order) {
//        System.out.println("Cannot cancel shipped order.");
//    }
//
//    public void refund(Order order) {
//        System.out.println("Refund after delivery only.");
//    }
//}
//
///* =====================================================
//   DELIVERED STATE
//===================================================== */
//
//class DeliveredState implements OrderState {
//
//    public void pay(Order order) {
//        System.out.println("Already completed.");
//    }
//
//    public void ship(Order order) {
//        System.out.println("Already completed.");
//    }
//
//    public void deliver(Order order) {
//        System.out.println("Already delivered.");
//    }
//
//    public void cancel(Order order) {
//        System.out.println("Cannot cancel delivered order.");
//    }
//
//    public void refund(Order order) {
//        order.setStatus(OrderStatus.REFUNDED);
//        order.setState(new RefundedState());
//        System.out.println("Refund processed.");
//    }
//}
//
///* =====================================================
//   CANCELLED STATE
//===================================================== */
//
//class CancelledState implements OrderState {
//
//    public void pay(Order order) {
//        System.out.println("Order cancelled.");
//    }
//
//    public void ship(Order order) {
//        System.out.println("Order cancelled.");
//    }
//
//    public void deliver(Order order) {
//        System.out.println("Order cancelled.");
//    }
//
//    public void cancel(Order order) {
//        System.out.println("Already cancelled.");
//    }
//
//    public void refund(Order order) {
//        order.setStatus(OrderStatus.REFUNDED);
//        order.setState(new RefundedState());
//        System.out.println("Refund processed.");
//    }
//}
//
///* =====================================================
//   REFUNDED STATE
//===================================================== */
//
//class RefundedState implements OrderState {
//
//    public void pay(Order order) {
//        System.out.println("Already refunded.");
//    }
//
//    public void ship(Order order) {
//        System.out.println("Already refunded.");
//    }
//
//    public void deliver(Order order) {
//        System.out.println("Already refunded.");
//    }
//
//    public void cancel(Order order) {
//        System.out.println("Already refunded.");
//    }
//
//    public void refund(Order order) {
//        System.out.println("Already refunded.");
//    }
//}
//
///* =====================================================
//   ORDER
//===================================================== */
//
//class Order {
//
//    private String orderId;
//    private String customerId;
//    private List<OrderItem> items;
//    private LocalDateTime createdTime;
//    private double totalAmount;
//
//    private OrderStatus status;
//    private OrderState state;
//
//    public Order(String customerId, List<OrderItem> items) {
//        this.orderId = UUID.randomUUID().toString();
//        this.customerId = customerId;
//        this.items = items;
//        this.createdTime = LocalDateTime.now();
//
//        this.totalAmount = calculateTotal();
//
//        this.status = OrderStatus.CREATED;
//        this.state = new CreatedState();
//    }
//
//    private double calculateTotal() {
//        double total = 0;
//        for (OrderItem item : items) {
//            total += item.getTotalPrice();
//        }
//        return total;
//    }
//
//    public void pay() {
//        state.pay(this);
//    }
//
//    public void ship() {
//        state.ship(this);
//    }
//
//    public void deliver() {
//        state.deliver(this);
//    }
//
//    public void cancel() {
//        state.cancel(this);
//    }
//
//    public void refund() {
//        state.refund(this);
//    }
//
//    public String getOrderId() {
//        return orderId;
//    }
//
//    public OrderStatus getStatus() {
//        return status;
//    }
//
//    public double getTotalAmount() {
//        return totalAmount;
//    }
//
//    public void setStatus(OrderStatus status) {
//        this.status = status;
//    }
//
//    public void setState(OrderState state) {
//        this.state = state;
//    }
//}
//
///* =====================================================
//   ORDER SERVICE
//===================================================== */
//
//class OrderService {
//
//    private Map<String, Order> orders = new HashMap<>();
//
//    public Order createOrder(String customerId, List<OrderItem> items) {
//        Order order = new Order(customerId, items);
//        orders.put(order.getOrderId(), order);
//        return order;
//    }
//
//    public Order getOrder(String orderId) {
//        return orders.get(orderId);
//    }
//
//    public void trackOrder(String orderId) {
//        Order order = getOrder(orderId);
//
//        if (order == null) {
//            System.out.println("Order not found.");
//            return;
//        }
//
//        System.out.println("Order Status: " + order.getStatus());
//    }
//}
//
///* =====================================================
//   MAIN
//===================================================== */
//
//public class OrderManagementSystem {
//
//    public static void main(String[] args) {
//
//        OrderService orderService = new OrderService();
//
//        List<OrderItem> items = new ArrayList<>();
//        items.add(new OrderItem(new Item("1", "Milk", 100), 2));
//        items.add(new OrderItem(new Item("2", "Curd", 50), 3));
//
//        Order order = orderService.createOrder("USER101", items);
//
//        System.out.println("Order ID: " + order.getOrderId());
//        System.out.println("Amount: " + order.getTotalAmount());
//
//        orderService.trackOrder(order.getOrderId());
//
//        order.pay();
//        order.ship();
//        order.deliver();
//
//        orderService.trackOrder(order.getOrderId());
//
//        order.refund();
//
//        orderService.trackOrder(order.getOrderId());
//    }
//}
