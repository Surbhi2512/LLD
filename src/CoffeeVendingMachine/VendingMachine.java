package CoffeeVendingMachine;

public class VendingMachine {
    VendingMachineFactory factory;

    public VendingMachine(VendingMachineFactory factory){
        this.factory= factory;
    }

    public Beverage placeOrder(String order, Size size){
        return factory.getOrder(order,size);
    }

    public Beverage addSugar(Beverage beverage){
        return new Sugar(beverage);
    }

    public Beverage addMilk(Beverage beverage){
        return new Milk(beverage);
    }

    public int getCost(Beverage beverage){
        return beverage.cost();
    }
}
