package StatePattern;

public class Main {


    public static void main(String[] args) {
        Phone phone = new Phone();
        phone.state.onOffButton();
        phone.state.homeButton();
    }


}
