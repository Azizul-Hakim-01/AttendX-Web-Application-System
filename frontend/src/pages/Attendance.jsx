import { useEffect, useState } from "react";
import api from "../api/axiosConfig";
import Sidebar from "../components/Sidebar";


const S = {
    root: {
        display: "flex",
        minHeight: "100vh",
        background: "#f0f2f7",
        fontFamily: "'DM Sans', 'Segoe UI', sans-serif",
    },
    main: {
        flex: 1,
        padding: "24px 28px",
        overflowY: "auto",
    },

    /* Page header */
    pageHeader: {
        marginBottom: "24px",
    },
    pageTitle: {
        fontSize: "22px",
        fontWeight: 700,
        color: "#0f172a",
        margin: 0,
    },
    pageSub: {
        fontSize: "13px",
        color: "#94a3b8",
        marginTop: "4px",
    },

    /* Stat cards */
    statsGrid: {
        display: "grid",
        gridTemplateColumns: "repeat(3, 1fr)",
        gap: "14px",
        marginBottom: "24px",
    },
    statCard: {
        background: "#ffffff",
        borderRadius: "14px",
        padding: "18px 20px",
        border: "0.5px solid #e2e8f0",
    },
    statCardTop: {
        display: "flex",
        alignItems: "center",
        justifyContent: "space-between",
        marginBottom: "14px",
    },
    statIcon: (bg) => ({
        width: "36px",
        height: "36px",
        borderRadius: "10px",
        background: bg,
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        fontSize: "18px",
    }),
    statVal: (color) => ({
        fontSize: "28px",
        fontWeight: 700,
        color: color || "#0f172a",
        lineHeight: 1,
    }),
    statLabel: {
        fontSize: "12px",
        color: "#94a3b8",
        marginTop: "5px",
    },
    statBadge: (up) => ({
        fontSize: "11px",
        fontWeight: 500,
        padding: "3px 8px",
        borderRadius: "20px",
        background: up ? "#f0fdf4" : "#fef2f2",
        color: up ? "#16a34a" : "#ef4444",
    }),

    /* Panel */
    panel: {
        background: "#ffffff",
        borderRadius: "14px",
        border: "0.5px solid #e2e8f0",
        padding: "20px",
        marginBottom: "20px",
    },
    panelTitle: {
        fontSize: "14px",
        fontWeight: 600,
        color: "#0f172a",
        marginBottom: "16px",
        display: "flex",
        alignItems: "center",
        gap: "8px",
    },

    /* Form row */
    formRow: {
        display: "flex",
        gap: "12px",
        flexWrap: "wrap",
        alignItems: "flex-end",
    },
    formGroup: {
        display: "flex",
        flexDirection: "column",
        gap: "6px",
    },
    label: {
        fontSize: "12px",
        fontWeight: 500,
        color: "#475569",
    },
    select: {
        padding: "9px 12px",
        borderRadius: "8px",
        border: "0.5px solid #cbd5e1",
        background: "#f8fafc",
        fontSize: "13px",
        color: "#0f172a",
        outline: "none",
        minWidth: "170px",
        cursor: "pointer",
    },
    input: {
        padding: "9px 12px",
        borderRadius: "8px",
        border: "0.5px solid #cbd5e1",
        background: "#f8fafc",
        fontSize: "13px",
        color: "#0f172a",
        outline: "none",
        width: "220px",
    },

    /* Buttons */
    btnPrimary: {
        background: "#6366f1",
        color: "#fff",
        border: "none",
        padding: "9px 20px",
        borderRadius: "8px",
        fontSize: "13px",
        fontWeight: 500,
        cursor: "pointer",
        display: "flex",
        alignItems: "center",
        gap: "6px",
    },
    btnDanger: {
        background: "#fef2f2",
        color: "#ef4444",
        border: "0.5px solid #fecaca",
        padding: "9px 20px",
        borderRadius: "8px",
        fontSize: "13px",
        fontWeight: 500,
        cursor: "pointer",
        display: "flex",
        alignItems: "center",
        gap: "6px",
    },
    btnSuccess: {
        background: "#f0fdf4",
        color: "#16a34a",
        border: "0.5px solid #bbf7d0",
        padding: "9px 20px",
        borderRadius: "8px",
        fontSize: "13px",
        fontWeight: 500,
        cursor: "pointer",
        display: "flex",
        alignItems: "center",
        gap: "6px",
    },
    btnIconDanger: {
        background: "#fef2f2",
        color: "#ef4444",
        border: "0.5px solid #fecaca",
        padding: "6px 12px",
        borderRadius: "6px",
        fontSize: "12px",
        fontWeight: 500,
        cursor: "pointer",
    },

    /* Toolbar */
    toolbar: {
        display: "flex",
        gap: "10px",
        flexWrap: "wrap",
        alignItems: "center",
        marginBottom: "16px",
    },

    /* Table */
    table: {
        width: "100%",
        borderCollapse: "collapse",
        fontSize: "13px",
    },
    th: {
        padding: "10px 14px",
        textAlign: "left",
        fontSize: "11px",
        fontWeight: 600,
        color: "#94a3b8",
        textTransform: "uppercase",
        letterSpacing: "0.6px",
        borderBottom: "0.5px solid #e2e8f0",
        background: "#f8fafc",
    },
    td: {
        padding: "12px 14px",
        borderBottom: "0.5px solid #f1f5f9",
        color: "#334155",
        verticalAlign: "middle",
    },
    badge: (present) => ({
        display: "inline-block",
        padding: "3px 10px",
        borderRadius: "20px",
        fontSize: "11px",
        fontWeight: 600,
        background: present ? "#f0fdf4" : "#fef2f2",
        color: present ? "#16a34a" : "#ef4444",
        border: `0.5px solid ${present ? "#bbf7d0" : "#fecaca"}`,
    }),
    emptyState: {
        textAlign: "center",
        padding: "48px 0",
        color: "#94a3b8",
        fontSize: "14px",
    },
};

/* ─────────────────────────────────────────
   Component
───────────────────────────────────────── */
function Attendance() {
    const [attendance, setAttendance] = useState([]);
    const [subjects, setSubjects] = useState([]);

    const [subjectId, setSubjectId] = useState("");
    const [attendanceDate, setAttendanceDate] = useState(() => {
        const now = new Date();
        const localDate = new Date(
            now.getTime() - now.getTimezoneOffset() * 60000
        );
        return localDate.toISOString().slice(0, 10);
    });

    const [roster, setRoster] = useState([]);
    const [presentStudentIds, setPresentStudentIds] = useState([]);
    const [rosterSearch, setRosterSearch] = useState("");
    const [rosterLoading, setRosterLoading] = useState(false);
    const [savingBulk, setSavingBulk] = useState(false);

    const [search, setSearch] = useState("");
    const [filterStatus, setFilterStatus] = useState("ALL");
    const [filterSubjectId, setFilterSubjectId] = useState("ALL");

    const role = localStorage.getItem("role");

    const getToken = () => localStorage.getItem("token");

    const authHeader = () => ({
        headers: { Authorization: `Bearer ${getToken()}` }
    });

    useEffect(() => {
        initializePage();
    }, []);

    const initializePage = async () => {
        try {
            if (role === "STUDENT") {
                const res = await api.get("/attendance/me", authHeader());
                setAttendance(res.data);
                return;
            }

            const subjectRes = await api.get("/subjects", authHeader());
            const subjectList = subjectRes.data;
            setSubjects(subjectList);

            if (role === "ADMIN") {
                const res = await api.get("/attendance", authHeader());
                setAttendance(res.data);
            }

            if (role === "FACULTY") {
                const results = await Promise.all(
                    subjectList.map(subject =>
                        api.get(
                            `/attendance/subject/${subject.id}`,
                            authHeader()
                        )
                    )
                );

                setAttendance(results.flatMap(res => res.data));
            }
        } catch (e) {
            console.error("Failed to load attendance page:", e);
            alert("Failed to load attendance data.");
        }
    };

    const loadAttendance = async () => {
        try {
            if (role === "STUDENT") {
                const res = await api.get("/attendance/me", authHeader());
                setAttendance(res.data);
            } else if (role === "ADMIN") {
                const res = await api.get("/attendance", authHeader());
                setAttendance(res.data);
            } else if (role === "FACULTY") {
                const results = await Promise.all(
                    subjects.map(subject =>
                        api.get(
                            `/attendance/subject/${subject.id}`,
                            authHeader()
                        )
                    )
                );

                setAttendance(results.flatMap(res => res.data));
            }
        } catch (e) {
            console.error("Failed to refresh attendance:", e);
        }
    };

    // Load enrolled students and previously saved attendance
    // whenever the selected subject or date changes.
    useEffect(() => {
        if (role === "STUDENT" || !subjectId || !attendanceDate) {
            setRoster([]);
            setPresentStudentIds([]);
            return;
        }

        let cancelled = false;

        const loadAttendanceSheet = async () => {
            setRosterLoading(true);
            setRoster([]);
            setPresentStudentIds([]);
            setRosterSearch("");

            try {
                const [enrollmentRes, attendanceRes] = await Promise.all([
                    api.get(
                        `/enrollments/subject/${subjectId}`,
                        authHeader()
                    ),
                    api.get(
                        `/attendance/subject/${subjectId}/date`,
                        {
                            ...authHeader(),
                            params: { attendanceDate }
                        }
                    )
                ]);

                if (cancelled) return;

                const enrolledStudents = enrollmentRes.data.map(enrollment => ({
                    id: enrollment.studentId,
                    name: enrollment.studentName,
                    rollNo: enrollment.rollNo
                }));

                const previouslyPresent = attendanceRes.data
                    .filter(record => record.status === "PRESENT")
                    .map(record => record.student.id);

                setRoster(enrolledStudents);
                setPresentStudentIds(previouslyPresent);
            } catch (e) {
                if (!cancelled) {
                    console.error("Failed to load attendance sheet:", e);
                    alert(
                        "Failed to load enrolled students or existing attendance."
                    );
                }
            } finally {
                if (!cancelled) {
                    setRosterLoading(false);
                }
            }
        };

        loadAttendanceSheet();

        return () => {
            cancelled = true;
        };
    }, [subjectId, attendanceDate, role]);

    const visibleRoster = roster.filter(student => {
        const query = rosterSearch.trim().toLowerCase();

        if (!query) return true;

        return (
            student.name?.toLowerCase().includes(query) ||
            student.rollNo?.toLowerCase().includes(query)
        );
    });

    const toggleStudent = (studentId) => {
        setPresentStudentIds(previous => {
            if (previous.includes(studentId)) {
                return previous.filter(id => id !== studentId);
            }

            return [...previous, studentId];
        });
    };

    // These actions affect visible students only.
    // Selections belonging to hidden students are preserved.
    const selectAllVisible = () => {
        const visibleIds = visibleRoster.map(student => student.id);

        setPresentStudentIds(previous => [
            ...new Set([...previous, ...visibleIds])
        ]);
    };

    const clearAllVisible = () => {
        const visibleIds = new Set(
            visibleRoster.map(student => student.id)
        );

        setPresentStudentIds(previous =>
            previous.filter(id => !visibleIds.has(id))
        );
    };

    const saveBulkAttendance = async () => {
        if (!subjectId || !attendanceDate) {
            alert("Please select a subject and attendance date.");
            return;
        }

        if (roster.length === 0) {
            alert("There are no enrolled students in this subject.");
            return;
        }

        if (!window.confirm(
            `Save attendance for ${roster.length} enrolled students?`
        )) {
            return;
        }

        try {
            setSavingBulk(true);

            await api.post(
                "/attendance/bulk",
                {
                    subjectId: Number(subjectId),
                    attendanceDate,
                    presentStudentIds: presentStudentIds.map(Number)
                },
                authHeader()
            );

            alert("Attendance saved successfully.");
            await loadAttendance();
        } catch (e) {
            console.error("Failed to save bulk attendance:", e);

            alert(
                e.response?.data?.message ||
                e.response?.data?.error ||
                "Failed to save attendance. Please try again."
            );
        } finally {
            setSavingBulk(false);
        }
    };

    const deleteAttendance = async (id) => {
        if (!window.confirm("Delete this attendance record?")) return;

        try {
            await api.delete(`/attendance/${id}`, authHeader());
            await loadAttendance();
        } catch (e) {
            console.error(e);
            alert("Failed to delete attendance record.");
        }
    };

    const downloadReport = async (format) => {
        try {
            const response = await api.get(
                `/reports/attendance/${format}`,
                {
                    params: {
                        search: search.trim() || undefined,
                        status: filterStatus,
                        subjectId: filterSubjectId === "ALL"
                            ? undefined
                            : filterSubjectId,
                    },
                    responseType: "blob",
                }
            );

            const mimeType = format === "pdf"
                ? "application/pdf"
                : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

            const blob = new Blob([response.data], { type: mimeType });
            const url = window.URL.createObjectURL(blob);
            const link = document.createElement("a");

            link.href = url;
            link.download = format === "pdf"
                ? "attendance-report.pdf"
                : "attendance-report.xlsx";

            document.body.appendChild(link);
            link.click();
            link.remove();

            setTimeout(() => {
                window.URL.revokeObjectURL(url);
            }, 1000);
        } catch (error) {
            console.error("Report download failed:", error);
            alert(
                `Failed to download ${format.toUpperCase()} report. Please check your login and permissions.`
            );
        }
    };

    const exportPdf = () => downloadReport("pdf");
    const exportExcel = () => downloadReport("excel");

    const filteredAttendance = attendance.filter((r) => {
        const matchesSearch = r.student?.name
            ?.toLowerCase()
            .includes(search.trim().toLowerCase());

        const matchesStatus =
            filterStatus === "ALL" || r.status === filterStatus;

        const matchesSubject =
            filterSubjectId === "ALL" ||
            String(r.subject?.id) === String(filterSubjectId);

        return matchesSearch && matchesStatus && matchesSubject;
    });

    const presentCount = attendance.filter(
        a => a.status === "PRESENT"
    ).length;

    const absentCount = attendance.filter(
        a => a.status === "ABSENT"
    ).length;

    const rate = attendance.length
        ? Math.round((presentCount / attendance.length) * 100)
        : 0;

    return (
        <div style={S.root}>
            <Sidebar />

            <main style={S.main}>
                <div style={S.pageHeader}>
                    <h1 style={S.pageTitle}>📋 Attendance Management</h1>
                    <p style={S.pageSub}>
                        Mark, filter and export student attendance records
                    </p>
                </div>

                {/* Statistics */}
                <div style={S.statsGrid}>
                    <div style={S.statCard}>
                        <div style={S.statCardTop}>
                            <div style={S.statIcon("#eff6ff")}>📊</div>
                            <span style={{
                                fontSize: "11px",
                                color: "#94a3b8",
                                fontWeight: 500
                            }}>
                                Total
                            </span>
                        </div>
                        <div style={S.statVal()}>{attendance.length}</div>
                        <div style={S.statLabel}>Total Records</div>
                    </div>

                    <div style={S.statCard}>
                        <div style={S.statCardTop}>
                            <div style={S.statIcon("#f0fdf4")}>✅</div>
                            <span style={S.statBadge(true)}>
                                {rate}% rate
                            </span>
                        </div>
                        <div style={S.statVal("#16a34a")}>
                            {presentCount}
                        </div>
                        <div style={S.statLabel}>Present</div>
                    </div>

                    <div style={S.statCard}>
                        <div style={S.statCardTop}>
                            <div style={S.statIcon("#fef2f2")}>X</div>
                            <span style={S.statBadge(false)}>Absent</span>
                        </div>
                        <div style={S.statVal("#ef4444")}>
                            {absentCount}
                        </div>
                        <div style={S.statLabel}>Absent</div>
                    </div>
                </div>

                {/* Bulk Attendance Sheet */}
                {role !== "STUDENT" && (
                    <div style={S.panel}>
                        <div style={S.panelTitle}>
                            Mark Class Attendance
                        </div>

                        <div style={{
                            ...S.formRow,
                            marginBottom: "20px"
                        }}>
                            <div style={S.formGroup}>
                                <label style={S.label}>Subject</label>
                                <select
                                    style={S.select}
                                    value={subjectId}
                                    onChange={e => setSubjectId(e.target.value)}
                                >
                                    <option value="">Select subject</option>
                                    {subjects.map(subject => (
                                        <option
                                            key={subject.id}
                                            value={subject.id}
                                        >
                                            {subject.subjectName}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div style={S.formGroup}>
                                <label style={S.label}>
                                    Attendance Date
                                </label>
                                <input
                                    type="date"
                                    style={S.select}
                                    value={attendanceDate}
                                    onChange={e =>
                                        setAttendanceDate(e.target.value)
                                    }
                                />
                            </div>
                        </div>

                        {!subjectId ? (
                            <div style={S.emptyState}>
                                Select a subject to load its enrolled students.
                            </div>
                        ) : rosterLoading ? (
                            <div style={S.emptyState}>
                                Loading enrolled students...
                            </div>
                        ) : (
                            <>
                                <div style={{
                                    display: "flex",
                                    justifyContent: "space-between",
                                    alignItems: "center",
                                    flexWrap: "wrap",
                                    gap: "12px",
                                    marginBottom: "14px"
                                }}>
                                    <div>
                                        <div style={{
                                            fontSize: "13px",
                                            fontWeight: 600,
                                            color: "#0f172a"
                                        }}>
                                            Enrolled Students: {roster.length}
                                        </div>
                                        <div style={{
                                            fontSize: "12px",
                                            color: "#64748b",
                                            marginTop: "4px"
                                        }}>
                                            Present: {presentStudentIds.length}
                                            {" · "}
                                            Absent: {
                                                Math.max(
                                                    0,
                                                    roster.length -
                                                    presentStudentIds.length
                                                )
                                            }
                                        </div>
                                    </div>

                                    <div style={{
                                        display: "flex",
                                        gap: "8px",
                                        flexWrap: "wrap"
                                    }}>
                                        <button
                                            type="button"
                                            style={S.btnSuccess}
                                            onClick={selectAllVisible}
                                            disabled={visibleRoster.length === 0}
                                        >
                                            Select All Visible
                                        </button>

                                        <button
                                            type="button"
                                            style={S.btnDanger}
                                            onClick={clearAllVisible}
                                            disabled={visibleRoster.length === 0}
                                        >
                                            Clear Visible
                                        </button>
                                    </div>
                                </div>

                                <div style={{
                                    ...S.toolbar,
                                    marginBottom: "12px"
                                }}>
                                    <input
                                        type="text"
                                        placeholder="Search by name or roll..."
                                        value={rosterSearch}
                                        onChange={e =>
                                            setRosterSearch(e.target.value)
                                        }
                                        style={S.input}
                                    />

                                    <span style={{
                                        fontSize: "12px",
                                        color: "#64748b"
                                    }}>
                                        Showing {visibleRoster.length} of {
                                            roster.length
                                        } students
                                    </span>
                                </div>

                                <div style={{ overflowX: "auto" }}>
                                    <table style={S.table}>
                                        <thead>
                                            <tr>
                                                <th style={{
                                                    ...S.th,
                                                    width: "65px"
                                                }}>
                                                    Present
                                                </th>
                                                <th style={S.th}>Student</th>
                                                <th style={S.th}>Roll No.</th>
                                                <th style={S.th}>Status</th>
                                            </tr>
                                        </thead>

                                        <tbody>
                                            {visibleRoster.length === 0 ? (
                                                <tr>
                                                    <td
                                                        colSpan={4}
                                                        style={S.emptyState}
                                                    >
                                                        {roster.length === 0
                                                            ? "No students are enrolled in this subject."
                                                            : "No matching students found."}
                                                    </td>
                                                </tr>
                                            ) : (
                                                visibleRoster.map(student => {
                                                    const isPresent =
                                                        presentStudentIds.includes(
                                                            student.id
                                                        );

                                                    return (
                                                        <tr
                                                            key={student.id}
                                                            style={{
                                                                transition: "background 0.1s"
                                                            }}
                                                            onMouseEnter={e =>
                                                                e.currentTarget.style.background =
                                                                    "#f8fafc"
                                                            }
                                                            onMouseLeave={e =>
                                                                e.currentTarget.style.background =
                                                                    "transparent"
                                                            }
                                                        >
                                                            <td style={S.td}>
                                                                <input
                                                                    type="checkbox"
                                                                    checked={isPresent}
                                                                    onChange={() =>
                                                                        toggleStudent(
                                                                            student.id
                                                                        )
                                                                    }
                                                                    aria-label={`Mark ${student.name} present`}
                                                                    style={{
                                                                        width: "17px",
                                                                        height: "17px",
                                                                        cursor: "pointer",
                                                                        accentColor: "#16a34a"
                                                                    }}
                                                                />
                                                            </td>

                                                            <td style={S.td}>
                                                                <div style={{
                                                                    display: "flex",
                                                                    alignItems: "center",
                                                                    gap: "8px"
                                                                }}>
                                                                    <div style={{
                                                                        width: "28px",
                                                                        height: "28px",
                                                                        borderRadius: "50%",
                                                                        background: "#eff6ff",
                                                                        display: "flex",
                                                                        alignItems: "center",
                                                                        justifyContent: "center",
                                                                        fontSize: "12px",
                                                                        fontWeight: 600,
                                                                        color: "#3b82f6",
                                                                        flexShrink: 0
                                                                    }}>
                                                                        {student.name
                                                                            ?.charAt(0)
                                                                            .toUpperCase()}
                                                                    </div>
                                                                    {student.name}
                                                                </div>
                                                            </td>

                                                            <td style={S.td}>
                                                                {student.rollNo || "—"}
                                                            </td>

                                                            <td style={S.td}>
                                                                <span style={
                                                                    S.badge(isPresent)
                                                                }>
                                                                    {isPresent
                                                                        ? "PRESENT"
                                                                        : "ABSENT"}
                                                                </span>
                                                            </td>
                                                        </tr>
                                                    );
                                                })
                                            )}
                                        </tbody>
                                    </table>
                                </div>

                                <div style={{
                                    display: "flex",
                                    justifyContent: "flex-end",
                                    marginTop: "18px"
                                }}>
                                    <button
                                        style={{
                                            ...S.btnPrimary,
                                            padding: "11px 24px",
                                            opacity: savingBulk ? 0.65 : 1,
                                            cursor: savingBulk
                                                ? "not-allowed"
                                                : "pointer"
                                        }}
                                        onClick={saveBulkAttendance}
                                        disabled={
                                            savingBulk ||
                                            rosterLoading ||
                                            roster.length === 0
                                        }
                                    >
                                        {savingBulk
                                            ? "Saving Attendance..."
                                            : "Save Attendance"}
                                    </button>
                                </div>
                            </>
                        )}
                    </div>
                )}

                {/* Existing Attendance Records */}
                <div style={S.panel}>
                    <div style={S.panelTitle}>Attendance Records</div>

                    <div style={S.toolbar}>
                        <input
                            type="text"
                            placeholder="Search student..."
                            value={search}
                            onChange={e => setSearch(e.target.value)}
                            style={S.input}
                        />

                        {(role === "ADMIN" || role === "FACULTY") && (
                            <select
                                value={filterSubjectId}
                                onChange={e =>
                                    setFilterSubjectId(e.target.value)
                                }
                                style={{
                                    ...S.select,
                                    minWidth: "180px"
                                }}
                            >
                                <option value="ALL">All Subjects</option>
                                {subjects.map(subject => (
                                    <option
                                        key={subject.id}
                                        value={subject.id}
                                    >
                                        {subject.subjectName}
                                    </option>
                                ))}
                            </select>
                        )}

                        <select
                            value={filterStatus}
                            onChange={e => setFilterStatus(e.target.value)}
                            style={{
                                ...S.select,
                                minWidth: "130px"
                            }}
                        >
                            <option value="ALL">All Status</option>
                            <option value="PRESENT">Present</option>
                            <option value="ABSENT">Absent</option>
                        </select>

                        {role !== "STUDENT" && (
                            <div style={{
                                marginLeft: "auto",
                                display: "flex",
                                gap: "8px"
                            }}>
                                <button
                                    style={S.btnDanger}
                                    onClick={exportPdf}
                                >
                                    Export PDF
                                </button>

                                <button
                                    style={S.btnSuccess}
                                    onClick={exportExcel}
                                >
                                    Export Excel
                                </button>
                            </div>
                        )}
                    </div>

                    <div style={{ overflowX: "auto" }}>
                        <table style={S.table}>
                            <thead>
                                <tr>
                                    {[
                                        "ID",
                                        "Student",
                                        "Subject",
                                        "Date",
                                        "Status"
                                    ].concat(
                                        role !== "STUDENT" ? ["Actions"] : []
                                    ).map(header => (
                                        <th key={header} style={S.th}>
                                            {header}
                                        </th>
                                    ))}
                                </tr>
                            </thead>

                            <tbody>
                                {filteredAttendance.length === 0 ? (
                                    <tr>
                                        <td
                                            colSpan={
                                                role === "STUDENT" ? 5 : 6
                                            }
                                            style={S.emptyState}
                                        >
                                            No attendance records found
                                        </td>
                                    </tr>
                                ) : (
                                    filteredAttendance.map(record => (
                                        <tr
                                            key={record.id}
                                            style={{
                                                transition: "background 0.1s"
                                            }}
                                            onMouseEnter={e =>
                                                e.currentTarget.style.background =
                                                    "#f8fafc"
                                            }
                                            onMouseLeave={e =>
                                                e.currentTarget.style.background =
                                                    "transparent"
                                            }
                                        >
                                            <td style={{
                                                ...S.td,
                                                color: "#94a3b8",
                                                fontSize: "12px"
                                            }}>
                                                #{record.id}
                                            </td>

                                            <td style={S.td}>
                                                <div style={{
                                                    display: "flex",
                                                    alignItems: "center",
                                                    gap: "8px"
                                                }}>
                                                    <div style={{
                                                        width: "28px",
                                                        height: "28px",
                                                        borderRadius: "50%",
                                                        background: "#eff6ff",
                                                        display: "flex",
                                                        alignItems: "center",
                                                        justifyContent: "center",
                                                        fontSize: "12px",
                                                        fontWeight: 600,
                                                        color: "#3b82f6",
                                                        flexShrink: 0
                                                    }}>
                                                        {record.student?.name
                                                            ?.charAt(0)
                                                            .toUpperCase()}
                                                    </div>
                                                    {record.student?.name}
                                                </div>
                                            </td>

                                            <td style={S.td}>
                                                {record.subject?.subjectName}
                                            </td>

                                            <td style={{
                                                ...S.td,
                                                color: "#64748b"
                                            }}>
                                                {record.attendanceDate}
                                            </td>

                                            <td style={S.td}>
                                                <span style={
                                                    S.badge(
                                                        record.status === "PRESENT"
                                                    )
                                                }>
                                                    {record.status}
                                                </span>
                                            </td>

                                            {role !== "STUDENT" && (
                                                <td style={S.td}>
                                                    <button
                                                        style={S.btnIconDanger}
                                                        onClick={() =>
                                                            deleteAttendance(
                                                                record.id
                                                            )
                                                        }
                                                    >
                                                        Delete
                                                    </button>
                                                </td>
                                            )}
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>

                    {filteredAttendance.length > 0 && (
                        <div style={{
                            marginTop: "14px",
                            fontSize: "12px",
                            color: "#94a3b8"
                        }}>
                            Showing {filteredAttendance.length} of {
                                attendance.length
                            } records
                        </div>
                    )}
                </div>
            </main>
        </div>
    );
}

export default Attendance;