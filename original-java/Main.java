import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final String DATA_FILE = "eticketing-data.ser";
    private static TicketingSystem system = loadSystem();

    public static void main(String[] args) {
        if (system.getEvents().isEmpty()) {
            seedDemoData();
            saveSystem();
        }
        while (true) {
            System.out.println("\n===== E-TICKETING SYSTEM =====");
            System.out.println("1. View events\n2. Book seats\n3. Cancel ticket\n4. View seat map\n5. Price calculator\n6. Add new event\n7. Find booking\n0. Save and exit");
            String choice = ask("Choose an option: ");
            try {
                switch (choice) {
                    case "1": showEvents(); break;
                    case "2": bookTickets(); break;
                    case "3": cancelTicket(); break;
                    case "4": viewSeatMap(); break;
                    case "5": priceCalculator(); break;
                    case "6": addEvent(); break;
                    case "7": findBooking(); break;
                    case "0": saveSystem(); System.out.println("Data saved. Thank you for using the E-Ticketing System."); return;
                    default: System.out.println("Invalid option. Please choose 0-7.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private static String ask(String prompt) { System.out.print(prompt); return sc.nextLine().trim(); }
    private static String askRequired(String prompt) {
        while (true) { String value = ask(prompt); if (!value.isEmpty()) return value; System.out.println("This field cannot be empty."); }
    }
    private static int askInt(String prompt, int min, int max) {
        while (true) {
            try { int value = Integer.parseInt(ask(prompt)); if (value >= min && value <= max) return value; }
            catch (NumberFormatException ignored) { }
            System.out.printf("Enter a whole number between %d and %d.%n", min, max);
        }
    }
    private static double askPrice(String prompt) {
        while (true) {
            try { double value = Double.parseDouble(ask(prompt)); if (Double.isFinite(value) && value > 0) return value; }
            catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid price greater than zero.");
        }
    }
    private static String askDate(String prompt) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT);
        while (true) {
            String value = ask(prompt);
            try { LocalDate.parse(value, format); return value; }
            catch (DateTimeParseException e) { System.out.println("Invalid date. Use a real date in dd-MM-yyyy format (e.g. 15-01-2027)."); }
        }
    }
    private static String askPhone(String prompt) {
        while (true) {
            String phone = ask(prompt).replaceAll("[\\s-]", "");
            if (phone.matches("\\+?[0-9]{10,15}")) return phone;
            System.out.println("Enter a valid phone number (10-15 digits; optional leading +).");
        }
    }
    private static List<String> parseSeatIds(String input) {
        List<String> ids = new ArrayList<>();
        for (String part : input.split(",")) { String id = part.trim().toUpperCase(Locale.ROOT); if (!id.isEmpty()) ids.add(id); }
        return ids;
    }
    private static void showEvents() {
        System.out.println("\n--- AVAILABLE EVENTS ---");
        if (system.getEvents().isEmpty()) { System.out.println("No events available."); return; }
        for (Event e : system.getEvents())
            System.out.printf("%s | %-18s | %s | %-15s | Base Rs.%.2f | Available: %d/%d%n", e.getEventId(), e.getName(), e.getDate(), e.getVenue(), e.getBasePrice(), e.getAvailableSeatCount(), e.getTotalSeatCount());
    }
    private static void viewSeatMap() { showEvents(); system.getEvent(askRequired("Enter event ID: ")).showSeatMap(); }
    private static void bookTickets() {
        showEvents(); String eventId = askRequired("Enter event ID: "); Event event = system.getEvent(eventId); event.showSeatMap();
        String name = askRequired("Customer name: ");
        if (!name.matches("[\\p{L}][\\p{L} .'-]{1,59}")) throw new IllegalArgumentException("Enter a valid name (2-60 letters; basic punctuation allowed).");
        String phone = askPhone("Phone number: ");
        List<String> seatIds = parseSeatIds(askRequired("Seats to book, comma separated (e.g. A1, A2): "));
        Ticket ticket = system.bookSeats(eventId, name, phone, seatIds);
        saveSystem(); System.out.println("\nBooking successful!"); ticket.printReceipt();
    }
    private static void cancelTicket() {
        String bookingId = askRequired("Booking ID (e.g. TKT1001): "); String phone = askPhone("Phone number used for booking: ");
        double refund = system.cancelBooking(bookingId, phone); saveSystem();
        System.out.printf("Ticket cancelled. Refund: Rs. %.2f (%.0f%% cancellation fee).%n", refund, PriceCalculator.CANCELLATION_FEE_RATE * 100);
    }
    private static void priceCalculator() {
        String eventId = askRequired("Event ID: "); Event event = system.getEvent(eventId); event.showSeatMap();
        List<String> ids = parseSeatIds(askRequired("Available seats to calculate (e.g. A1, C3): "));
        List<Seat> seats = system.resolveSeats(eventId, ids); PriceCalculator.printBreakdown(event.getBasePrice(), seats);
    }
    private static void addEvent() {
        String id = askRequired("Event ID (e.g. EV3): ").toUpperCase(Locale.ROOT);
        if (!id.matches("[A-Z0-9_-]{2,12}")) throw new IllegalArgumentException("Event ID must be 2-12 characters (letters, numbers, _ or -).");
        String name = askRequired("Event name: "); String date = askDate("Date (dd-MM-yyyy): ");
        String venue = askRequired("Venue: "); double price = askPrice("Base price (Rs.): ");
        int rows = askInt("Number of rows (1-26): ", 1, 26); int perRow = askInt("Seats per row (1-50): ", 1, 50);
        Event event = new Event(id, name, date, venue, price); event.generateSeats(rows, perRow); system.addEvent(event); saveSystem();
        System.out.println("Event added and saved successfully.");
    }
    private static void findBooking() {
        String id = askRequired("Booking ID: "); String phone = askPhone("Phone number used for booking: ");
        Ticket ticket = system.findBooking(id, phone); ticket.printReceipt();
        System.out.println("Status: " + (ticket.isCancelled() ? "CANCELLED" : "ACTIVE"));
    }
    private static void seedDemoData() {
        Event rock = new Event("EV1", "Rock Night", "15-01-2027", "Main Hall", 2000); rock.generateSeats(6, 8); system.addEvent(rock);
        Event play = new Event("EV2", "Romeo & Juliet", "22-01-2027", "Open Theatre", 1200); play.generateSeats(5, 10); system.addEvent(play);
    }
    private static TicketingSystem loadSystem() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return new TicketingSystem();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object data = in.readObject();
            if (data instanceof TicketingSystem) { System.out.println("Previous data loaded successfully."); return (TicketingSystem) data; }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Saved data could not be loaded. Starting with a new system. Details: " + e.getMessage());
        }
        return new TicketingSystem();
    }
    private static void saveSystem() {
        File file = new File(DATA_FILE); File temp = new File(DATA_FILE + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp))) {
            out.writeObject(system); out.flush();
            if (file.exists() && !file.delete()) throw new IOException("Could not replace old data file.");
            if (!temp.renameTo(file)) throw new IOException("Could not finalize saved data file.");
        } catch (IOException e) { System.out.println("Warning: data could not be saved: " + e.getMessage()); }
    }
}

class Seat implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Category { VIP(2.0), PREMIUM(1.5), REGULAR(1.0);
        private final double multiplier; Category(double multiplier) { this.multiplier = multiplier; }
        public double getMultiplier() { return multiplier; }
    }
    private final String seatId; private final Category category; private boolean booked;
    public Seat(String seatId, Category category) { this.seatId = seatId; this.category = category; this.booked = false; }
    public String getSeatId() { return seatId; } public Category getCategory() { return category; }
    public boolean isBooked() { return booked; } public void setBooked(boolean booked) { this.booked = booked; }
}

class Event implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String eventId, name, date, venue; private final double basePrice;
    private final Map<String, Seat> seats = new LinkedHashMap<>();
    public Event(String eventId, String name, String date, String venue, double basePrice) {
        if (eventId == null || !eventId.trim().matches("[A-Za-z0-9_-]{2,12}")) throw new IllegalArgumentException("Invalid event ID.");
        if (name == null || name.trim().isEmpty() || venue == null || venue.trim().isEmpty()) throw new IllegalArgumentException("Event name and venue are required.");
        if (!Double.isFinite(basePrice) || basePrice <= 0) throw new IllegalArgumentException("Base price must be greater than zero.");
        validateDate(date); this.eventId = eventId.trim().toUpperCase(Locale.ROOT); this.name = name.trim(); this.date = date; this.venue = venue.trim(); this.basePrice = basePrice;
    }
    private static void validateDate(String date) {
        try { LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT)); }
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Date must be a valid date in dd-MM-yyyy format."); }
    }
    public void generateSeats(int rows, int seatsPerRow) {
        if (!seats.isEmpty()) throw new IllegalArgumentException("Seats have already been generated for this event.");
        if (rows < 1 || rows > 26 || seatsPerRow < 1 || seatsPerRow > 50) throw new IllegalArgumentException("Rows must be 1-26 and seats per row 1-50.");
        for (int r = 0; r < rows; r++) {
            char letter = (char) ('A' + r); Seat.Category category = r < 2 ? Seat.Category.VIP : (r < 5 ? Seat.Category.PREMIUM : Seat.Category.REGULAR);
            for (int n = 1; n <= seatsPerRow; n++) { String id = "" + letter + n; seats.put(id, new Seat(id, category)); }
        }
    }
    public String getEventId() { return eventId; } public String getName() { return name; }
    public String getDate() { return date; } public String getVenue() { return venue; }
    public double getBasePrice() { return basePrice; } public Seat getSeat(String id) { return seats.get(id); }
    public int getTotalSeatCount() { return seats.size(); }
    public int getAvailableSeatCount() { int count = 0; for (Seat seat : seats.values()) if (!seat.isBooked()) count++; return count; }
    public void showSeatMap() {
        System.out.println("\nSeat map: " + name + " (O = available, X = booked)"); char currentRow = ' ';
        for (Seat seat : seats.values()) { char row = seat.getSeatId().charAt(0); if (row != currentRow) { System.out.println(); System.out.print(row + " (" + seat.getCategory() + "): "); currentRow = row; } System.out.print(seat.getSeatId() + ":" + (seat.isBooked() ? "X" : "O") + "  "); }
        System.out.println("\n");
    }
}

class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String bookingId, customerName, phone; private final Event event; private final List<Seat> seats;
    private final double totalAmount; private boolean cancelled = false;
    public Ticket(String bookingId, String customerName, String phone, Event event, List<Seat> seats, double totalAmount) {
        this.bookingId = bookingId; this.customerName = customerName; this.phone = phone; this.event = event;
        this.seats = new ArrayList<>(seats); this.totalAmount = totalAmount;
    }
    public String getBookingId() { return bookingId; } public String getPhone() { return phone; }
    public List<Seat> getSeats() { return Collections.unmodifiableList(seats); }
    public double getTotalAmount() { return totalAmount; } public boolean isCancelled() { return cancelled; }
    public void cancel() { cancelled = true; }
    public void printReceipt() {
        String seatNames = seats.stream().map(Seat::getSeatId).collect(Collectors.joining(", "));
        System.out.println("\n----------- E-TICKET RECEIPT -----------");
        System.out.println("Booking ID : " + bookingId + "\nCustomer   : " + customerName + " (" + phone + ")");
        System.out.println("Event      : " + event.getName() + " | " + event.getDate() + " | " + event.getVenue());
        System.out.println("Seats      : " + seatNames); PriceCalculator.printBreakdown(event.getBasePrice(), seats);
        System.out.println("Status     : " + (cancelled ? "CANCELLED" : "ACTIVE")); System.out.println("---------------------------------------");
    }
}

class PriceCalculator {
    public static final double SERVICE_FEE_RATE = 0.05, GROUP_DISCOUNT_RATE = 0.10, CANCELLATION_FEE_RATE = 0.15;
    public static final int GROUP_DISCOUNT_MIN_SEATS = 5;
    public static double subtotal(double basePrice, List<Seat> seats) { double sum = 0; for (Seat seat : seats) sum += basePrice * seat.getCategory().getMultiplier(); return round(sum); }
    public static double groupDiscount(double subtotal, int count) { return count >= GROUP_DISCOUNT_MIN_SEATS ? round(subtotal * GROUP_DISCOUNT_RATE) : 0; }
    public static double serviceFee(double amount) { return round(amount * SERVICE_FEE_RATE); }
    public static double total(double basePrice, List<Seat> seats) { double sub = subtotal(basePrice, seats); double net = sub - groupDiscount(sub, seats.size()); return round(net + serviceFee(net)); }
    public static double refundAmount(double paid) { return round(paid * (1 - CANCELLATION_FEE_RATE)); }
    private static double round(double value) { return Math.round(value * 100.0) / 100.0; }
    public static void printBreakdown(double basePrice, List<Seat> seats) {
        double sub = subtotal(basePrice, seats), discount = groupDiscount(sub, seats.size()), net = sub - discount, fee = serviceFee(net);
        System.out.printf("Subtotal   : Rs. %.2f%nGroup disc : Rs. %.2f%nService fee: Rs. %.2f%nTOTAL      : Rs. %.2f%n", sub, discount, fee, round(net + fee));
    }
}

class TicketingSystem implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_SEATS_PER_BOOKING = 10;
    private final Map<String, Event> events = new LinkedHashMap<>(); private final Map<String, Ticket> tickets = new LinkedHashMap<>();
    private int bookingCounter = 1000;
    public void addEvent(Event event) {
        if (event == null) throw new IllegalArgumentException("Event cannot be null.");
        if (event.getTotalSeatCount() == 0) throw new IllegalArgumentException("Event must have seats before it can be added.");
        if (events.containsKey(event.getEventId())) throw new IllegalArgumentException("Event ID already exists."); events.put(event.getEventId(), event);
    }
    public Collection<Event> getEvents() { return Collections.unmodifiableCollection(events.values()); }
    public Event getEvent(String id) {
        if (id == null) throw new IllegalArgumentException("Event ID is required.");
        Event event = events.get(id.trim().toUpperCase(Locale.ROOT)); if (event == null) throw new IllegalArgumentException("Event not found: " + id); return event;
    }
    public List<Seat> resolveSeats(String eventId, List<String> ids) {
        if (ids == null || ids.isEmpty()) throw new IllegalArgumentException("Select at least one seat.");
        Event event = getEvent(eventId); List<Seat> selected = new ArrayList<>(); Set<String> unique = new HashSet<>();
        for (String raw : ids) {
            String id = raw.trim().toUpperCase(Locale.ROOT);
            if (!unique.add(id)) throw new IllegalArgumentException("Seat " + id + " was selected more than once.");
            Seat seat = event.getSeat(id); if (seat == null) throw new IllegalArgumentException("Seat " + id + " does not exist.");
            if (seat.isBooked()) throw new IllegalArgumentException("Seat " + id + " is already booked."); selected.add(seat);
        }
        return selected;
    }
    public Ticket bookSeats(String eventId, String customerName, String phone, List<String> seatIds) {
        if (customerName == null || customerName.trim().isEmpty() || phone == null || !phone.matches("\\+?[0-9]{10,15}")) throw new IllegalArgumentException("Valid customer name and phone number are required.");
        if (seatIds == null || seatIds.isEmpty()) throw new IllegalArgumentException("Select at least one seat.");
        if (seatIds.size() > MAX_SEATS_PER_BOOKING) throw new IllegalArgumentException("You can book at most " + MAX_SEATS_PER_BOOKING + " seats per booking.");
        Event event = getEvent(eventId); List<Seat> seats = resolveSeats(eventId, seatIds); double total = PriceCalculator.total(event.getBasePrice(), seats);
        for (Seat seat : seats) seat.setBooked(true);
        String id; do { id = "TKT" + (++bookingCounter); } while (tickets.containsKey(id));
        Ticket ticket = new Ticket(id, customerName.trim(), phone, event, seats, total); tickets.put(id, ticket); return ticket;
    }
    public double cancelBooking(String bookingId, String phone) {
        Ticket ticket = findBooking(bookingId, phone);
        if (ticket.isCancelled()) throw new IllegalArgumentException("This booking is already cancelled.");
        for (Seat seat : ticket.getSeats()) seat.setBooked(false); ticket.cancel(); return PriceCalculator.refundAmount(ticket.getTotalAmount());
    }
    public Ticket findBooking(String bookingId, String phone) {
        if (bookingId == null || phone == null) throw new IllegalArgumentException("Booking ID and phone are required.");
        Ticket ticket = tickets.get(bookingId.trim().toUpperCase(Locale.ROOT));
        if (ticket == null) throw new IllegalArgumentException("Booking not found.");
        if (!ticket.getPhone().equals(phone.trim())) throw new IllegalArgumentException("Phone number does not match this booking."); return ticket;
    }
}
