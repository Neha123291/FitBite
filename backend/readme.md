# Fitbite API

Fitbite is an innovative application aimed at helping students maintain a healthier lifestyle by tracking their nutrition, physical activity, and meal preferences. Stay on top of your wellness journey with real-time notifications, activity tracking, and personalized insights.

---

## Features

- Nutrition Tracking: Log and monitor your daily food intake.
- Activity Tracking: Track physical activities and analyze progress.
- Meal Preferences: Get meal recommendations based on personal preferences.
- Real-Time Notifications: Stay updated with health tips and reminders.
- Personalized Insights: Receive tailored insights to help improve your health journey.

---

## Project Structure

The project structure follows the standard Spring Boot conventions:

```
src/main/java/com/applaud/fitbite
  ├── FitbiteApplication.java          # Main application entry point
  ├── services                         # Application business logic layer
src/main/resources
  ├── application.properties           # Configuration files
  ├── static                           # Static resources (e.g., images, CSS, JS)
  ├── templates                        # HTML templates for Thymeleaf
```

---

## Environments

This application is configured to support the following environments:

1. **DEV**
    - Database URL: `db-5308.cs.dal.ca:3306/CSCI5308_7_DEVINT`
    - Username: `CSCI5308_7_DEVINT_USER`

2. **TEST**
    - Database URL: `db-5308.cs.dal.ca:3306/CSCI5308_7_TEST`
    - Username: `CSCI5308_7_DEVINT_USER`

3. **PROD**
    - Database URL: `db-5308.cs.dal.ca:3306/CSCI5308_7_PRODUCTION`
    - Username: `CSCI5308_7_PRODUCTION`

**Important**: The environment-specific configurations are defined in the `application.properties` file. Do not modify this file to use the production environment during development.

---

## How to Run the Application

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd backend
   ```

2. Build the project:
   ```bash
   ./mvnw clean install
   ```

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

4. Access the application:
   Open your browser and go to `http://localhost:8080`.

---

## Dependencies

- Spring Boot
- MySQL Driver
- Spring Data JPA
- Spring Web
- Spring Security

---

## Warning

- Do not commit sensitive information (e.g., database credentials) into version control.
- Ensure that the `application.properties` file is correctly configured for the target environment before deployment.

---

## Contribution Guidelines

1. Fork the repository and create your feature branch:
   ```bash
   git checkout -b feature/new-feature
   ```

2. Commit your changes:
   ```bash
   git commit -m "Add new feature"
   ```

3. Push the branch:
   ```bash
   git push origin feature/new-feature
   ```

4. Create a Pull Request for review.

---


