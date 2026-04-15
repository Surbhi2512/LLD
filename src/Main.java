//import java.util.ArrayList;
//import java.util.List;
//
//abstract class Publisher{
//    List<Subscriber> subscribers = new ArrayList<>();
//    abstract void notifySubscribers(String notification);
//    void addSubscriber(Subscriber s) {
//        subscribers.add(s);
//    }
//    void unSubscribe(Subscriber s){
//        subscribers.remove(s);
//    }
//}
//
//interface Subscriber{
//    void update(String message);
//}
//
//class User implements Subscriber{
//    String name;
//    User(String name){
//        this.name = name;
//    }
//    @Override
//    public void voidupdate(String message) {
//        System.out.println(name + " Received -- " + message);
//    }
//}
//
//class YoutubeChannel extends Publisher{
//    String channelName;
//
//    YoutubeChannel(String name){
//        this.channelName = name;
//    }
//
//    void notifySubscribers(String notification){
//        for(Subscriber s : subscribers){
//            s.update(notification  + channelName);
//        }
//    }
//
//}
//public class Observer {
//
//
//    public static void main(String[] args) {
//        Publisher youtubeChannel1 = new YoutubeChannel("Technical GuruJI ");
//        User  user1 = new User("Prateek");
//        User user2 = new User("Surbhi");
//        User user3 = new User("Ankit");
//
//        youtubeChannel1.addSubscriber(user1);
//        youtubeChannel1.addSubscriber(user2);
//
//        Publisher youtubeChannel2 = new YoutubeChannel("Mortal");
//        youtubeChannel2.addSubscriber(user1);
//        youtubeChannel2.addSubscriber(user2);
//        youtubeChannel2.addSubscriber(user3);
//
//        youtubeChannel1.notifySubscribers("New Video for new mobile is out");
//
//        youtubeChannel2.notifySubscribers("New Game Video is out");
//
//
//
//    }
//
//
//}