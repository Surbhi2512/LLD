package MeetingScheduler;

import java.time.LocalDateTime;
import java.util.*;

enum MeetingStatus {
    SCHEDULED, CANCELLED
}

class User {
    private final String id;
    private final String name;

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}

class Room {
    private final String id;
    private final String name;
    private final int capacity;

    public Room(String id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }
}

class Meeting {
    private final String id;
    private final String title;
    private final User organizer;
    private final List<User> participants;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Room room;
    private MeetingStatus status;

    public Meeting(String title, User organizer, List<User> participants,
                   LocalDateTime start, LocalDateTime end, Room room) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.organizer = organizer;
        this.participants = new ArrayList<>(participants);
        this.start = start;
        this.end = end;
        this.room = room;
        this.status = MeetingStatus.SCHEDULED;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public List<User> getParticipants() { return participants; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }
    public Room getRoom() { return room; }
    public MeetingStatus getStatus() { return status; }

    public void cancel() {
        status = MeetingStatus.CANCELLED;
    }
}

class UserService {

    private final Map<String, User> userMap = new HashMap<>();
    private final Map<String, List<Meeting>> calendars = new HashMap<>();

    public void addUser(User user) {
        userMap.put(user.getId(), user);
        calendars.put(user.getId(), new ArrayList<>());
    }

    public User getUser(String userId) {
        return userMap.get(userId);
    }

    public void addMeetingToCalendar(String userId, Meeting meeting) {
        calendars.get(userId).add(meeting);
    }

    public List<Meeting> getUserMeetings(String userId) {
        return calendars.get(userId);
    }

    public boolean isUserFree(String userId, LocalDateTime start, LocalDateTime end) {
        for (Meeting meeting : calendars.get(userId)) {
            if (meeting.getStatus() == MeetingStatus.SCHEDULED &&
                    overlap(start, end, meeting.getStart(), meeting.getEnd())) {
                return false;
            }
        }

        return true;
    }

    public void viewCalendar(String userId) {
        List<Meeting> meetings = calendars.get(userId);

        meetings.stream()
                .filter(m -> m.getStatus() == MeetingStatus.SCHEDULED)
                .sorted(Comparator.comparing(Meeting::getStart))
                .forEach(m -> System.out.println(
                        m.getTitle() + " | " +
                                m.getStart() + " - " +
                                m.getEnd() + " | Room: " +
                                m.getRoom().getName()
                ));
    }

    private boolean overlap(LocalDateTime s1, LocalDateTime e1,
                            LocalDateTime s2, LocalDateTime e2) {
        return s1.isBefore(e2) && e1.isAfter(s2);
    }
}

class RoomService {

    private final Map<String, Room> roomMap = new HashMap<>();

    public void addRoom(Room room) {
        roomMap.put(room.getId(), room);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(roomMap.values());
    }

    public boolean isRoomFree(String roomId, List<Meeting> meetings,
                              LocalDateTime start, LocalDateTime end) {

        for (Meeting meeting : meetings) {
            if (meeting.getStatus() == MeetingStatus.SCHEDULED &&
                    meeting.getRoom().getId().equals(roomId) &&
                    overlap(start, end, meeting.getStart(), meeting.getEnd())) {
                return false;
            }
        }

        return true;
    }

    private boolean overlap(LocalDateTime s1, LocalDateTime e1,
                            LocalDateTime s2, LocalDateTime e2) {
        return s1.isBefore(e2) && e1.isAfter(s2);
    }
}

interface RoomAllocationStrategy {
    Room allocate(int requiredCapacity, List<Meeting> meetings,
                  LocalDateTime start, LocalDateTime end);
}

class SmallestFitRoomStrategy implements RoomAllocationStrategy {

    private final RoomService roomService;

    public SmallestFitRoomStrategy(RoomService roomService) {
        this.roomService = roomService;
    }

    public Room allocate(int requiredCapacity, List<Meeting> meetings,
                         LocalDateTime start, LocalDateTime end) {

        Room best = null;

        for (Room room : roomService.getAllRooms()) {
            if (room.getCapacity() < requiredCapacity) continue;
            if (!roomService.isRoomFree(room.getId(), meetings, start, end)) continue;

            if (best == null || room.getCapacity() < best.getCapacity()) {
                best = room;
            }
        }

        return best;
    }
}

class MeetingSchedulerService {

    private final Map<String, Meeting> meetingMap = new HashMap<>();

    private final UserService userService;
    private final RoomAllocationStrategy strategy;

    public MeetingSchedulerService(UserService userService,
                                   RoomService roomService) {
        this.userService = userService;
        this.strategy = new SmallestFitRoomStrategy(roomService);
    }

    public Meeting scheduleMeeting(String title, String organizerId,
                                   List<String> participantIds,
                                   LocalDateTime start, LocalDateTime end) {

        validate(start, end);

        Set<String> ids = new HashSet<>(participantIds);
        ids.add(organizerId);
        List<User> participants = new ArrayList<>();

        for (String id : ids) {
            User user = userService.getUser(id);

            if (user == null) {
                throw new RuntimeException("Invalid user: " + id);
            }

            if (!userService.isUserFree(id, start, end)) {
                throw new RuntimeException(user.getName() + " is busy");
            }
            participants.add(user);
        }

        List<Meeting> meetings = new ArrayList<>(meetingMap.values());
        Room room = strategy.allocate(participants.size(), meetings, start, end);

        if (room == null) {
            throw new RuntimeException("No room available");
        }

        Meeting meeting = new Meeting(title, userService.getUser(organizerId), participants, start, end, room);
        meetingMap.put(meeting.getId(), meeting);

        for (User user : participants) {
            userService.addMeetingToCalendar(user.getId(), meeting);
        }

        return meeting;
    }

    public void cancelMeeting(String meetingId) {
        Meeting meeting = meetingMap.get(meetingId);

        if (meeting == null) {
            throw new RuntimeException("Meeting not found");
        }

        meeting.cancel();
    }

    private void validate(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new RuntimeException("Invalid time range");
        }
    }
}

public class MeetingScheduler {

    public static void main(String[] args) {

        UserService userService = new UserService();
        RoomService roomService = new RoomService();

        MeetingSchedulerService service =
                new MeetingSchedulerService(userService, roomService);

        userService.addUser(new User("U1", "Alice"));
        userService.addUser(new User("U2", "Bob"));
        userService.addUser(new User("U3", "Charlie"));

        roomService.addRoom(new Room("R1", "Alpha", 2));
        roomService.addRoom(new Room("R2", "Beta", 5));

        Meeting m1 = service.scheduleMeeting(
                "Sprint Planning",
                "U1",
                List.of("U2", "U3"),
                LocalDateTime.of(2026, 4, 15, 10, 0),
                LocalDateTime.of(2026, 4, 15, 11, 0)
        );

        userService.viewCalendar("U1");
        service.cancelMeeting(m1.getId());


    }
}