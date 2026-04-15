package CoffeeVendingMachine;

public class Sugar extends Addons{
    Beverage beverage;

    public Sugar(Beverage beverage){
        this.beverage=beverage;
    }

    @Override
    public int cost() {
        return this.beverage.cost()+5;
    }
}
