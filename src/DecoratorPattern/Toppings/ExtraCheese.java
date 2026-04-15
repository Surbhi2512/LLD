package DecoratorPattern.Toppings;

import DecoratorPattern.Pizza;

public class ExtraCheese extends PizzaToppings{
    Pizza pizza;

    public ExtraCheese(Pizza pizza)
    {
        this.pizza=pizza;
    }
    @Override
    public int cost() {
        return this.pizza.cost()+40;
    }
}
