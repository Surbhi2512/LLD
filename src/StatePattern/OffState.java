package StatePattern;

public class OffState extends State{
    public OffState(Phone phone) {
        super(phone);
    }

    @Override
    public void homeButton() {
        phone.setState(new LockedState(phone));
        phone.turnOn();
    }

    @Override
    public void onOffButton() {
        phone.setState(new LockedState(phone));
        phone.turnOn();
    }
}
