package StatePattern;

public abstract class State {
    Phone phone;

    public State(Phone phone) {
        this.phone = phone;
    }

    public void onOffButton(){};
    public void homeButton(){};
}
