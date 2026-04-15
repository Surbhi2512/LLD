package StatePattern;

public class LockedState extends State{
    public LockedState(Phone phone) {
        super(phone);
    }

    @Override
    public void homeButton() {
        phone.setState(new OnState(phone));
        phone.unlock();
    }

    @Override
    public void onOffButton() {
        phone.setState(new OffState(phone));
        phone.lock();
    }
}
