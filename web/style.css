
const API = "";

let reportData = [];
let studentData = [];

async function api(url, options = {}) {
    const response = await fetch(API + url, options);
    const text = await response.text();

    let data;
    try {
        data = text ? JSON.parse(text) : {};
    } catch {
        data = text;
    }

    if (!response.ok) {
        throw new Error(
            typeof data === "string" ? data : (data.error || "Request failed")
        );
    }

    return data;
}

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

function showMessage(message) {
    alert(message);
}

function showPage(page, button) {
    document.querySelectorAll(".page").forEach(section => {
        section.classList.add("hidden");
    });

    document.getElementById(page).classList.remove("hidden");

    document.querySelectorAll(".nav-link").forEach(link => {
        link.classList.remove("active");
    });

    if (button) {
        button.classList.add("active");
    } else {
        document.querySelectorAll(".nav-link").forEach(link => {
            if (link.textContent.trim().toLowerCase() === page) {
                link.classList.add("active");
            }
        });
    }

    const titles = {
        dashboard: "Dashboard",
        students: "Students Management",
        attendance: "Attendance Management"
    };

    document.getElementById("pageTitle").textContent = titles[page];

    if (page === "dashboard") loadDashboard();
    if (page === "students") loadStudents();
    if (page === "attendance") loadAttendance();
}

// ----------------------------------
// OVERALL DASHBOARD REPORT
// ----------------------------------

async function loadDashboard() {
    const table = document.getElementById("reportTable");
    table.innerHTML = `<tr><td colspan="7">Loading report...</td></tr>`;

    try {
        const data = await api("/api/summary");

        reportData = data.students || [];

        document.getElementById("totalStudents").textContent =
            data.totalStudents ?? 0;

        document.getElementById("classAverage").textContent =
            Number(data.classAverage || 0).toFixed(1) + "%";

        document.getElementById("goodAttendance").textContent =
            data.goodAttendance ?? 0;

        document.getElementById("lowAttendance").textContent =
            data.lowAttendance ?? 0;

        renderReport();
        renderAttendanceBars();

    } catch (error) {
        table.innerHTML =
            `<tr><td colspan="7">Unable to load report: ${escapeHTML(error.message)}</td></tr>`;
    }
}

function renderReport() {
    const table = document.getElementById("reportTable");
    const search = document.getElementById("reportSearch")
        .value.trim().toLowerCase();

    const filtered = reportData.filter(student =>
        String(student.id).toLowerCase().includes(search) ||
        String(student.name).toLowerCase().includes(search)
    );

    if (filtered.length === 0) {
        table.innerHTML =
            `<tr><td colspan="7">No student records found.</td></tr>`;
        return;
    }

    table.innerHTML = filtered.map(student => {
        const percentage = Number(student.percentage || 0);
        const good = percentage >= 75;

        return `
            <tr>
                <td>${escapeHTML(student.id)}</td>
                <td>${escapeHTML(student.name)}</td>
                <td>${student.presentDays}</td>
                <td>${student.absentDays}</td>
                <td>${student.totalDays}</td>
                <td><strong>${percentage.toFixed(1)}%</strong></td>
                <td>
                    <span class="${good ? "status-good" : "status-warning"}">
                        ${good ? "Good" : "Warning"}
                    </span>
                </td>
            </tr>
        `;
    }).join("");
}

function renderAttendanceBars() {
    const container = document.getElementById("attendanceBars");

    if (reportData.length === 0) {
        container.innerHTML = "<p>No attendance records available.</p>";
        return;
    }

    container.innerHTML = reportData.map(student => {
        const percentage = Math.max(
            0,
            Math.min(100, Number(student.percentage || 0))
        );

        return `
            <div class="bar-item">
                <span>${escapeHTML(student.name)}</span>
                <div class="bar-track">
                    <div class="bar-fill"
                         style="width: ${percentage}%"></div>
                </div>
                <strong>${percentage.toFixed(1)}%</strong>
            </div>
        `;
    }).join("");
}

// ----------------------------------
// CSV EXPORT
// ----------------------------------

function exportCSV() {
    if (reportData.length === 0) {
        showMessage("No attendance report available to export.");
        return;
    }

    const headers = [
        "Student ID",
        "Student Name",
        "Present Days",
        "Absent Days",
        "Total Days",
        "Attendance Percentage",
        "Status"
    ];

    const rows = reportData.map(student => [
        student.id,
        student.name,
        student.presentDays,
        student.absentDays,
        student.totalDays,
        Number(student.percentage || 0).toFixed(1) + "%",
        student.status
    ]);

    const csv = [headers, ...rows]
        .map(row => row.map(value =>
            `"${String(value ?? "").replace(/"/g, '""')}"`
        ).join(","))
        .join("\r\n");

    const blob = new Blob(["\uFEFF" + csv], {
        type: "text/csv;charset=utf-8;"
    });

    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");

    link.href = url;
    link.download = "Overall_Attendance_Report.csv";
    link.click();

    URL.revokeObjectURL(url);
}

// ----------------------------------
// STUDENT MANAGEMENT
// ----------------------------------

async function loadStudents() {
    const table = document.getElementById("studentTable");

    try {
        studentData = await api("/api/students");
        renderStudents();
    } catch (error) {
        table.innerHTML =
            `<tr><td colspan="4">${escapeHTML(error.message)}</td></tr>`;
    }
}

function renderStudents() {
    const table = document.getElementById("studentTable");
    const search = document.getElementById("search")
        .value.trim().toLowerCase();

    const filtered = studentData.filter(student =>
        String(student.id).toLowerCase().includes(search) ||
        String(student.name).toLowerCase().includes(search) ||
        String(student.department).toLowerCase().includes(search)
    );

    if (filtered.length === 0) {
        table.innerHTML =
            `<tr><td colspan="4">No students found.</td></tr>`;
        return;
    }

    table.innerHTML = filtered.map(student => `
        <tr>
            <td>${escapeHTML(student.id)}</td>
            <td>${escapeHTML(student.name)}</td>
            <td>${escapeHTML(student.department)}</td>
            <td>
                <button class="danger-btn"
                    onclick="deleteStudent('${encodeURIComponent(student.id)}')">
                    Delete
                </button>
            </td>
        </tr>
    `).join("");
}

document.getElementById("studentForm").addEventListener("submit", async event => {
    event.preventDefault();

    const student = {
        id: document.getElementById("studentId").value,
        name: document.getElementById("studentName").value.trim(),
        department: document.getElementById("department").value.trim()
    };

    try {
        await api("/api/students", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams(student)
        });

        showMessage("Student added successfully!");
        event.target.reset();

        await loadStudents();
        await loadDashboard();

    } catch (error) {
        showMessage("Unable to add student: " + error.message);
    }
});

async function deleteStudent(id) {
    if (!confirm("Are you sure you want to delete this student?")) {
        return;
    }

    try {
        await api("/api/students?id=" + id, {
            method: "DELETE"
        });

        showMessage("Student deleted successfully!");

        await loadStudents();
        await loadDashboard();

    } catch (error) {
        showMessage("Unable to delete student: " + error.message);
    }
}

// ----------------------------------
// ATTENDANCE MANAGEMENT
// ----------------------------------

function getToday() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

async function loadAttendance() {
    const dateInput = document.getElementById("attendanceDate");
    const table = document.getElementById("attendanceTable");

    if (!dateInput.value) {
        dateInput.value = getToday();
    }

    table.innerHTML =
        `<tr><td colspan="4">Loading students...</td></tr>`;

    try {
        const [students, records] = await Promise.all([
            api("/api/students"),
            api("/api/attendance?date=" +
                encodeURIComponent(dateInput.value))
        ]);

        const attendanceMap = new Map(
            records.map(record => [
                String(record.studentId),
                record.status
            ])
        );

        if (students.length === 0) {
            table.innerHTML =
                `<tr><td colspan="4">No students registered.</td></tr>`;
            return;
        }

        table.innerHTML = students.map(student => {
            const status = attendanceMap.get(String(student.id)) || "Present";

            return `
                <tr>
                    <td>${escapeHTML(student.id)}</td>
                    <td>${escapeHTML(student.name)}</td>
                    <td>${escapeHTML(student.department)}</td>
                    <td>
                        <select class="attendance-status"
                                data-student-id="${escapeHTML(student.id)}">
                            <option value="Present"
                                ${status === "Present" ? "selected" : ""}>
                                Present
                            </option>
                            <option value="Absent"
                                ${status === "Absent" ? "selected" : ""}>
                                Absent
                            </option>
                        </select>
                    </td>
                </tr>
            `;
        }).join("");

    } catch (error) {
        table.innerHTML =
            `<tr><td colspan="4">${escapeHTML(error.message)}</td></tr>`;
    }
}

async function saveAttendance() {
    const date = document.getElementById("attendanceDate").value;
    const selects = document.querySelectorAll(".attendance-status");

    if (!date) {
        showMessage("Please select an attendance date.");
        return;
    }

    if (selects.length === 0) {
        showMessage("No students available.");
        return;
    }

    try {
        for (const select of selects) {
            const record = {
                studentId: select.dataset.studentId,
                date: date,
                status: select.value
            };

            await api("/api/attendance", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: new URLSearchParams(record)
            });
        }

        showMessage("Attendance saved successfully!");

        await loadAttendance();
        await loadDashboard();

    } catch (error) {
        showMessage("Unable to save attendance: " + error.message);
    }
}

// ----------------------------------
// PAGE INITIALIZATION
// ----------------------------------

document.getElementById("search").addEventListener("input", renderStudents);

document.getElementById("attendanceDate").value = getToday();

document.getElementById("attendanceDate").addEventListener(
    "change",
    loadAttendance
);

loadDashboard();
