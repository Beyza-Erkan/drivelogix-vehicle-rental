# DriveLogix

A Java desktop vehicle rental application built with a layered architecture, object-oriented design patterns, dynamic pricing logic, and custom exception handling.

> **Note:** Developed collaboratively within our team for the *Object-Oriented Programming in Java* course.

## Key Features & Architecture
- **OOP Hierarchy & Polymorphism:** `Vehicle` (`Car`, `Motorcycle`, `Truck`) and `User` (`Customer`, `Seller`) hierarchies using inheritance and `@Override` behavior (such as dynamic class multipliers in pricing).
- **Singleton In-Memory Data Store:** `DataStore` manages users, vehicles, and rentals in memory with seed data for quick testing.
- **Business Logic & Dynamic Pricing:** `AuthService`, `VehicleService`, and `PricingService` handle authentication, role checks, availability/date validation, rental tiers, and total cost calculation.
- **Custom Exception Hierarchy:** `DriveLogixException` base class extended by `AuthException`, `ValidationException`, `RentalException`, and `NotFoundException`, caught and surfaced cleanly in the UI.
- **Swing Desktop UI:** Login/registration screens, vehicle browsing and filtering, rental dialog, and user rental management.

## Tech Stack
- **Language & UI:** Java, Swing
- **Testing:** JUnit (`src/test`) and smoke test scripts (`smoke/`)

## Screenshots
![Login Screen](SS/login.png)
![Browse Vehicles](SS/browse.jpg)
![Rent Vehicle Dialog](SS/rent-dialog.jpg)
![Rental Return Validation](SS/return-error.png)

## Getting Started
1. Clone or download the repository and open it in your preferred Java IDE (such as NetBeans, IntelliJ IDEA, or VS Code).
2. Ensure required libraries in `libs/` are included in the classpath if running manually.
3. Run `com.drivelogix.Main`.
4. **Demo Accounts:**
   - **Customer:** `mustafa` / `mustafa123`
   - **Seller:** `admin` / `admin123`
