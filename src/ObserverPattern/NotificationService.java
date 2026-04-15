package ObserverPattern;

import java.util.ArrayList;

public class NotificationService {
    ArrayList<Listeners> listeners;

    public NotificationService() {
        this.listeners = new ArrayList<>();
    }

    public void subscribe(Listeners listener){
        listeners.add(listener);
    }

    public void unsubscribe(Listeners listener){
        listeners.remove(listener);
    }

    public void notifyToAll(){
        for(Listeners l:listeners){
            l.update();
        }
    }
}
