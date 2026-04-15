package ObserverPattern;

public class Store {
    NotificationService notificationService;

    public Store(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void promotion(){
        notificationService.notifyToAll();
    }
}
