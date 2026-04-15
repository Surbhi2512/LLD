package CoffeeVendingMachine;

public class Milk extends Beverage{
    int price=20;
    Beverage beverage;

    public Milk(){
        this.size=Size.SMALL;
    }

    public Milk(Size size){
        this.name="Milk";
        this.size=size;
    }

    public Milk(Beverage beverage){
        this.name="Milk";
        this.beverage=beverage;
    }

    @Override
    public int cost() {
        if(beverage!=null)
        {
            return this.beverage.cost() + 10;
        }
        else {
            if (size == Size.MEDIUM) {
                return 2 * price;
            } else if (size == Size.LARGE) {
                return 3 * price;
            }
            return price;
        }
    }
}
