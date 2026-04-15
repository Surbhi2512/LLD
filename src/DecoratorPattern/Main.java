package DecoratorPattern;

import DecoratorPattern.Toppings.ExtraCheese;
import DecoratorPattern.Toppings.ExtraMushrooms;

public class Main {
    public static void main(String[] args) {
        Pizza pizza=new Margherita();
        Pizza cheesepizza=new ExtraCheese(pizza);
        Pizza mushroompizza =new ExtraMushrooms(pizza);
        Pizza mushroomcheesepizza =new ExtraMushrooms(cheesepizza);
        System.out.println(mushroomcheesepizza.cost());
    }
}
