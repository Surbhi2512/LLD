

class Example implements Runnable {

    @Override
    public void run() {
        System.out.println("Hello World");
    }
}

class Example2 extends Thread {
    @Override
    public void run() {
        System.out.println("Thread time");
    }
}

public class ThreadingLearn {
    public static void main(String[] args) {
        Thread thread = new Thread(new Example());
        thread.start();
        System.out.println(thread.getName());

        Thread thread2 = new Example2();
        thread2.start();
        System.out.println(thread2.getName());
    }
}
