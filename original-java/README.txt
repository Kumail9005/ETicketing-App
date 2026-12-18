JAVA E-TICKETING SYSTEM
=======================

REQUIREMENTS
- Java JDK 8 or later

FILES
- Main.java: Complete source code. The program uses Java OOP concepts including classes,
  objects, encapsulation, enums, collections, and serialization-based file handling.
- eticketing-data.ser: Created automatically at runtime to preserve events and bookings.
  Do not delete this file if you want to keep your saved data.

HOW TO RUN (Windows)
1. Open Command Prompt in the ETicketing folder.
2. Compile:
   javac Main.java
3. Run:
   java Main

HOW TO RUN (Linux / macOS)
1. Open Terminal in the ETicketing folder.
2. Compile:
   javac Main.java
3. Run:
   java Main

FEATURES
- View events and available seat counts
- View seat maps
- Book up to 10 seats per booking
- VIP, Premium, and Regular seat categories
- 5% service fee
- 10% group discount on bookings of 5 or more seats
- Cancel booking with 15% cancellation fee
- Find booking using booking ID and registered phone number
- Add events with date, price, and seat-layout validation
- Persistent storage: events, bookings, seat status, and booking counter are saved
  automatically and loaded on the next launch

NOTES
- Demo events are created only when no saved event data exists.
- The data file is stored in the current working directory from which `java Main`
  is launched. Keep that file alongside your project data to retain bookings.
- This is a console-based academic project, not a production payment/ticketing service.
