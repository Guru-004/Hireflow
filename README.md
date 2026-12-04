# HireFlow – Job Application Tracker

HireFlow is a full-stack job application tracking application that helps users organise, monitor and manage their job search in one place.

## Features

- **User Authentication:** Registration and login with JWT-based authentication.
- **Secure Passwords:** Password hashing using BCrypt.
- **Application Management:** Create, view, update and delete job applications.
- **Search:** Search applications by company, position and location.
- **Filtering:** Filter applications by application status.
- **Sorting:** Sort applications by date, salary and company.
- **Pagination:** Navigate application records efficiently.
- **Data Isolation:** Each user can access only their own applications.
- **Input Validation:** Validation for required fields, salary and dates.
- **Error Handling:** Centralised exception handling with meaningful HTTP responses.

## Tech Stack

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT Authentication
- Maven

**Frontend**
- React
- JavaScript
- Axios
- Vite

**Database**
- MySQL

## Project Structure

```text
hireflow/
├── src/
│   └── main/
│       ├── java/
│       └── resources/
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
├── pom.xml
└── README.md
```

## Running the Application

### Prerequisites
- Java
- Node.js and npm
- MySQL
- Git

### 1. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE hireflow_db;
```

### 2. Backend Configuration

Configure these environment variables:

```text
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_generated_secret+Xw=
```

Optional variables:

```text
DB_URL=jdbc:mysql://localhost:3306/hireflow_db
DB_USERNAME=root
PORT=8081
JWT_EXPIRATION=86400000
FRONTEND_URL=http://localhost:5173
```

Run the backend:

```bash
./mvnw spring-boot:run
```

On Windows:

```cmd
.\mvnw spring-boot:run
```

Backend runs at `http://localhost:8081`.

### 3. Frontend Setup

Navigate to the frontend directory:

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login user |
| GET | `/api/applications` | Get applications |
| GET | `/api/applications/page` | Get paginated applications |
| POST | `/api/applications` | Create application |
| PUT | `/api/applications/{id}` | Update application |
| DELETE | `/api/applications/{id}` | Delete application |

Application endpoints require JWT authentication.

## Security

- JWT-based authentication.
- BCrypt password hashing.
- User-specific application access.
- Environment variables for sensitive configuration.

**Never commit database passwords or JWT secrets to version control.**