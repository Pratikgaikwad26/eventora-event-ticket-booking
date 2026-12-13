# EVENTORA – Event Ticket Booking System

A full-stack web application for discovering events, booking tickets, and managing event reservations. Eventora provides role-based access for administrators and users, with secure authentication and persistent database storage.

## Features

### User Features
- User registration and login.
- Secure JWT-based authentication.
- Browse upcoming events.
- Search events by name and venue.
- Filter events by category, date range, and ticket price.
- View event details and available seats.
- Book multiple tickets.
- View personal booking history.
- Cancel bookings before the event starts.

### Admin Features
- Create new events.
- Update existing events.
- Delete events when booking records do not exist.
- Add seats to existing events.
- Manage event information.
- Role-based access control.

### Booking and Validation
- Automatic seat reduction after successful booking.
- Booking total price calculation.
- Prevention of booking more tickets than available.
- Prevention of duplicate event codes.
- Prevention of creating past events.
- Prevention of zero or negative seat quantities.
- Booking ownership verification.
- Cancellation status tracking.
- Protection of historical booking records.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React.js |
| Frontend build tool | Vite |
| Styling | CSS3 |
| Backend | Java 17, Spring Boot 3 |
| Security | Spring Security, JWT |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Build tool | Maven |
| API communication | REST APIs |

## Project Structure

```text
eventora/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   └── java/com/eventora/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   └── services/
│   │       └── api.js
│   └── package.json
│
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

## Prerequisites

Install the following before running the project:

- Java 17 or higher
- Node.js and npm
- Docker Desktop
- Git

## Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/Pratikgaikwad26/eventora-event-ticket-booking
cd eventora
```

### 2. Configure environment variables

Create your environment file:

```bash
cp .env.example .env
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Configure the required PostgreSQL and backend environment variables in `.env`.

Do not commit `.env` or expose database passwords and JWT secrets.

### 3. Start PostgreSQL

```bash
docker compose up -d
```

Ensure the PostgreSQL container is running before starting the backend.

### 4. Start the Spring Boot backend

Open a terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

### 5. Start the React frontend

Open another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

Open the frontend URL in your browser to use Eventora.

## Main API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate a user |

### Events

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/events` | Get upcoming events |
| GET | `/api/events/search` | Search and filter events |
| POST | `/api/events` | Create an event (Admin) |
| PUT | `/api/events/{id}` | Update an event (Admin) |
| DELETE | `/api/events/{id}` | Delete an event (Admin) |
| POST | `/api/events/{id}/add-seats` | Add seats (Admin) |

Search supports name, venue, category, start date, end date, minimum price, and maximum price.

### Bookings

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/bookings/events/{eventId}` | Book event tickets |
| GET | `/api/bookings/my` | View personal bookings |
| PATCH | `/api/bookings/{bookingId}/cancel` | Cancel a booking |

Protected endpoints require JWT authentication.

## Testing

Run backend automated tests:

```powershell
cd backend
.\mvnw.cmd test
```

The backend test suite has successfully completed with **24 passing tests** during development.

Additional manual validation was performed for:

- Sold-out event booking.
- Invalid ticket quantities.
- Duplicate event codes.
- Past event creation.
- Zero-seat event creation.
- Invalid seat additions.
- Repeated booking cancellation.
- Deleting events with booking records.
- Admin-only authorization.
- Booking ownership protection.

## Screenshots

ScreenShots Uploaded - (https://drive.google.com/file/d/1uA26UsF0wBwfDCoSk9jFhbqCwmktAN7R/view?usp=drive_link)

Suggested screenshots:

1. Home page and event listings.
2. User login and registration.
3. Event search and filters.
4. Event details and ticket booking.
5. My Bookings page.
6. Admin event management.
7. Mobile responsive interface.

## Security

- JWT-based authentication.
- Role-based authorization for USER and ADMIN.
- Protected administrative endpoints.
- Booking ownership validation.
- Server-side input validation.
- Database-backed event and booking records.

## AI Usage

AI assistance was used during development for:

- Understanding project requirements.
- Debugging backend and frontend issues.
- Implementing and improving features.
- Reviewing validation and authorization logic.
- Preparing documentation and test scenarios.

The `prompts/` folder will contain the relevant AI prompts and development conversation history used during the project.

## Future Improvements

- Deployment to a cloud hosting platform.
- Additional automated integration tests.
- Improved monitoring and logging.

## Author

Developed as a full-stack Event Ticket Booking System  project.
