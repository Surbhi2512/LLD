package CoffeeVendingMachine;

public class VendingMachineFactory {
    public Beverage getOrder(String order, Size size)
    {
        if(order.equals("Coffee"))
        {
            return new Coffee(size);
        }
        else if(order.equals("Milk"))
        {
            return new Milk(size);
        }
        else if(order.equals("Hot Water"))
        {
            return new Water(size, Temperature.HOT);
        }
        else if(order.equals("Cold Water"))
        {
            return new Water(size, Temperature.COLD);
        }
        else
        {
            return new Water();
        }
    }
}
