package Splitwise;

import java.util.*;

/*
=========================================================
INTERVIEW-GRADE SPLITWISE (Improved from your design)
=========================================================

MAJOR CHANGES

1. Kept Strategy Pattern
2. Removed Balance from User
3. Added ledger style balances
4. Added ExpenseService
5. Added settlement support
6. Supports:
   - Equal Split
   - Exact Split
   - Percent Split

=========================================================
*/

enum SplitType {
    EQUAL,
    EXACT,
    PERCENT
}

/* =====================================================
   USER
===================================================== */

class User {

    private String id;
    private String name;

    public User(String id,
                String name) {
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

/* =====================================================
   GROUP
===================================================== */

class Group {

    private String id;
    private String name;

    private Map<String, User> members = new HashMap<>();

    public Group(String name) {
        this.id = UUID.randomUUID()
                .toString();
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public Map<String, User> getMembers() {
        return members;
    }

    public void addMember(User user) {
        members.put(user.getId(), user);
    }
}

/* =====================================================
   SPLIT
===================================================== */

class Split {

    private String userId;
    private double amount;

    public Split(String userId,
                 double amount) {
        this.userId = userId;
        this.amount = amount;
    }

    public String getUserId() {
        return userId;
    }

    public double getAmount() {
        return amount;
    }
}

/* =====================================================
   EXPENSE
===================================================== */

class Expense {

    private String id;
    private String groupId;
    private String paidBy;
    private double amount;

    private List<Split> splits;

    public Expense(String groupId, String paidBy, double amount, List<Split> splits) {
        this.id = UUID.randomUUID().toString();
        this.groupId = groupId;
        this.paidBy = paidBy;
        this.amount = amount;
        this.splits = splits;
    }

    public String getPaidBy() {
        return paidBy;
    }

    public List<Split> getSplits() {
        return splits;
    }
}

/* =====================================================
   STRATEGY
===================================================== */

interface SplitStrategy {

    List<Split> calculate(
            double amount,
            List<String> users,
            List<Double> values
    );
}

/* =====================================================
   EQUAL SPLIT
===================================================== */

class EqualSplitStrategy
        implements SplitStrategy {

    public List<Split> calculate(
            double amount,
            List<String> users,
            List<Double> values) {

        List<Split> splits = new ArrayList<>();

        double share = amount / users.size();

        for (String user : users) {
            splits.add(new Split(user,share));
        }
        return splits;
    }
}

/* =====================================================
   EXACT SPLIT
===================================================== */

class ExactSplitStrategy
        implements SplitStrategy {

    public List<Split> calculate(
            double amount,
            List<String> users,
            List<Double> values) {

        List<Split> splits =
                new ArrayList<>();

        double total = 0;

        for (Double v : values) {
            total += v;
        }

        if (total != amount) {
            throw new RuntimeException(
                    "Exact amounts invalid"
            );
        }

        for (int i = 0;
             i < users.size();
             i++) {

            splits.add(
                    new Split(
                            users.get(i),
                            values.get(i)
                    )
            );
        }

        return splits;
    }
}

/* =====================================================
   PERCENT SPLIT
===================================================== */

class PercentSplitStrategy
        implements SplitStrategy {

    public List<Split> calculate(
            double amount,
            List<String> users,
            List<Double> values) {

        List<Split> splits =
                new ArrayList<>();

        double total = 0;

        for (Double v : values) {
            total += v;
        }

        if (total != 100) {
            throw new RuntimeException(
                    "Percent invalid"
            );
        }

        for (int i = 0;
             i < users.size();
             i++) {

            double share =
                    amount *
                            values.get(i) / 100;

            splits.add(
                    new Split(
                            users.get(i),
                            share
                    )
            );
        }

        return splits;
    }
}

/* =====================================================
   USER SERVICE
===================================================== */

class UserService {

    private Map<String, User> users =
            new HashMap<>();

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public User getUser(String id) {
        return users.get(id);
    }
}

/* =====================================================
   GROUP SERVICE
===================================================== */

class GroupService {

    private Map<String, Group> groups =
            new HashMap<>();

    public Group createGroup(
            String name) {

        Group group = new Group(name);

        groups.put(group.getId(), group);
        return group;
    }

    public Group getGroup(String groupId) {
        return groups.get(groupId);
    }
}

/* =====================================================
   BALANCE SERVICE

   ledger[a][b] = a owes b
===================================================== */

class BalanceService {

    private Map<String, Map<String, Double>> ledger = new HashMap<>();

    public void addDebt(String from, String to, double amount) {

        if (from.equals(to)) {
            return;
        }

        ledger.putIfAbsent(from, new HashMap<>());

        Map<String, Double> map = ledger.get(from);

        map.put(to, map.getOrDefault(to, 0.0) + amount);
    }

    public void settle(String from, String to, double amount) {

        Map<String, Double> map = ledger.getOrDefault(from, new HashMap<>());
        double due = map.getOrDefault(to, 0.0);

        double updated = Math.max(0, due - amount);
        map.put(to, updated);
    }

    public void showBalances(String userId) {

        Map<String, Double> map =ledger.getOrDefault(userId,new HashMap<>());

        for (String other :map.keySet()) {
            double amt = map.get(other);

            if (amt > 0) {
                System.out.println(userId +" owes " +other +" : " +amt);
            }
        }
    }

    public void showAllBalances() {

        for (String user : ledger.keySet()) {
            showBalances(user);
        }
    }
}

/* =====================================================
   EXPENSE SERVICE
===================================================== */

class ExpenseService {

    private BalanceService balanceService;
    SplitStrategy splitStrategy;

    public ExpenseService(BalanceService balanceService) {
        this.balanceService = balanceService;
        splitStrategy = new EqualSplitStrategy();
    }

    public void setSplitStrategy(SplitStrategy splitStrategy) {
        this.splitStrategy = splitStrategy;
    }

    public Expense addExpense(String groupId, String paidBy, double amount, List<String> users, List<Double> values) {

        List<Split> splits = splitStrategy.calculate(amount, users, values);
        Expense expense = new Expense(groupId,paidBy, amount, splits);

        for (Split split : splits) {

            if (!split.getUserId().equals(paidBy)) {
                balanceService.addDebt(split.getUserId(), paidBy, split.getAmount()
                );
            }
        }

        return expense;
    }
}

/* =====================================================
   MAIN
===================================================== */

public class Splitwise {

    public static void main(
            String[] args) {

        UserService userService = new UserService();
        GroupService groupService = new GroupService();
        BalanceService balanceService = new BalanceService();
        ExpenseService expenseService = new ExpenseService(balanceService
                );

        /* Users */
        userService.addUser(new User("U1", "Alice"));
        userService.addUser(new User("U2", "Bob"));
        userService.addUser(new User("U3", "Charlie"));

        /* Group */
        Group trip = groupService.createGroup("Goa Trip");

        trip.addMember(userService.getUser("U1"));
        trip.addMember(userService.getUser("U2"));
        trip.addMember(userService.getUser("U3"));

        /* Equal Split */
        List<String> users = Arrays.asList("U1", "U2", "U3");
        expenseService.addExpense(trip.getId(), "U1", 900, users, null);

        balanceService.showAllBalances();

        System.out.println(
                "---- Settlement ----"
        );

        balanceService.settle("U2", "U1", 200
        );

        balanceService.showAllBalances();
    }
}