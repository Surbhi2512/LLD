package StatePattern;

public class Phone {
    State state;

    public Phone() {
        this.state = new OffState(this);
    }

    public void setState(State state) {
        this.state = state;
    }

    public void lock(){
        System.out.println("Locking phone");
    }

    public void unlock(){
        System.out.println("Unlocking phone to home");
    }

    public void home(){
        System.out.println("Going to home screen");
    }

    public void turnOn(){
        System.out.println("Screen on, device still locked");
    }
}
