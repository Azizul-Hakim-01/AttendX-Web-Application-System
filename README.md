# AttendX Web Application System

**A Web-Based Attendance Management System with Face Recognition and GPS Geofencing**

AttendX is a web-based attendance management application developed to simplify and improve attendance management in educational institutions. The system provides a centralized platform for administrators, faculty members, and students to manage, record, monitor, and analyze attendance.

The application combines traditional manual attendance with automated face recognition and GPS-based geofencing to provide a more convenient and organized attendance management process.

---

## 1. Project Overview

Managing attendance manually can be time-consuming and difficult to maintain. AttendX addresses these challenges through a centralized web application that provides attendance management, student and faculty administration, attendance analytics, and automated attendance verification.

The system has three main user roles:

- **ADMIN:** Manages students, faculty members, subjects, enrollments, and system information.
- **FACULTY:** Manages attendance for assigned subjects, views attendance records, and accesses reports and analytics.
- **STUDENT:** Views personal attendance records, subject-wise attendance percentages, and attendance information.

---

## 2. Key Features

### Authentication and Security
- Secure login and authentication.
- JWT-based authentication.
- BCrypt password hashing.
- Role-based access control.
- Forgot password and password reset functionality.

### Student Management
- Add, update, view, and delete student information.
- Manage student records.
- Soft deletion and recovery of deleted records.

### Faculty Management
- Manage faculty information.
- Assign faculty members to subjects.
- Control access to assigned subjects.

### Subject and Enrollment Management
- Create and manage subjects.
- Enroll students in subjects.
- Manage enrollment records.

### Attendance Management
- Manually mark student attendance.
- Bulk attendance marking.
- Record attendance as PRESENT or ABSENT.
- View attendance records and history.
- Calculate subject-wise attendance percentages.

### Face Recognition Attendance
- OpenCV-based face recognition.
- LBPH (Local Binary Patterns Histograms) recognition algorithm.
- Face enrollment and recognition.
- Automatic attendance marking after successful verification.

### GPS Geofencing
- Obtain the browser's GPS location.
- Verify the user's location against a configured geofence.
- Check GPS accuracy and distance from the configured location.
- Allow face-based attendance only when location verification succeeds.

### Analytics and Reports
- Attendance statistics and analytics.
- Attendance percentage calculations.
- Low-attendance monitoring.
- Calculation of additional classes needed to reach the 75% attendance threshold.
- Attendance prediction and risk classification.
- PDF and Excel report exports.

### Additional Features
- Recently Deleted section.
- Soft-delete and recovery functionality.
- Password recovery with time-limited reset links.

---

## 3. System Architecture

AttendX follows a multi-layer architecture consisting of a frontend, backend, database, and face-recognition service.

| Component | Technology | Responsibility |
|---|---|---|
| Frontend | React | User interface and interactions |
| Backend | Java, Spring Boot | Business logic and REST APIs |
| Database | MySQL | Persistent data storage |
| Face Recognition Service | Python, Flask, OpenCV | Face verification and GPS validation |

### Face Recognition Attendance Workflow

1. The user logs into AttendX.
2. The user selects the face attendance option.
3. The system captures an image through the camera.
4. The Flask service performs face recognition using LBPH.
5. The browser requests the user's GPS location.
6. The service checks the location against the configured geofence.
7. If verification succeeds, the Flask service communicates with the Spring Boot backend.
8. The backend saves the attendance record.
9. The application displays the attendance result.

---

## 4. Technologies Used

### Frontend
- React
- JavaScript
- HTML5
- CSS3
- Vite

### Backend
- Java
- Spring Boot
- Spring Security
- JWT
- BCrypt

### Database
- MySQL

### Face Recognition
- Python
- Flask
- OpenCV
- LBPH Face Recognizer

### Development Tools
- Visual Studio Code
- IntelliJ IDEA
- MySQL Workbench
- Postman
- Google Chrome
- PowerShell

---

## 5. System Requirements

The following software is required to run the project locally:

| Software | Requirement |
|---|---|
| Operating System | Windows 10/11 or compatible OS |
| Java | JDK 17 |
| Node.js | Node.js and npm |
| Python | Python 3.12 |
| Database | MySQL 8.0 |
| Browser | Google Chrome or compatible browser |

A working webcam and location-enabled browser are required for face recognition and GPS-based attendance.

---

## 6. Project Structure

```text
AttendX/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   ├── .mvn/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
│
├── face-recognition-module/
│   ├── app.py
│   ├── dataset/
│   ├── trainer/
│   └── geofence_config.json
│
├── database/
│
├── package.json
├── package-lock.json
└── .gitignore
```

*Note: Private face datasets, trained recognition models, local database backups, and generated build files are excluded from the public repository.*

---

## 7. Installation and Setup

Follow these steps to run AttendX on your local machine.

### Step 1: Clone the Repository

```bash
git clone https://github.com/Azizul-Hakim-01/AttendX-Web-Application-System.git
```

Navigate to the project directory:

```bash
cd AttendX-Web-Application-System
```

### Step 2: Configure MySQL Database

1. Install and start MySQL Server.
2. Create a database named:

```sql
CREATE DATABASE attendx_local;
```

3. Configure the database username, password, and connection URL in the backend configuration.
4. Initialize the required database schema before starting the backend.

### Step 3: Configure the Backend

Navigate to the backend directory:

```bash
cd backend
```

Use `src/main/resources/application.properties.example` as a reference and create your local `application.properties` file.

Configure the following settings with your own values:

- MySQL database URL.
- Database username and password.
- JWT secret.
- Email configuration.
- Flask service authentication key.
- Frontend application URL.

**Important:** Never publish actual passwords, JWT secrets, email credentials, or service keys.

Run the backend using the Maven wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### Step 4: Configure the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs at the Vite development URL, usually:

```text
http://localhost:5173
```

### Step 5: Configure the Face Recognition Module

Open another terminal:

```powershell
cd face-recognition-module
```

Use Python 3.12 and install the required dependencies:

```powershell
py -3.12 -m pip install Flask opencv-contrib-python numpy requests
```

Configure the Flask service key to match the backend configuration.

Configure the GPS geofence centre and permitted radius in the local geofence configuration file.

Run the Flask service:

```powershell
py -3.12 app.py
```

The Flask service runs at:

```text
http://localhost:5000
```

**Note:** Face recognition requires locally enrolled face data and a trained recognition model. These private files are not included in the public repository and must be prepared locally.

---

## 8. Application Access

After successfully starting all required services:

| Service | Local Address |
|---|---|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Flask Face Recognition Service | http://localhost:5000 |

The frontend communicates with the Spring Boot backend, while the backend and Flask service work together to process face-based attendance.

---

## 9. Security Considerations

- Passwords are hashed using BCrypt.
- JWT is used for authentication.
- Role-based access control restricts unauthorized operations.
- Sensitive configuration values should be stored locally.
- Private face images and trained recognition models should not be uploaded to public repositories.
- GPS verification checks location and reported accuracy, but browser-based location is not completely resistant to spoofing.

---

## 10. Current Limitations

- The current implementation is a locally operated prototype.
- Online deployment and production infrastructure are not included.
- GPS accuracy depends on the device and browser.
- Face recognition performance may vary with lighting and camera quality.
- GPS geofencing currently uses a circular radius rather than an exact campus-boundary polygon.
- Additional anti-spoofing measures are needed for stronger location and identity verification.

---

## 11. Future Improvements

Potential future enhancements include:

- Online deployment and cloud hosting.
- Improved mobile-responsive user interface.
- Advanced face recognition techniques.
- More accurate campus-boundary geofencing.
- Stronger GPS anti-spoofing mechanisms.
- Email and real-time attendance notifications.
- Cloud database and automated backups.
- Improved attendance analytics and prediction.

---

## 12. Project Information

| Information | Details |
|---|---|
| Project Name | AttendX Web Application System |
| Institution | Bangladesh University of Business and Technology (BUBT) |
| Department | Computer Science and Engineering (CSE) |
| Project Type | Academic Software Engineering Project |
| Developer | Azizul Hakim |
| Team Size | 5 Members |
| Application Type | Web-Based Application |

---

## 13. Contributors

**Developed by Azizul Hakim**

Department of Computer Science and Engineering (CSE)  
Bangladesh University of Business and Technology (BUBT)

---

## 14. License

This project was developed for academic purposes as part of a university software engineering project.

---

**AttendX — Making Attendance Management Smarter, Simpler, and More Organized.**
