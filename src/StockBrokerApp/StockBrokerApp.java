package StockBrokerApp;

/*
Create a stock broker Application
Requirements:

Add/Register users to the stock exchange system.
Add stock to the stock exchange system.
Each user should have a stock holding list(stock, price, qty) & balance.
Users should be able to add balance to their account.
Users should be able to buy/sell multiple stocks.
Users should be able to check past successful trading
Features:

Traders place Buy and Sell orders for a stock indicating the price and quantity.
Each order gets entered into the exchange’s order-book and remains there until it is matched. Order matching is attempted whenever a new order is added.
The exchange follows a FirstInFirstOut Price-Time order-matching rule, which states that: “The first order in the order-book at a price level is
the first order matched. All orders at the same price level are filled according to time priority”.
The exchange works like a market where lower selling prices and higher buying prices get priority.
A trade is executed when a buy price is greater than or equal to a sell price.
The trade is recorded at the price of the sell order regardless of the price of the buy order.
 */

import java.time.LocalTime;
import java.util.*;

class User {
    String id;
    String name;
    double balance;
    List<Portfolio> portfolios;

    public User(String id, String name, double balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
        this.portfolios = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public List<Portfolio> getPortfolios() {
        return portfolios;
    }
}

class Stock {
    String id;
    String name;

    public Stock(String id, String name) {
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

class Portfolio {
    String id;
    Stock stock;
    int quantity;

    public Portfolio(int quantity, Stock stock) {
        this.id = UUID.randomUUID().toString();
        this.quantity = quantity;
        this.stock = stock;
    }

    public String getId() {
        return id;
    }

    public String getStockName() {
        return stock.getName();
    }

    public Stock getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }
}

class UserService {
    Map<String, User> users;

    public UserService() {
        this.users = new HashMap<>();
    }

    public void addUser(User user) {
        this.users.put(user.getId(), user);
    }

    public User getUser(String id) {
        return users.get(id);
    }

    public void removeUser(String id) {
        this.users.remove(id);
    }

    public void addBalanceToUser(String id, double balance) {
        User user = this.users.get(id);
        user.setBalance(user.getBalance() + balance);
    }

    public void viewPortfolioForUser(String userId) {
        System.out.println("UserId " + userId + " portfolio");
        System.out.println("Total Balance: " + users.get(userId).getBalance());
        List<Portfolio> portfolios = users.get(userId).getPortfolios();
        for(Portfolio portfolio : portfolios) {
            System.out.println("Holdings: " + portfolio.getStockName() + " | " + portfolio.getQuantity());
        }
    }
}

enum OrderType {
    BUY, SELL
}

enum OrderStatus {
    OPEN, PARTIAL, FILLED, CANCELLED;
}

class Order {
    String id;
    String userId;
    Stock stock;
    int quantity;
    int quantityLeft;
    double price;
    OrderType orderType;
    OrderStatus orderStatus;
    LocalTime orderTime;

    public Order(String userId, Stock stock, int quantity, double price, OrderType orderType) {
        this.id = UUID.randomUUID().toString();
        this.userId = userId;
        this.stock = stock;
        this.quantity = quantity;
        this.price = price;
        this.orderType = orderType;
        orderStatus = OrderStatus.OPEN;
        this.orderTime = LocalTime.now();
        this.quantityLeft = quantity;
    }

    public Stock getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getQuantityLeft() {
        return quantityLeft;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public LocalTime getOrderTime() {
        return orderTime;
    }
}

class Trade {
    String buyOrderId;
    String sellOrderId;
    Stock stock;
    int quantity;
    double price;
}

class StockService {
    Map<String, Stock> stocks;
    public StockService() {
        stocks = new HashMap<>();
    }

    public void addStockToExchange(Stock stock) {
        stocks.put(stock.getId(), stock);
    }
}

class OrderBook {
    PriorityQueue<Order> buyOrdersBook;
    PriorityQueue<Order> sellOrdersBook;

    public OrderBook() {
        buyOrdersBook = new PriorityQueue<>(
                (o1, o2) -> {
                    if (Double.compare(o2.price, o1.price) != 0) {
                        return Double.compare(o2.price, o1.price);
                    }
                    return o1.orderTime.compareTo(o2.orderTime);
                }
        );

        // Sell: Lower price first, then earlier time first
        sellOrdersBook = new PriorityQueue<>(
                (o1, o2) -> {
                    if (Double.compare(o1.price, o2.price) != 0) {
                        return Double.compare(o1.price, o2.price);
                    }
                    return o1.orderTime.compareTo(o2.orderTime);
                }
        );
    }
}

class OrderService {

    Map<String, OrderBook> books = new HashMap<>();

    UserService userService;

    public OrderService(UserService userService) {
        this.userService = userService;
    }

    private OrderBook getBook(String stockId) {
        books.putIfAbsent(stockId, new OrderBook());
        return books.get(stockId);
    }

    public void placeBuyOrderRequest(Order order) {
        getBook(order.getStock().getId()).buyOrdersBook.offer(order);
        match(order.getStock().getId());
    }

    public void placeSellOrderRequest(Order order) {
        getBook(order.stock.getId()).sellOrdersBook.offer(order);
        match(order.getStock().getId());
    }

    private void match(String stockId) {

        OrderBook book = getBook(stockId);
        while (!book.buyOrdersBook.isEmpty() && !book.sellOrdersBook.isEmpty()) {

            Order buy = book.buyOrdersBook.peek();
            Order sell = book.sellOrdersBook.peek();

            if (buy.price < sell.price) {
                break;
            }

            int tradeQty = Math.min(buy.quantityLeft,sell.quantityLeft);
            double tradePrice = sell.price;
            executeTrade(buy, sell, tradeQty, tradePrice);

            if (buy.quantityLeft == 0) {
                book.buyOrdersBook.poll();
                buy.orderStatus = OrderStatus.FILLED;
            } else {
                buy.orderStatus = OrderStatus.PARTIAL;
            }

            if (sell.quantityLeft == 0) {
                book.sellOrdersBook.poll();
                sell.orderStatus = OrderStatus.FILLED;
            } else {
                sell.orderStatus = OrderStatus.PARTIAL;
            }
        }
    }

    private void executeTrade(Order buy, Order sell, int qty, double price) {

        buy.quantityLeft -= qty;
        sell.quantityLeft -= qty;

        User buyer = userService.getUser(buy.userId);
        User seller = userService.getUser(sell.userId);

        buyer.balance -= qty * price;
        seller.balance += qty * price;

        System.out.println("TRADE => " + qty + " " + buy.stock.getName() + " @ " + price);
    }
}

public class StockBrokerApp {

    public static void main(String[] args) {

        UserService userService = new UserService();
        StockService stockService = new StockService();
        OrderService orderService = new OrderService(userService);

        /* Users */
        userService.addUser(new User("U1", "Alice", 10000));
        userService.addUser(new User("U2", "Bob", 5000));
        userService.addUser(new User("U3", "Charlie", 8000));

        /* Stock */
        Stock apple = new Stock("AAPL", "Apple");
        stockService.addStockToExchange(apple);

    /* =====================================
       SCENARIO 1
       Full Match
    ===================================== */

        System.out.println("---- Scenario 1 Full Match ----");

        orderService.placeSellOrderRequest(
                new Order("U2", apple, 5, 95, OrderType.SELL));

        orderService.placeBuyOrderRequest(
                new Order("U1", apple, 5, 100, OrderType.BUY));

    /* =====================================
       SCENARIO 2
       Partial Fill
    ===================================== */

        System.out.println("---- Scenario 2 Partial Fill ----");

        orderService.placeSellOrderRequest(
                new Order("U2", apple, 10, 96, OrderType.SELL));

        orderService.placeBuyOrderRequest(
                new Order("U3", apple, 4, 100, OrderType.BUY));

        /* Remaining sell qty = 6 */

    /* =====================================
       SCENARIO 3
       No Match
    ===================================== */

        System.out.println("---- Scenario 3 No Match ----");

        orderService.placeBuyOrderRequest(
                new Order("U1", apple, 5, 90, OrderType.BUY));

        /* sell best is 96, so no trade */

    /* =====================================
       SCENARIO 4
       Price-Time Priority
    ===================================== */

        System.out.println("---- Scenario 4 FIFO ----");

        orderService.placeSellOrderRequest(
                new Order("U2", apple, 3, 94, OrderType.SELL));

        orderService.placeSellOrderRequest(
                new Order("U3", apple, 3, 94, OrderType.SELL));

        orderService.placeBuyOrderRequest(
                new Order("U1", apple, 5, 100, OrderType.BUY));

        /* Earlier 94 sell should match first */

    /* =====================================
       Final Balances
    ===================================== */

        System.out.println("Alice Balance = " +
                userService.getUser("U1").getBalance());

        System.out.println("Bob Balance = " +
                userService.getUser("U2").getBalance());

        System.out.println("Charlie Balance = " +
                userService.getUser("U3").getBalance());
    }



}
