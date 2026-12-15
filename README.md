# Smart Attendance Management System

A web-based attendance management application developed using Java, HTML, CSS, and JavaScript. The system allows users to manage student records, mark attendance, and view attendance statistics through a dashboard.

## 🚀 Features

- **Dashboard:** View attendance statistics.
- **Student Management:** Add, view, and delete student records.
- **Attendance Management:** Mark students as Present or Absent.
- **Attendance Records:** View attendance information.
- **Statistics:** Calculate attendance percentage.
- **Data Persistence:** Store student and attendance records in text files.

## 🛠️ Technologies Used

- **Backend:** Java
- **Frontend:** HTML, CSS, JavaScript
- **Server:** Java HTTP Server (`com.sun.net.httpserver`)
- **Data Storage:** File Handling
- **Version Control:** Git and GitHub

## 📂 Project Structure

```text
SmartAttendanceSystem/
│
├── src/
│   ├── Main.java
│   ├── Student.java
│   ├── Attendance.java
│   └── Server.java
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

## ⚙️ Requirements

- Java JDK 11 or above
- Git
- Web browser
- VS Code (recommended)

## ▶️ How to Run the Project

### 1. Clone the Repository

```bash
git clone https://github.com/mukilsabari/SmartAttendanceSystem.git
```

### 2. Open the Project Folder

```bash
cd SmartAttendanceSystem
```

### 3. Compile the Java Files

```bash
javac --add-modules jdk.httpserver -d out src/Student.java src/Attendance.java src/Main.java src/Server.java
```

### 4. Run the Application

```bash
java --add-modules jdk.httpserver -cp out Main
```

### 5. Open in Browser

Visit:

http://localhost:8081

## 💡 Learning Outcomes

- Understanding Java Object-Oriented Programming.
- Working with Java HTTP Server.
- Connecting frontend and backend.
- Handling HTTP requests and responses.
- Managing data using Java file handling.
- Using Git and GitHub for version control.

---

⭐ If you find this project useful, consider giving it a star!
