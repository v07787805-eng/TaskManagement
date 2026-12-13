# Task Management API
SonarCloud analysis trigger
## Overview

The Task Management API is a RESTful backend application developed using Spring Boot. It provides functionality to manage users and tasks with CRUD operations, task searching, relational database integration, input validation, and exception handling.

The application follows a layered architecture to ensure proper separation of concerns and maintainable code.

## Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL / MySQL
- Maven
- REST API
- DTO (Data Transfer Object)
- Swagger / OpenAPI
- Jakarta Bean Validation

## Features

### User Management
- Create a new user
- Retrieve all users
- Retrieve a user by ID
- Update user details
- Delete a user

### Task Management
- Create a new task
- Retrieve all tasks
- Retrieve a task by ID
- Update task details
- Delete a task
- Assign tasks to users

### Task Search
- Search tasks by status
- Search tasks by assigned user

### Additional Features
- One-to-Many and Many-to-One JPA relationships
- DTO-based request and response handling
- Input validation
- Custom exception handling
- Global exception handling
- RESTful API design
- Swagger API documentation

## Project Architecture

The project follows a layered architecture:

```text
TaskManagement
│
├── Controller
│   ├── UserController
│   └── TaskController
│
├── Service
│   ├── UserService
│   ├── UserServiceImpl
│   ├── TaskService
│   └── TaskServiceImpl
│
├── Repository
│   ├── UserRepository
│   └── TaskRepository
│
├── Model
│   ├── User
│   ├── Task
│   ├── TaskStatus
│   └── TaskPriority
│
├── dto
│   ├── UserRequestDTO
│   ├── UserResponseDTO
│   ├── TaskRequestDTO
│   ├── TaskResponseDTO
│   └── TaskSearchResponseDTO
│
├── Exception
│   ├── ResourceNotFoundException
│   └── GlobalExceptionHandler
│
└── TaskManagementApplication
```

## Database Design

The application uses a relational database to store users and tasks.

### Entity Relationship

A user can have multiple tasks, while each task can be assigned to one user.

```java
// User Entity

@OneToMany(mappedBy = "assignedUser")
private List<Task> tasks = new ArrayList<>();
```

```java
// Task Entity

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "assigned_user_id")
private User assignedUser;
```

### Database Tables

**User Table**
- id
- name
- email

**Task Table**
- id
- title
- description
- status
- priority
- due_date
- assigned_user_id

The `assigned_user_id` column establishes the relationship between the Task and User tables.

## API Documentation

Swagger UI is used for API documentation and testing.

After starting the application, access Swagger UI at:

http://localhost:8080/swagger-ui/index.html

Swagger provides:
- API endpoint documentation
- Request and response schemas
- HTTP method details
- API execution through the browser

## API Endpoints

### User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create user |
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

### Task APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create task |
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/status/{status}` | Search tasks by status |
| GET | `/api/tasks/user/{userId}` | Search tasks by user |

*Note: Replace endpoint paths if your actual controller mappings differ.*

## Error Handling and Validation

The application implements proper error handling and input validation.

- Custom exceptions for resource not found scenarios
- Global exception handling using `@ControllerAdvice`
- Validation using Jakarta Bean Validation
- Meaningful error responses for invalid requests

## How to Run the Project

### Prerequisites

- Java JDK
- Maven
- PostgreSQL or MySQL
- IntelliJ IDEA

### Step 1: Clone the Repository

```bash
git clone <your-repository-url>
```

### Step 2: Configure the Database

Update `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/task_management
spring.datasource.username=root
spring.datasource.password=YOUR_OWN_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

*Use the appropriate JDBC URL and driver for your selected database.*

### Step 3: Run the Application

```bash
mvn spring-boot:run
```

Or run `TaskManagementApplication.java` directly from IntelliJ IDEA.

### Step 4: Access Swagger UI

http://localhost:8080/swagger-ui/index.html

## Git Workflow

All project changes are submitted through pull requests.

1. Create a feature branch.
2. Implement the required functionality.
3. Commit the changes.
4. Push the branch.
5. Create a pull request for review.

## Conclusion

The Task Management API demonstrates the development of a RESTful backend application using Spring Boot. It includes CRUD operations, relational database design, JPA relationships, DTOs, validation, exception handling, and Swagger API documentation.

This project was developed as part of Mini Project 1 in the 4-Week Intern Training Plan.
