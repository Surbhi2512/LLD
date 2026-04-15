package DecoratorPattern.Toppings;

import DecoratorPattern.Pizza;

public class ExtraJalapenos extends PizzaToppings{
    Pizza pizza;

    public ExtraJalapenos(Pizza pizza)
    {
        this.pizza=pizza;
    }

    @Override
    public int cost() {
        return this.pizza.cost()+30;
    }
}
