# Civic Complaint Escalation System

A web-based complaint management system built with Spring Boot for citizens to report civic issues and administrators to manage and resolve them efficiently.

## Features

### For Citizens
- **User Registration & Authentication**: Secure account creation and login
- **Submit Complaints**: Report civic issues with title, description, category, and location
- **Track Status**: Real-time status updates (Submitted → In Progress → Delayed → Resolved)
- **View History**: Access all submitted complaints with filtering by status
- **Edit Complaints**: Modify complaints while in "Submitted" status

### For Administrators
- **Dashboard Overview**: Statistics and metrics on all complaints
- **Manage Complaints**: View, filter, and sort all citizen complaints
- **Update Status**: Change complaint status and add resolution remarks
- **Category Management**: Filter by categories (Water, Electricity, Sewage, Potholes, etc.)
- **Assignment Tracking**: Track which admin is handling each complaint

## Technology Stack

| Layer | Technology |
|-------|------------|
| Backend | Spring Boot 3.2.0 |
| Security | Spring Security with BCrypt |
| Database | PostgreSQL (production) / H2 (development) |
| ORM | Spring Data JPA / Hibernate |
| Frontend | Thymeleaf + HTML/CSS |
| Build Tool | Maven |

## Project Structure

```
complaint-system/
├── src/main/java/com/civic/
│   ├── config/          # Data initialization
│   ├── controller/      # MVC controllers
│   ├── model/           # Entity classes & enums
│   ├── repository/      # JPA repositories
│   ├── security/        # Security configuration
│   └── service/         # Business logic
├── src/main/resources/
│   ├── templates/       # Thymeleaf HTML views
│   └── application.properties
└── pom.xml
```

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL (optional, H2 available for dev)

### Run with H2 (Development)
```bash
git clone https://github.com/poornachandra2347-arch/complaint-system.git
cd complaint-system
mvn spring-boot:run
```

Access at: http://localhost:8080

### Run with PostgreSQL
1. Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/civic_complaints
spring.datasource.username=postgres
spring.datasource.password=yourpassword
```

2. Create database:
```sql
CREATE DATABASE civic_complaints;
```

3. Run application

## Demo Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Citizen | citizen1 | password123 |
| Citizen | citizen2 | password123 |

## Complaint Categories

- Water Supply
- Electricity
- Sewage
- Potholes
- Garbage Collection
- Street Lights
- Road Maintenance
- Public Transport
- Noise Pollution
- Other

## Complaint Status Workflow

```
[Submitted] → [In Progress] → [Resolved]
                    ↓
               [Delayed]
                    ↓
               [Resolved]
```

## API Endpoints

### Authentication
- `GET/POST /login` - Login page
- `GET/POST /register` - Citizen registration
- `GET /logout` - Logout

### Citizen
- `GET /complaints/my-complaints` - View my complaints
- `GET/POST /complaints/new` - Submit new complaint
- `GET /complaints/{id}` - View complaint details
- `GET/POST /complaints/{id}/edit` - Edit complaint

### Admin
- `GET /admin/dashboard` - Admin dashboard
- `GET /admin/complaints` - View all complaints
- `GET /admin/complaints/{id}` - View complaint details
- `POST /admin/complaints/{id}/status` - Update status
- `POST /admin/complaints/{id}/remarks` - Add remarks

## Screenshots

*Login Page, Citizen Dashboard, Admin Dashboard, Complaint Details*

## Future Enhancements

- [ ] File attachments for complaints
- [ ] Email notifications on status updates
- [ ] GIS map integration for location
- [ ] Mobile-responsive design improvements
- [ ] Analytics and reporting dashboard
- [ ] Multi-level admin hierarchy
- [ ] SMS notifications
- [ ] Citizen feedback/rating system

## Author

**Poorna Chandra**

## License

This project is open source and available under the [MIT License](LICENSE).
