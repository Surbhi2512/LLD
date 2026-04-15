package ObserverPattern;

public class Main {
    public static void main(String[] args) {
        NotificationService notificationService = new NotificationService();
        Store store = new Store(notificationService);

        Listeners listener1 = new EmailListener("surbhi@gmail.com");
        Listeners listener2 = new EmailListener("prateek@gmail.com");
        Listeners listener3 = new MobileListener("9145665792");
        Listeners listener4 = new MobileListener("94422988442");

        notificationService.subscribe(listener1);
        notificationService.subscribe(listener2);
        notificationService.subscribe(listener3);
        System.out.println(notificationService.listeners);

//        notificationService.notifyToAll();;
        store.promotion();
    }
}
