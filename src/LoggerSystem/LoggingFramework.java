package LoggerSystem;

import java.util.ArrayList;
import java.util.List;

enum LogLevel {
    DEBUG, INFO, WARN, ERROR
}

class LogMessage {
    int level;
    String message;

    public LogMessage(int level, String message) {
        this.level = level;
        this.message = message;
    }

    public int getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }
}

interface MessageObserver {
    void update(LogMessage message);
}

class ObjectStoreObserver implements MessageObserver {

    @Override
    public void update(LogMessage message) {
        System.out.println("Received in ObjectStore: " + message.getMessage());
    }
}

class SplunkObserver implements MessageObserver {

    @Override
    public void update(LogMessage message) {
        System.out.println("Received in Splunk: " + message.getMessage());
    }
}

interface Logger {
    void setNext( Logger logger);
    void handle(LogMessage message);
    void notifyObservers(LogMessage message);
    void registerObserver(MessageObserver observer);
    void removeObserver(MessageObserver observer);
}

abstract class BaseLogger implements Logger {
    Logger nextLogger;
    int logLevel;
    String levelName;
    private final List<MessageObserver> observers = new ArrayList<>();


    public BaseLogger(int logLevel, String name) {
        this.logLevel = logLevel;
        this.levelName = name;
    }

    public void setNext(Logger logger) {
        this.nextLogger = logger;
    }

    public void forward(LogMessage message) {
        if(nextLogger != null) {
            nextLogger.handle(message);
        }
    }

    @Override
    public void handle(LogMessage message) {
        if(message.getLevel()>=logLevel) {
            System.out.println("[" + levelName + "] " + message.getMessage());
            notifyObservers(message);
            forward(message);
        }
    }

    @Override
    public void registerObserver(MessageObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(MessageObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(LogMessage message) {
        for(MessageObserver observer : observers) {
            observer.update(message);
        }
    }
}

class DebugLogger extends BaseLogger {

    public DebugLogger() {
        super(1, "DEBUG");
    }
}

class InfoLogger extends BaseLogger {

    public InfoLogger() {
        super(2, "INFO");
    }
}

class WarnLogger extends BaseLogger {

    public WarnLogger() {
        super(3, "WARN");
    }
}

class ErrorLogger extends BaseLogger {

    public ErrorLogger() {
        super(4, "ERROR");
    }
}


public class LoggingFramework {
    public static void main(String[] args) {
        Logger debug = new DebugLogger();
        Logger info = new InfoLogger();
        Logger warn = new WarnLogger();
        Logger error = new ErrorLogger();

        MessageObserver observer1 = new SplunkObserver();
        MessageObserver observer2 = new ObjectStoreObserver();

        debug.registerObserver(observer1);
        info.registerObserver(observer2);

        debug.setNext(info);
        info.setNext(warn);
        warn.setNext(error);

        debug.handle(new LogMessage(3, "Service started"));
    }

}
