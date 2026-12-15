
const $ = id => document.getElementById(id);

const today = new Date().toLocaleDateString("en-CA");
$("attendanceDate").value = today;

async function api(url, options = {}) {
    const response = await fetch(url, options);
    const data = await response.json();

    if (!response.ok) {
        throw new Error(data.error || "Something went wrong");
    }

    return data;
}

function showPage(page) {
    document.querySelectorAll(".page").forEach(section => {
        section.classList.add("hidden");
    });

    $(page).classList.remove("hidden");

    $("pageTitle").textContent =
        page.charAt(0).toUpperCase() + page.slice(1);

    if (page === "dashboard") loadDashboard();
    if (page === "students") loadStudents();
    if (page === "attendance") loadAttendance();
}

async function loadDashboard() {
    try {
        const stats = await api("/api/stats?date=" + $("attendanceDate").value);

        $("total").textContent = stats.total;
        $("present").textContent = stats.present;
        $("absent").textContent = stats.absent;
        $("percentage").textContent = stats.percentage + "%";
    } catch (error) {
        alert(error.message);
    }
}

async function loadStudents() {
    try {
        const students = await api("/api/students");
        const search = $("search").value.toLowerCase();

        const filtered = students.filter(s =>
            String(s.id).includes(search) ||
            s.name.toLowerCase().includes(search)
        );

        const table = $("studentTable");
        table.replaceChildren();

        filtered.forEach(s => {
            const row = document.createElement("tr");

            [s.id, s.name, s.department].forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            });

            const action = document.createElement("td");
            const button = document.createElement("button");
            button.textContent = "Delete";
            button.onclick = () => deleteStudent(s.id);

            action.appendChild(button);
            row.appendChild(action);
            table.appendChild(row);
        });

    } catch (error) {
        alert(error.message);
    }
}

$("studentForm").addEventListener("submit", async event => {
    event.preventDefault();

    const details = new URLSearchParams({
        id: $("studentId").value,
        name: $("studentName").value.trim(),
        department: $("department").value.trim()
    });

    try {
        const result = await api("/api/students", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: details
        });

        alert(result.message);
        $("studentForm").reset();
        loadStudents();
        loadDashboard();

    } catch (error) {
        alert(error.message);
    }
});

async function deleteStudent(id) {
    if (!confirm("Are you sure you want to delete this student?")) {
        return;
    }

    try {
        const result = await api("/api/students?id=" + id, {
            method: "DELETE"
        });

        alert(result.message);
        loadStudents();
        loadDashboard();

    } catch (error) {
        alert(error.message);
    }
}

async function loadAttendance() {
    try {
        const [students, records] = await Promise.all([
            api("/api/students"),
            api("/api/attendance?date=" + $("attendanceDate").value)
        ]);

        const existing = new Map(
            records.map(r => [r.studentId, r.status])
        );

        const table = $("attendanceTable");
        table.replaceChildren();

        students.forEach(s => {
            const row = document.createElement("tr");

            [s.id, s.name, s.department].forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            });

            const statusCell = document.createElement("td");
            const select = document.createElement("select");

            ["Present", "Absent"].forEach(status => {
                const option = document.createElement("option");
                option.value = status;
                option.textContent = status;
                select.appendChild(option);
            });

            select.value = existing.get(s.id) || "Present";
            select.dataset.id = s.id;

            statusCell.appendChild(select);
            row.appendChild(statusCell);
            table.appendChild(row);
        });

    } catch (error) {
        alert(error.message);
    }
}

async function saveAttendance() {
    const selects = document.querySelectorAll(
        "#attendanceTable select"
    );

    const date = $("attendanceDate").value;

    if (!date) {
        alert("Please select a date");
        return;
    }

    try {
        for (const select of selects) {
            const details = new URLSearchParams({
                studentId: select.dataset.id,
                date: date,
                status: select.value
            });

            await api("/api/attendance", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: details
            });
        }

        alert("Attendance saved successfully!");
        loadDashboard();

    } catch (error) {
        alert(error.message);
    }
}

$("search").addEventListener("input", loadStudents);

$("attendanceDate").addEventListener("change", () => {
    loadAttendance();
    loadDashboard();
});

loadDashboard();
