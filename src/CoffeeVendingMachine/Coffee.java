package CoffeeVendingMachine;

public class Coffee extends Beverage{

    public Coffee(){
        this.name="Coffee";
        this.size=Size.SMALL;
    }

    public Coffee(Size size){
        this.name="Coffee";
        this.size=size;
    }

    public int cost(){
        int price=30;
        if (size == Size.MEDIUM) {
            return 3 * price;
        } else if (size == Size.LARGE) {
            return 4 * price;
        }
        return price;
    }
}
