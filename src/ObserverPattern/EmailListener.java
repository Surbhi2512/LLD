package ObserverPattern;

public class EmailListener implements Listeners{
    String email;

    public EmailListener(String email) {
        this.email = email;
    }

    @Override
    public void update() {
        System.out.println("Product in stock: mail received by: "+email);
    }
}
