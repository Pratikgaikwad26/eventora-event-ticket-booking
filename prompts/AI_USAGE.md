# AI Usage Documentation – Eventora

## 1. Introduction

AI tools were used as development assistants during the development of Eventora, a full-stack Event Ticket Booking System.

AI assistance helped with understanding requirements, implementation guidance, debugging, validation, testing, and documentation.

## 2. Areas Where AI Was Used

### Backend Development
- Understanding Spring Boot project structure.
- Implementing REST API functionality.
- JWT authentication and authorization guidance.
- Event and booking management logic.
- Input validation and error handling.
- Debugging backend issues.

### Frontend Development
- React component development.
- API integration between React and Spring Boot.
- Event search and filtering.
- Booking and cancellation functionality.
- CSS styling and responsive design improvements.

### Testing
- Identifying important edge cases.
- Testing ticket availability and booking restrictions.
- Checking role-based authorization.
- Verifying booking ownership and cancellation rules.

### Documentation
- Preparing README documentation.
- Organizing project features and API endpoints.
- Preparing project testing documentation.

## 3. Sample AI Prompts

1. Help me develop a full-stack event ticket booking system using React, Spring Boot, and PostgreSQL.

2. Help me implement JWT authentication and role-based authorization.

3. Help me implement event creation, updating, deletion, and event search functionality.

4. Help me implement ticket booking with seat availability validation.

5. Help me implement booking cancellation with ownership verification.

6. Help me debug backend and frontend integration issues.

7. Help me improve the UI and responsive design of the React application.

8. Help me identify edge cases and validate the project against the assessment requirements.

9. Help me prepare project documentation and testing reports.

## 4. Testing and Verification

AI-generated suggestions and code changes were reviewed and tested during development.

The application was manually tested for important business rules, including:
- Preventing bookings when tickets are sold out.
- Preventing invalid seat quantities.
- Preventing duplicate event codes.
- Preventing creation of past events.
- Preventing unauthorized administrative operations.
- Protecting booking ownership.
- Preserving historical booking records.

## 5. Responsible Use of AI

AI was used as an assistance tool. Implementation decisions, integration, execution, and application testing were performed during project development.

The final application was verified through manual testing and backend automated tests.
