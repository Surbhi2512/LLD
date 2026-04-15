package DeliverySlotBookingSystem;

/*
Customer, slot, booking, status
1. customer can book slot, view slots, cancel slot booking, reschedule
2. cant book full slot
3. cant double book same slot
4. free capacity of cancelled slot
5. past slots cant be booked

user books slot -> slot currentBookings updated -> for user, booking added ->
 */

import java.time.LocalTime;
import java.util.*;

/*
=========================================================
TESCO INTERVIEW-GRADE DELIVERY SLOT BOOKING SYSTEM
(Refactored from your original code)
=========================================================

CHANGES MADE ON TOP OF YOUR DESIGN

CHANGE 1:
Initialized all maps.

CHANGE 2:
Fixed booking count logic.

CHANGE 3:
Booking map now uses bookingId.

CHANGE 4:
Prevent double booking same slot.

CHANGE 5:
Prevent booking past slots.

CHANGE 6:
Implemented cancelBooking()

CHANGE 7:
Implemented rescheduleBooking()

CHANGE 8:
Used Set for booking ids.

=========================================================
*/

enum BookingStatus {
    CREATED,
    CONFIRMED,
    CANCELLED
}

/* =====================================
   SLOT
===================================== */

class Slot {

    String id;
    LocalTime startTime;
    LocalTime endTime;

    int maxCapacity;
    int currentBookings;

    public Slot(String id,
                LocalTime startTime,
                LocalTime endTime,
                int maxCapacity) {

        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
        this.currentBookings = 0;
    }

    public String getId() {
        return id;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getCurrentBookings() {
        return currentBookings;
    }

    public boolean hasCapacity() {
        return currentBookings < maxCapacity;
    }

    public void book() {
        currentBookings++;
    }

    public void cancel() {
        if (currentBookings > 0) {
            currentBookings--;
        }
    }
}

/* =====================================
   USER
===================================== */

class User {

    String id;
    String name;

    public User(String id,
                String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }
}

/* =====================================
   BOOKING
===================================== */

class Booking {

    String bookingId;
    User user;
    Slot slot;
    BookingStatus status;

    public Booking(String bookingId,
                   User user,
                   Slot slot) {

        this.bookingId = bookingId;
        this.user = user;
        this.slot = slot;
        this.status = BookingStatus.CREATED;
    }

    public String getBookingId() {
        return bookingId;
    }

    public User getUser() {
        return user;
    }

    public Slot getSlot() {
        return slot;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void confirm() {
        status = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        status = BookingStatus.CANCELLED;
    }
}

/* =====================================
   SLOT SERVICE
===================================== */

class SlotService {

    Map<String, Slot> slots = new HashMap<>();

    public void addSlot(Slot slot) {
        slots.put(slot.getId(), slot);
    }

    public Slot getSlot(String slotId) {
        return slots.get(slotId);
    }

    public void viewSlots() {

        System.out.println("Available Slots:");

        for (Slot slot :
                slots.values()) {

            System.out.println(
                    slot.getId()
                            + " | "
                            + slot.getStartTime()
                            + " - "
                            + slot.getEndTime()
                            + " | booked="
                            + slot.getCurrentBookings()
            );
        }
    }
}

/* =====================================
   USER SERVICE
===================================== */

class UserService {

    Map<String, User> users =
            new HashMap<>();

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public User getUser(String userId) {
        return users.get(userId);
    }
}

/* =====================================
   BOOKING SERVICE
===================================== */

class BookingService {

    Map<String, Booking> bookingMap =
            new HashMap<>();

    // slotId -> booking ids
    Map<String, Set<String>> slotBookings =
            new HashMap<>();

    // userId -> booking ids
    Map<String, Set<String>> userBookings =
            new HashMap<>();

    SlotService slotService;

    public BookingService(
            SlotService slotService) {

        this.slotService = slotService;
    }

    /* ----------------------------
       Book Slot
    ----------------------------- */

    public synchronized void bookSlot(
            User user,
            String slotId) {

        Slot slot = slotService.getSlot(slotId);

        if (slot == null) {
            System.out.println("Invalid slot");
            return;
        }

        // CHANGE 5
        if (slot.getStartTime().isBefore(LocalTime.now())) {

            System.out.println("Past slot cannot be booked");
            return;
        }

        if (!slot.hasCapacity()) {
            System.out.println("Slot full");
            return;
        }

        // CHANGE 4
        if (alreadyBooked(user.getId(), slotId)) {

            System.out.println( "User already booked this slot");
            return;
        }

        String bookingId = UUID.randomUUID().toString();

        Booking booking = new Booking(bookingId, user, slot);

        booking.confirm();

        bookingMap.put(bookingId,booking);
        slotBookings.putIfAbsent(slotId,new HashSet<>());
        slotBookings.get(slotId).add(bookingId);
        userBookings.putIfAbsent(user.getId(),new HashSet<>());
        userBookings.get(user.getId()).add(bookingId);

        slot.book();

        System.out.println("Booking success: "+ bookingId);
    }

    /* ----------------------------
       Cancel Booking
    ----------------------------- */

    public synchronized void cancelBooking(String bookingId) {

        if (!bookingMap.containsKey(bookingId)) {
            System.out.println("Booking not found");
            return;
        }

        Booking booking = bookingMap.get(bookingId);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            System.out.println("Already cancelled");
            return;
        }

        booking.cancel();

        Slot slot = booking.getSlot();
        slot.cancel();

        slotBookings.get(slot.getId()).remove(bookingId);

        userBookings.get(booking.getUser().getId()).remove(bookingId);

        System.out.println("Booking cancelled");
    }

    /* ----------------------------
       Reschedule
    ----------------------------- */

    public synchronized void rescheduleBooking(
            String bookingId,
            String newSlotId) {

        if (!bookingMap.containsKey(bookingId)) {
            System.out.println("Booking not found");
            return;
        }

        Booking oldBooking =bookingMap.get(bookingId);

        User user = oldBooking.getUser();

        cancelBooking(bookingId);

        bookSlot(user, newSlotId
        );
    }

    /* ----------------------------
       Helper
    ----------------------------- */

    private boolean alreadyBooked(
            String userId,
            String slotId) {

        Set<String> ids = userBookings.get(userId);

        if (ids == null) {
            return false;
        }

        for (String bookingId : ids) {

            Booking booking = bookingMap.get(bookingId);

            if (booking.getSlot().getId().equals(slotId) && booking.getStatus() == BookingStatus.CONFIRMED) {
                return true;
            }
        }

        return false;
    }
}

/* =====================================
   MAIN
===================================== */

public class DeliverySlotBookingSystem {

    public static void main(
            String[] args) {

        SlotService slotService = new SlotService();

        UserService userService = new UserService();

        BookingService bookingService = new BookingService(slotService);

        slotService.addSlot(new Slot("S1", LocalTime.now().plusHours(1), LocalTime.now().plusHours(3), 2));

        slotService.addSlot(new Slot( "S2", LocalTime.now().plusHours(4), LocalTime.now().plusHours(6), 1));

        userService.addUser(new User("U1", "Prateek"));

        userService.addUser(new User("U2","Ravi"));

        slotService.viewSlots();

        bookingService.bookSlot(userService.getUser("U1"), "S1");

        bookingService.bookSlot(userService.getUser("U2"), "S1"
        );

        bookingService.bookSlot(userService.getUser("U1"), "S1"); // duplicate

        slotService.viewSlots();
    }
}





////////// OLD CODE

//import java.time.LocalTime;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//enum BookingStatus {
//    IN_PROCESS, COMPLETED, CANCELLED;
//}
//
//class Slot {
//    String id;
//    LocalTime startTime;
//    LocalTime endTime;
//    int maxSlots;
//    int currentBookings;
//
//    public Slot(String id, LocalTime startTime, LocalTime endTime, int maxSlots) {
//        this.id = id;
//        this.startTime = startTime;
//        this.endTime = endTime;
//        this.maxSlots = maxSlots;
//        this.currentBookings = 0;
//    }
//
//    public String getId() {
//        return id;
//    }
//
//    public LocalTime getEndTime() {
//        return endTime;
//    }
//
//    public LocalTime getStartTime() {
//        return startTime;
//    }
//
//    public int getMaxSlots() {
//        return maxSlots;
//    }
//
//    public int getCurrentBookings() {
//        return currentBookings;
//    }
//
//    public void setCurrentBookings(int currentBookings) {
//        this.currentBookings = currentBookings;
//    }
//}
//
//class User {
//    String id;
//    String name;
//
//    public User(String id, String name) {
//        this.id = id;
//        this.name = name;
//    }
//
//    public String getId() {
//        return id;
//    }
//}
//
//class Booking {
//    String id;
//    Slot slot;
//    User user;
//    BookingStatus status;
//
//    public Booking(String id, Slot slot, User user) {
//        this.id = id;
//        this.slot = slot;
//        this.user = user;
//        this.status = BookingStatus.IN_PROCESS;
//    }
//
//    public String getId() {
//        return id;
//    }
//
//    public Slot getSlot() {
//        return slot;
//    }
//
//    public User getUser() {
//        return user;
//    }
//
//    public BookingStatus getStatus() {
//        return status;
//    }
//
//    public void setStatus(BookingStatus status) {
//        this.status = status;
//    }
//}
//
//class SlotService {
//    Map<String, Slot> slots;
//
//    public void addSlot(Slot slot) {
//        slots.put(slot.getId(), slot);
//    }
//
//    public void removeSlot(Slot slot) {
//        slots.remove(slot.getId());
//    }
//
//    public void viewAllSlots() {
//        System.out.println("Available slots: ");
//        for (Slot slot : slots.values()) {
//            System.out.println("SlotID: " + slot.getId() + "Slot start time: " + slot.getStartTime() + "Slot end time: " + slot.getEndTime()
//                    + "Slot max slots: " + slot.getMaxSlots() + ", currentBookings: " + slot.getCurrentBookings());
//        }
//    }
//}
//
//class UserService {
//    Map<String, User> users;
//
//    public void addUser(User user) {
//        users.put(user.getId(), user);
//    }
//
//    public void removeUser(User user) {
//        users.remove(user.getId());
//    }
//}
//
//class BookingService {
//    Map<String, Booking> bookingsDataMap;
//    Map<String, List<String>> slotBookingMap;
//    Map<String, List<String>> userBookingMap;
//
//    public void bookSlot(Booking booking) {
//        Slot slot = booking.getSlot();
//        String slotId = slot.getId();
//        String userId = booking.getUser().getId();
//        String bookingId = booking.getId();
//
//        if(slot.getCurrentBookings() < slot.getMaxSlots()) {
//            booking.setStatus(BookingStatus.COMPLETED);
//
//            bookingsDataMap.put(slotId, booking);
//            slotBookingMap.getOrDefault(slotId, new ArrayList<>()).add(bookingId);
//            userBookingMap.getOrDefault(userId, new ArrayList<>()).add(bookingId);
//            slot.setCurrentBookings(slot.getCurrentBookings() -1);
//        }
//        else {
//            booking.setStatus(BookingStatus.CANCELLED);
//            System.out.println("Slot is fully booked");
//        }
//    }
//
//    public void cancelSlot(String bookingId) {
//
//        if(!bookingsDataMap.containsKey(bookingId)) {
//            System.out.println("Booking does not exist");
//        }
//        else {
//            Booking booking = bookingsDataMap.get(bookingId);
//            Slot slot = booking.getSlot();
//            String slotId = slot.getId();
//            String userId = booking.getUser().getId();
//            booking.setStatus(BookingStatus.CANCELLED);
//
//            slotBookingMap.get(slotId).remove(bookingId);
//            userBookingMap.get(userId).remove(bookingId);
//
//            slot.setCurrentBookings(slot.getCurrentBookings() + 1);
//        }
//    }
//
//    public void rescheduleSlot(Slot slot, User user) {
//
//    }
//
//}
//
//public class DeliverySlotBookingSystem {
//}
