# Employee Management System

A comprehensive Employee Management System built with Spring Boot, featuring employee management, leave tracking, and attendance monitoring.

## Features

- **Authentication & Authorization**: JWT-based authentication with role-based access control
- **Employee Management**: CRUD operations for employee data
- **Department Management**: Organize employees by departments
- **Leave Management**: Apply, approve, and track leave requests with balance tracking
- **Attendance Tracking**: Check-in/check-out system with working hours calculation
- **Role-Based Access**: Four roles (Admin, HR, Manager, Employee) with different permissions

## Technologies Used

- **Backend**: Spring Boot 3.2.0
- **Database**: MySQL (Production), H2 (Testing)
- **Security**: Spring Security with JWT
- **ORM**: Hibernate/JPA
- **Build Tool**: Maven
- **Testing**: JUnit 5, MockMvc

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

## Installation

### 1. Clone the repository
```bash
git clone https://github.com/yourusername/employee-management-system.git
cd employee-management-system
```

### 2. Configure MySQL Database
Create a database named `ems_db`:
```sql
CREATE DATABASE ems_db;
```

Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ems_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Build the project
```bash
mvn clean install
```

### 4. Run the application
```bash
mvn spring-boot:run
```

The application will start at `http://localhost:8080`

## Default Admin Credentials

After first startup, use these credentials to login:
- **Username**: admin
- **Password**: admin123

**⚠️ Important**: Change the admin password after first login!

## API Documentation

### Authentication Endpoints

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "id": 1,
    "username": "admin",
    "email": "admin@ems.com",
    "roles": ["ROLE_ADMIN"]
  }
}
```

#### Register User (Admin only)
```http
POST /api/auth/register
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "john.doe",
  "email": "john.doe@example.com",
  "password": "password123",
  "roles": ["ROLE_EMPLOYEE"]
}
```

### Employee Endpoints

#### Create Employee (Admin/HR)
```http
POST /api/employees
Authorization: Bearer <token>
Content-Type: application/json

{
  "employeeId": "EMP001",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "9876543210",
  "dateOfBirth": "1990-05-15",
  "gender": "MALE",
  "designation": "Software Engineer",
  "salary": 75000,
  "joiningDate": "2024-01-15",
  "departmentId": 1
}
```

#### Get All Employees (Admin/HR/Manager)
```http
GET /api/employees?page=0&size=10&search=john&departmentId=1
Authorization: Bearer <token>
```

#### Get Employee by ID
```http
GET /api/employees/1
Authorization: Bearer <token>
```

#### Update Employee (Admin/HR)
```http
PUT /api/employees/1
Authorization: Bearer <token>
Content-Type: application/json

{
  "employeeId": "EMP001",
  "firstName": "John",
  "lastName": "Doe",
  ...
}
```

#### Delete Employee (Admin)
```http
DELETE /api/employees/1
Authorization: Bearer <token>
```

### Leave Endpoints

#### Apply for Leave
```http
POST /api/leaves
Authorization: Bearer <token>
Content-Type: application/json

{
  "leaveType": "ANNUAL_LEAVE",
  "startDate": "2024-03-01",
  "endDate": "2024-03-05",
  "reason": "Family vacation"
}
```

#### Approve Leave (Admin/HR/Manager)
```http
PUT /api/leaves/1/approve
Authorization: Bearer <token>
```

#### Reject Leave (Admin/HR/Manager)
```http
PUT /api/leaves/1/reject?reason=Not enough coverage
Authorization: Bearer <token>
```

#### Get Leave Balance
```http
GET /api/leaves/balance/1
Authorization: Bearer <token>
```

### Attendance Endpoints

#### Check In
```http
POST /api/attendance/check-in
Authorization: Bearer <token>
```

#### Check Out
```http
POST /api/attendance/check-out
Authorization: Bearer <token>
```

#### Get Attendance Records
```http
GET /api/attendance/employee/1?startDate=2024-01-01&endDate=2024-12-31
Authorization: Bearer <token>
```

## Running Tests

Run all tests:
```bash
mvn test
```

Run specific test class:
```bash
mvn test -Dtest=EmployeeServiceTest
```

## Project Structure
```
src/
├── main/
│   ├── java/com/ems/
│   │   ├── config/         # Configuration classes
│   │   ├── controller/     # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA entities
│   │   ├── enums/          # Enumerations
│   │   ├── exception/      # Exception handling
│   │   ├── repository/     # Data repositories
│   │   ├── security/       # Security configuration
│   │   └── service/        # Business logic
│   └── resources/
│       ├── application.properties
│       └── application-test.properties
└── test/
    └── java/com/ems/       # Test classes
```

## Roles and Permissions

### ADMIN
- Full system access
- Can manage all entities
- Can delete employees and departments

### HR
- Manage employees and departments
- View all leaves and attendance
- Approve/reject leaves

### MANAGER
- View department employees
- Approve/reject department leaves
- View department attendance

### EMPLOYEE
- View own profile
- Apply for leave
- Mark attendance
- View own leave balance and history

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License.

## Contact

Your Name - your.email@example.com

Project Link: [https://github.com/yourusername/employee-management-system](https://github.com/yourusername/employee-management-system)