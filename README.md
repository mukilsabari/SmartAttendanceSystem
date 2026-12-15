# Smart Attendance Management System

## About the Project

The Smart Attendance Management System is a Java-based web application developed to manage student information and attendance records efficiently.

The system provides a simple dashboard to monitor attendance, manage student details, and generate overall attendance reports. It helps users understand student attendance performance through statistics and visual summaries.

## Features

### 1. Dashboard
- Displays total registered students.
- Shows overall class attendance percentage.
- Displays students with good attendance (75% and above).
- Identifies students with low attendance (below 75%).
- Provides a student-wise attendance summary.
- Visualizes attendance percentages.

### 2. Student Management
- Add new students.
- View registered student details.
- Search students by ID or name.
- Delete student records.

### 3. Attendance Management
- Mark students as Present or Absent.
- Select attendance dates.
- Save attendance records.
- View previously recorded attendance.

### 4. Overall Attendance Reports
- Calculate each student's total present days.
- Calculate total absent days.
- Display total recorded attendance days.
- Calculate individual attendance percentages.
- Classify attendance as Good or Warning.
- Search student attendance reports.
- Export attendance reports as CSV files.

## Technologies Used

- **Backend:** Java
- **Frontend:** HTML, CSS, JavaScript
- **Server:** Java HTTP Server
- **Data Storage:** File Handling
- **Tools:** Visual Studio Code, Git, GitHub

## Project Structure

```text
SmartAttendanceSystem/
│
├── src/
│   ├── Main.java
│   ├── Server.java
│   ├── Student.java
│   └── Attendance.java
│
├── web/
│   ├── index.html
│   ├── style.css
│   └── script.js
│
├── data/
│   ├── students.txt
│   └── attendance.txt
│
├── .gitignore
└── README.md
```

## How to Run the Project

### Prerequisites
- Java JDK installed.
- Visual Studio Code or any Java-supported editor.
- Git (optional).

### Step 1: Clone the Repository

```bash
git clone https://github.com/mukilsabari/SmartAttendanceSystem.git
```

### Step 2: Open the Project

```bash
cd SmartAttendanceSystem
```

### Step 3: Compile the Java Files

```bash
javac --add-modules jdk.httpserver -d out src/Student.java src/Attendance.java src/Main.java src/Server.java
```

### Step 4: Run the Application

```bash
java --add-modules jdk.httpserver -cp out Main
```

### Step 5: Open in Browser

```text
http://localhost:8081
```

## Screenshots

Add screenshots of your actual application in this section.

### Dashboard
![Dashboard](screenshots/dashboard.png)

### Student Management
![Student Management](screenshots/students-page.png)

### Attendance Management
![Attendance Management](screenshots/attendance-page.png)

## What I Learned

While developing this project, I gained practical experience in:

- Java programming and object-oriented concepts.
- File handling and data management.
- Developing web interfaces using HTML, CSS and JavaScript.
- Connecting frontend applications with a Java backend.
- Handling HTTP requests and responses.
- Generating attendance reports and exporting CSV files.
- Using Git and GitHub for version control.

---

**Thanks for visiting my project!**
