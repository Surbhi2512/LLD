package CoffeeVendingMachine;

public class Main {
    public static void main(String[] args) {
        VendingMachineFactory factory = new VendingMachineFactory();
        VendingMachine vendingMachine = new VendingMachine(factory);

        Beverage beverage1=vendingMachine.placeOrder("Coffee", Size.MEDIUM);
        Beverage beverage2=vendingMachine.addMilk(beverage1);
        Beverage beverage3=vendingMachine.addSugar(beverage2);
        Beverage beverage4=vendingMachine.addSugar(beverage3);
        int cost=vendingMachine.getCost(beverage4);

        Beverage beverage5=vendingMachine.placeOrder("Hot Water", Size.MEDIUM);

        System.out.println(beverage5.cost());

        Beverage beverage6=vendingMachine.placeOrder("Cold Water", Size.LARGE);

        System.out.println(beverage6.cost());

        Beverage beverage7=vendingMachine.placeOrder("Water", Size.LARGE);

        System.out.println(beverage7.cost());
    }
}
