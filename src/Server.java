
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class Server {

    private static final int PORT = 8081;

    private static final Path DATA = Paths.get("data");
    private static final Path STUDENTS_FILE = DATA.resolve("students.txt");
    private static final Path ATTENDANCE_FILE = DATA.resolve("attendance.txt");

    public static void start() throws Exception {

        Files.createDirectories(DATA);

        loadData();

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0);

        server.createContext("/api/students", Server::studentsAPI);
        server.createContext("/api/attendance", Server::attendanceAPI);
        server.createContext("/api/stats", Server::statsAPI);
        server.createContext("/", Server::website);

        server.start();

        System.out.println("================================");
        System.out.println(" SMART ATTENDANCE SYSTEM");
        System.out.println("================================");
        System.out.println("Server started successfully!");
        System.out.println("Open: http://localhost:8081");
    }

    // Load saved data
    private static void loadData() throws IOException {

        if (Files.exists(STUDENTS_FILE)) {

            for (String line : Files.readAllLines(STUDENTS_FILE)) {

                String[] p = line.split("\\|", -1);

                if (p.length == 3) {
                    Main.students.add(new Student(
                            Integer.parseInt(p[0]), p[1], p[2]));
                }
            }
        }

        if (Files.exists(ATTENDANCE_FILE)) {

            for (String line : Files.readAllLines(ATTENDANCE_FILE)) {

                String[] p = line.split("\\|", -1);

                if (p.length == 3) {
                    Main.records.add(new Attendance(
                            Integer.parseInt(p[0]), p[1], p[2]));
                }
            }
        }
    }

    // Save students
    private static void saveStudents() throws IOException {

        List<String> lines = new ArrayList<>();

        for (Student s : Main.students) {
            lines.add(
                    s.getId() + "|" +
                            clean(s.getName()) + "|" +
                            clean(s.getDepartment()));
        }

        Files.write(STUDENTS_FILE, lines);
    }

    // Save attendance
    private static void saveAttendance() throws IOException {

        List<String> lines = new ArrayList<>();

        for (Attendance a : Main.records) {
            lines.add(
                    a.getStudentId() + "|" +
                            a.getDate() + "|" +
                            a.getStatus());
        }

        Files.write(ATTENDANCE_FILE, lines);
    }

    private static String clean(String value) {
        return value.replace("|", " ")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    // Read form data
    private static Map<String, String> parameters(HttpExchange ex)
            throws IOException {

        String body = new String(
                ex.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> map = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {

                map.put(
                        URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }

        return map;
    }

    // Read URL query parameter
    private static String query(HttpExchange ex, String key) {

        String q = ex.getRequestURI().getRawQuery();

        if (q == null)
            return "";

        for (String pair : q.split("&")) {

            String[] p = pair.split("=", 2);

            if (p.length == 2 &&
                    URLDecoder.decode(p[0], StandardCharsets.UTF_8).equals(key)) {

                return URLDecoder.decode(p[1], StandardCharsets.UTF_8);
            }
        }

        return "";
    }

    // Escape JSON text
    private static String escape(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    // Send response
    private static void send(
            HttpExchange ex,
            int status,
            String content,
            String type) throws IOException {

        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);

        ex.getResponseHeaders().set(
                "Content-Type", type + "; charset=UTF-8");

        ex.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void json(HttpExchange ex, String content)
            throws IOException {
        send(ex, 200, content, "application/json");
    }

    private static void error(
            HttpExchange ex, int status, String message) throws IOException {

        send(
                ex, status,
                "{\"error\":\"" + escape(message) + "\"}",
                "application/json");
    }

    // Student API
    private static void studentsAPI(HttpExchange ex) throws IOException {

        String method = ex.getRequestMethod();

        if (method.equals("GET")) {

            StringBuilder result = new StringBuilder("[");

            for (Student s : Main.students) {

                if (result.length() > 1)
                    result.append(",");

                result.append("{\"id\":").append(s.getId())
                        .append(",\"name\":\"").append(escape(s.getName()))
                        .append("\",\"department\":\"")
                        .append(escape(s.getDepartment()))
                        .append("\"}");
            }

            result.append("]");
            json(ex, result.toString());
            return;
        }

        if (method.equals("POST")) {

            try {
                Map<String, String> p = parameters(ex);

                int id = Integer.parseInt(p.get("id"));
                String name = p.get("name");
                String department = p.get("department");

                if (name == null || name.isBlank() ||
                        department == null || department.isBlank()) {
                    error(ex, 400, "Name and department are required");
                    return;
                }

                for (Student s : Main.students) {
                    if (s.getId() == id) {
                        error(ex, 409, "Student ID already exists");
                        return;
                    }
                }

                Main.students.add(
                        new Student(id, name, department));

                saveStudents();

                json(ex, "{\"message\":\"Student added successfully\"}");

            } catch (Exception e) {
                error(ex, 400, "Invalid student details");
            }

            return;
        }

        if (method.equals("DELETE")) {

            try {
                int id = Integer.parseInt(query(ex, "id"));

                boolean removed = Main.students.removeIf(
                        s -> s.getId() == id);

                if (!removed) {
                    error(ex, 404, "Student not found");
                    return;
                }

                Main.records.removeIf(
                        a -> a.getStudentId() == id);

                saveStudents();
                saveAttendance();

                json(ex, "{\"message\":\"Student deleted successfully\"}");

            } catch (Exception e) {
                error(ex, 400, "Invalid student ID");
            }

            return;
        }

        error(ex, 405, "Method not allowed");
    }

    // Attendance API
    private static void attendanceAPI(HttpExchange ex)
            throws IOException {

        if (ex.getRequestMethod().equals("GET")) {

            String date = query(ex, "date");

            if (date.isBlank()) {
                date = LocalDate.now().toString();
            }

            StringBuilder result = new StringBuilder("[");

            for (Attendance a : Main.records) {

                if (a.getDate().equals(date)) {

                    if (result.length() > 1)
                        result.append(",");

                    result.append("{\"studentId\":")
                            .append(a.getStudentId())
                            .append(",\"date\":\"")
                            .append(escape(a.getDate()))
                            .append("\",\"status\":\"")
                            .append(escape(a.getStatus()))
                            .append("\"}");
                }
            }

            result.append("]");
            json(ex, result.toString());
            return;
        }

        if (ex.getRequestMethod().equals("POST")) {

            try {
                Map<String, String> p = parameters(ex);

                int id = Integer.parseInt(p.get("studentId"));
                String date = p.get("date");
                String status = p.get("status");

                boolean exists = Main.students.stream()
                        .anyMatch(s -> s.getId() == id);

                if (!exists || date == null || status == null ||
                        !(status.equals("Present") ||
                                status.equals("Absent"))) {

                    error(ex, 400, "Invalid attendance details");
                    return;
                }

                LocalDate.parse(date);

                Main.records.removeIf(a -> a.getStudentId() == id &&
                        a.getDate().equals(date));

                Main.records.add(
                        new Attendance(id, date, status));

                saveAttendance();

                json(ex, "{\"message\":\"Attendance saved successfully\"}");

            } catch (Exception e) {
                error(ex, 400, "Invalid attendance details");
            }

            return;
        }

        error(ex, 405, "Method not allowed");
    }

    // Dashboard statistics API
    private static void statsAPI(HttpExchange ex) throws IOException {

        String date = query(ex, "date");

        if (date.isBlank()) {
            date = LocalDate.now().toString();
        }

        int total = Main.students.size();
        int present = 0;
        int absent = 0;

        for (Attendance a : Main.records) {

            if (a.getDate().equals(date)) {

                if (a.getStatus().equals("Present")) {
                    present++;
                } else if (a.getStatus().equals("Absent")) {
                    absent++;
                }
            }
        }

        double percentage = total == 0
                ? 0
                : present * 100.0 / total;

        json(ex,
                "{\"total\":" + total +
                        ",\"present\":" + present +
                        ",\"absent\":" + absent +
                        ",\"percentage\":" +
                        String.format(Locale.US, "%.1f", percentage) +
                        "}");
    }

    // Serve HTML, CSS and JavaScript
    private static void website(HttpExchange ex) throws IOException {

        String path = ex.getRequestURI().getPath();

        if (path.equals("/")) {
            path = "/index.html";
        }

        Path root = Paths.get("web").toAbsolutePath().normalize();

        Path file = root.resolve(path.substring(1)).normalize();

        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            error(ex, 404, "Page not found");
            return;
        }

        String name = file.getFileName().toString();

        String type;

        if (name.endsWith(".css")) {
            type = "text/css";
        } else if (name.endsWith(".js")) {
            type = "application/javascript";
        } else {
            type = "text/html";
        }

        send(
                ex,
                200,
                Files.readString(file),
                type);
    }
}
