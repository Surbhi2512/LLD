package ObserverPattern;

public class MobileListener implements Listeners{
    String phone;

    public MobileListener(String phone) {
        this.phone = phone;
    }

    @Override
    public void update() {
        System.out.println("Product in stock: message received by: "+phone);
    }
}
