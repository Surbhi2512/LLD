package DecoratorPattern.Toppings;

import DecoratorPattern.Pizza;

public class ExtraMushrooms extends PizzaToppings{
    Pizza pizza;

    public ExtraMushrooms(Pizza pizza)
    {
        this.pizza=pizza;
    }
    @Override
    public int cost() {
        return this.pizza.cost()+20;
    }
}
