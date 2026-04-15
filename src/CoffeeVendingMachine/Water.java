package CoffeeVendingMachine;

public class Water extends Beverage{
    Temperature temperature;
    public Water(){
        this.name="Water";
        this.size=Size.SMALL;
        this.temperature=Temperature.NORMAL;
    }

    public Water(Size size){
        this.name="Water";
        this.size=size;
    }

    public Water(Temperature temperature){
        this.name="Water";
        this.temperature=temperature;
    }

    public Water(Size size, Temperature temperature){
        this.name="Water";
        this.size=size;
        this.temperature=temperature;
    }
    @Override
    public int cost() {
        if(temperature==Temperature.HOT || temperature==Temperature.COLD){
            int pp=5;
            if(size==Size.MEDIUM) return 2*pp;
            else if(size==Size.LARGE) return 3*pp;
            else return 0;
        }
        return 0;
    }
}
