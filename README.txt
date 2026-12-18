eTicketing PWA — Android, iPhone and Laptop
===========================================

WHAT IS INCLUDED
- Responsive web app that works on phone, tablet and laptop.
- Installable PWA support (when hosted on HTTPS).
- Offline shell caching after first successful load.
- Events, seat map, seat categories, ticket booking and receipt.
- 5% service fee; 10% group discount for 5+ seats.
- Cancellation with 15% fee and 85% refund.
- Find booking with booking ID + phone number.
- Add events with validation.
- Data saved in this browser/device using localStorage.

RUN LOCALLY ON A COMPUTER
1. Extract this ZIP.
2. Open a terminal in this folder.
3. Run: python -m http.server 8000
4. On that computer, open http://localhost:8000

IMPORTANT FOR IPHONE / ANDROID INSTALLATION
A PWA must be served from an HTTPS website (localhost is allowed for development).
Upload the contents of this folder to an HTTPS static host, for example GitHub Pages,
Netlify or Vercel. Then open the HTTPS URL in Safari on iPhone 14.
On iPhone: Share button -> Add to Home Screen -> Add.
On Android Chrome: open the HTTPS URL -> Install app / Add to Home screen.
On laptop: open the HTTPS URL in a supported browser; use the install icon/menu if offered.

DATA / LIMITATIONS
- Bookings and events are stored locally in the browser on that device. They do NOT
  automatically sync between iPhone, Android and laptop. Cross-device shared data,
  real accounts and admin access require a backend/database.
- This is an academic/demo ticketing app. It does not process real payments or issue
  cryptographically verifiable QR tickets.
- Keep browser site data intact to retain saved bookings. Export/backup is not included.
- For a production service, use server-side storage, authentication, payment integration,
  and server-side booking/seat locking.

ORIGINAL JAVA PROJECT
The Java console source is preserved separately in the parent ZIP as requested; this
folder contains the cross-platform PWA implementation of the same core ticketing rules.
