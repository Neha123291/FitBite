
# Fitbite Application

#### Link to Android Play store: https://play.google.com/store/apps/details?id=com.applaud.fitbite
#### Web Link : https://play.google.com/apps/testing/com.applaud.fitbite

## Table of Contents
1. [Overview](#overview)
2. [Why Use This App?](#why-use-this-app)
3. [Features](#features)
4. [Dependencies](#-dependencies)
5. [Build/deployment Instructions](#build-and-deployment-instructions)
6. [Configuration](#-configuration)
    - [Application Configuration](#-application-configuration)
    - [JWT Configuration](#-jwt-configuration)
    - [Email Configuration](#-email-configuration)
    - [Thymeleaf Settings](#-thymeleaf-settings)
7. [Usage Scenarios](#-usage-scenarios)
    - [User Registration & Login](#-1-user-registration--login)
    - [View Meals by Dining Location and Time](#-2-view-meals-by-dining-location-and-time)
    - [Track Calorie Intake](#-3-track-calorie-intake)
    - [Track Steps and Calorie Burnt](#-4-track-steps-and-calorie-burnt)
    - [Set Fitness Goals](#-5-set-fitness-goals)
8. [Test-Driven Development (TDD)](#test-driven-development-tdd)
    - [Tools & Frameworks](#-tools--frameworks)
    - [TDD Workflow](#-tdd-workflow)
9. [Design Principles](#design-principles)
    - [SOLID Principles](#solid-principles)
    - [Cohesion and Coupling](#cohesion-and-coupling)
10. [Code Coverage Summary](#-code-coverage-summary)
11. [Contribution Guidelines](#contribution-guidelines)

## Overview
The Fitbite is designed to help students maintain a healthier lifestyle by tracking their nutrition, physical activity.
Stay on top of your wellness journey with real-time notifications, activity tracking.


## Why Use This App?
🌱 **Encourages mindful eating habits**  
🏃 **Promotes an active lifestyle**  
📊 **Provides real-time progress tracking**  
🔔 **Sends useful meal notifications**

## Features
✅ **Meal Notifications** – User gets notified when they forget to log a meal.  
✅ **Step & Calorie Tracking** – Monitor your daily steps, calories burnt, and physical activity progress.  
✅ **Food Intake Monitoring** – Log and track your meals and calories to maintain balanced nutrition.  
✅ **Health Report** – Generate summaries of your daily step activity.

## 🛠️ Dependencies

This project uses the following dependencies:

- Spring Boot Web, JPA, JDBC, Mail, Security
- JWT for Authentication
- Lombok for boilerplate reduction
- Jakarta Validation API

## 📦 Build Plugins

- Spring Boot Maven Plugin
- Maven Compiler Plugin (with Lombok)
- PMD Plugin (for code quality)

## 🧪 Test Dependencies

- Spring Boot Starter Test
- Spring Security Test
- Hibernate Validator

# Build and Deployment Instructions

### 1. Project Setup
1. Clone the project repository:
```bash
git clone https://git.cs.dal.ca/courses/2025-winter/csci-5308/group07.git
cd group07
```
### 2. Build the Project
Build using Maven:
```bash
mvn clean install
```
### 3. Run the Application
The application can be run with the below command:
```bash
mvn spring-boot:run
```
# ⚙️ Configuration

Before running the application, ensure that the required properties are set in `src/main/resources/application.properties`.

### 🛠️ Application Configuration
```properties
spring.application.name=fitbite
server.port=8073
spring.profiles.active=production
```
### 🔐 JWT Configuration

Configure the JWT secret key and expiration time in your `application.properties` file:

```properties
# Secret key for signing JWT tokens
security.jwt.secret-key=your_jwt_secret_key

# Token expiration time in milliseconds (e.g., 3500000 = ~58 minutes)
security.jwt.expiration-time=3500000
```
### 📧 Email Configuration

Configure the email sender details in your `application.properties` file:

```properties
# SMTP settings for sending emails
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Display name for outgoing emails
app.email.sender-name=FitBite
```
### 🌿 Thymeleaf Settings

Thymeleaf is used for rendering HTML templates, such as email content or web views. Configure it in your `application.properties` file:

```properties
spring.thymeleaf.enabled=true
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
spring.thymeleaf.cache=false
```




---

# Project Structure

This repository contains both the **Flutter frontend** and **Spring Boot backend**, along with deployment configurations.

* 📂 Project Root
* ├── 📂 backend/ — Spring Boot application resources
* ├── 📂 frontend/ — Flutter application resources
* └── 📂 deployment/ — Deployment configurations
    *    ├── spring-deploy.yml (Spring Boot deployment)
    *    └── flutter-deploy.yml (Flutter deployment)




---


## Setup Instructions

### Backend (Spring Boot)
1. Navigate to the `backend/` directory.
2. Build and run the Spring Boot application.
3. Ensure the backend is accessible via the configured API endpoints.

### Frontend (Flutter)
1. Navigate to the `frontend/` directory.
2. Install dependencies using `flutter pub get`.
3. Run the application using `flutter run`.

### Deployment
- The `deployment/` directory contains the necessary YAML files for automating deployments.
- Use the provided `spring-deploy.yml` and `flutter-deploy.yml` for deploying backend and frontend, respectively.
# Test-Driven Development (TDD)

The project follows a **Test-Driven Development** approach to ensure code correctness, early bug detection, and maintainable design.
### 🧪 Tools & Frameworks
- **JUnit 5** – Unit testing framework
- **Mockito** – Mocking dependencies for isolated testing
- **Spring Boot Test** – Integration and context testing

### 🔄 TDD Workflow
- Write unit or integration test cases first.
- Run the tests and watch them fail (Red).
- Implement the minimum code to pass the test (Green).
- Refactor while keeping tests green (Refactor).

### 1. Step Session Summary Calculation
We first developed the step tracking and calorie burn summary feature using a test-first approach.

- **Initial Test**: [0787f3c8](https://git.cs.dal.ca/courses/2025-winter/csci-5308/group07/-/commit/0787f3c82e736181f9c1a4936f519b39c048d573?merge_request_iid=25) – Added test cases for `StepSessionSummaryCalculator`
- **Implementation**: [3e426b94](https://git.cs.dal.ca/courses/2025-winter/csci-5308/group07/-/commit/3e426b941872e1e35651eef34ebb782aa5c43dd4?merge_request_iid=25) – Implemented aggregation logic for total steps over a duration and total calorie burnt.

---
### 2. Step Session Tracking
It provides a comprehensive REST API for managing a user's step tracking and activity summaries.
- **Initial Test**: [b1ada1fd ](https://git.cs.dal.ca/courses/2025-winter/csci-5308/group07/-/commit/b1ada1fd70ebec3778ac044912bc60c7a7e03901?merge_request_iid=25)– Added test cases for `StepSessionController`
- **Implementation**: [6e801dc1](https://git.cs.dal.ca/courses/2025-winter/csci-5308/group07/-/commit/6e801dc1fe75fb3858e18c594563e4419c1a8ae7?merge_request_iid=25)- Implemented HTTP Endpoints for managing a user's step tracking.
---
### 3. Meal Ingredients Information
It provides the information of Ingredients of a meal.
- **Initial Test**: [cdb1776a](https://git.cs.dal.ca/courses/2025-winter/csci-5308/group07/-/commit/cdb1776a2df780ed523b0c9f1d5c3e4a30a98f97?merge_request_iid=28) –  Added test cases for `NutritionalInformationController` and `NutritionalInfoService`.
- **Implementation**: [5b3774c9](https://git.cs.dal.ca/courses/2025-winter/csci-5308/group07/-/commit/5b3774c9a752c6677975ea772bb8742f90d8201b?merge_request_iid=28) – Implemented Rest API to show Meal Ingredients.
---




### 🚀 Run All Tests
```bash
mvn test
```

## 🧪 Usage Scenarios

Below are some common usage scenarios that demonstrate how different users interact with the FitBite application:

---

### 👤 1. **User Registration & Login**
- A new user signs up for the platform and logs in using their Dalhousie email Id and password.
- JWT token is generated upon successful login and used to access protected endpoints.

---

### 🍽️ 2. **View Meals by Dining Location and Time**
- Users can browse meals filtered by:
    - Dining location (e.g., Sheriff Hall, Howe Hall, and Killam Library)
    - Period (Breakfast, Lunch, Dinner)
- Meals are fetched dynamically.

---

### 🔥 3. **Track Calorie Intake**
- Users can view the nutritional information for each meal, including:
    - Calories
    - Macronutrients (Protein, Carbs, Fats)
    - Allergens
- When a user selects a meal, its calorie value is added to their **daily intake log**.
- Users can monitor whether they're under or over their set daily calorie goals.

---

### 🏃‍♂️ 4. **Track Steps and Calorie Burnt**
- Users can track their daily step count.
- The system calculates estimated **calories burnt** based on steps walked.

---

### 🎯 5. **Set Fitness Goals**
- Users can set personal goals such as:
    - Daily calorie intake limits
    - Steps per day
- A progress tracker shows how close they are to achieving these goals.
---
### 📈 6. **Health Report**
- User can generate summaries of their total steps completed. 

# Design Principles
## SOLID Principles
### 1. Single Responsibility Principle
Each class in the application has a well-defined single responsibility:

- `EmailService`: Responsible solely for composing and sending email messages (both HTML and plain text) using the configured sender details and the Spring `JavaMailSender`.
- `StepSessionSummaryCalculator`: Handles only the aggregation logic for step session data by calculating total steps, duration, distance, and calories.
- `MealCaloriesService`: Focused solely on retrieving meal calorie information from the database through the `MenuItemRepository`.

### 2. Open-Closed Principle
The application is designed in a way that allows new behaviors to be added without modifying existing class logic:

- `StepSessionSummaryCalculator`: Encapsulates step aggregation logic in a dedicated class. If new summary metrics (e.g., pace, heart rate zones) need to be introduced, they can be added by extending or decorating this class without modifying its existing method.
- `MealCaloriesService`: Designed to retrieve calorie information. New calorie-based filters (e.g., low-calorie meals, meal type-wise breakdown) can be added by introducing new methods or components, without altering existing logic.

Example from `StepSessionSummaryCalculator.java`:
```java
@Component
public class StepSessionSummaryCalculator {

    public StepSessionSummaryDto calculateSummary(List<StepSession> sessions) {
        int totalSteps = 0;
        int totalDurationMinutes = 0;
        double totalDistanceMeters = 0.0;
        double totalCaloriesBurned = 0.0;

        for (StepSession session : sessions) {
            totalSteps += session.getTotalSteps();
            totalDurationMinutes += session.getDurationMinutes();
            totalDistanceMeters += session.getDistanceMeters() != null ? session.getDistanceMeters() : 0.0;
            totalCaloriesBurned += session.getCaloriesBurned() != null ? session.getCaloriesBurned() : 0.0;
        }

        StepSessionSummaryDto summary = new StepSessionSummaryDto();
        summary.setTotalSteps(totalSteps);
        summary.setTotalDurationMinutes(totalDurationMinutes);
        summary.setTotalDistanceMeters(totalDistanceMeters);
        summary.setTotalCaloriesBurned(totalCaloriesBurned);

        return summary;
    }
}
```
### 3. Liskov Substitution Principle
The project uses inheritance to allow subclasses to replace base classes without compromising correctness:

- `DuplicateResourceException`: Extends `RuntimeException` and can be thrown and caught as a standard exception.

Example from `DuplicateResourceException.java`:

```java
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
```
### 4. Interface Segregation Principle
The application is designed with interface boundaries that avoid forcing classes to depend on methods they don't use:

- `MenuItemRepository`: Inherits from Spring Data JPA’s modular repository interfaces. It only depends on relevant operations for `MenuItem`.

Example from `MenuItemRepository.java`:
```java
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, String> {

    Optional<MenuItem> getByItemId(String id);

    Optional<List<MenuItem>> getAllByDiningLocation_LocationId(Integer id);

    List<MealCaloriesResponse> getMealCalories();

    List<MenuItem> findDistinctByItemNames(@Param("itemNames") List<String> itemNames);
}
```
### 5. Dependency Inversion Principle
The system is designed so that high-level components do not depend on low-level implementations. Instead, both depend on abstractions (interfaces), which improves flexibility:

- `PasswordController`: Depends on the `AuthService` interface rather than a specific implementation.
- `MealPeriodController`: Relies on the `MealPeriodsService` abstraction for all meal period operations.
# Cohesion and Coupling
## High Cohesion
LCOM (Lack of Cohesion of Methods) values:
- AllergenTypeController : 0.0 (High cohesion)
- DiningLocationService : 0.0 (High cohesion)
- MenuItemsService : 0.0 (High cohesion)

## Loose Coupling
Example of loose coupling:
- `PasswordController`
    - **FANIN**: 0, **FANOUT**: 2
    - Manages password-related operations like reset or update. It operates independently of other modules and only communicates with necessary services.
    - `PasswordController` depends on abstract service interfaces  `AuthService`, not concrete implementations:
   ```java
   @Controller
   @RequestMapping("/")
   public class PasswordController {
   private final AuthService authService;
   
       public PasswordController(AuthService authService) {
           this.authService = authService;
       }
   
       @PostMapping("/forgot-password")
       public ResponseEntity<?> forgotPassword(@RequestBody PasswordResetDto passwordResetDto) {
           authService.initiatePasswordReset(passwordResetDto.getEmail());
           return ResponseEntity.ok("Password reset link sent.");
       }
   }
   ```

- `MealPeriodController`
    - **FANIN**: 1, **FANOUT**: 2
    - Handles API endpoints related to meal periods. It interacts with only two other components, keeping its integration points limited and controlled.
    - `MealPeriodController`  depends on abstract service interfaces `MealPeriodsService`, not concrete implementations:
   ```java
   @RestController
   @RequestMapping("/api/period")
   public class MealPeriodController {
   
       @Autowired
       private MealPeriodsService mealPeriodsService;
   
       @GetMapping
       public List<MealPeriod> getAllMealPeriods() {
           return mealPeriodsService.getAllMealPeriods();
       }
   }
   ```

## 📊 Code Coverage Summary

| Package/Module | Class % | Method % | Line % | Branch % |
|-------|---------|----------|--------|-----------|
| com.applaud.fitbite | 91%     | 81%      | 78%    | 65%       |
| builder | 85%     | 77%      | 78%    | 66%       |
| controller | 100%    | 92%      | 87%    | 87%       |
| dto   | 88%     | 81%      | 76%    | 100%      |
| model | 90%     | 73%      | 75%    | 50%       |
| responses | 100%    | 65%      | 71%    | 100%      |
| services | 100%    | 97%      | 95%    | 87%       |
| utils | 100%    | 100%     | 75%    | 42%       |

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


