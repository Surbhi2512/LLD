package StatePattern;

public class OnState extends State{
    public OnState(Phone phone) {
        super(phone);
    }

    public void homeButton() {
        phone.home();
    }

    @Override
    public void onOffButton() {
        phone.setState(new LockedState(phone));
        phone.lock();
    }
}
