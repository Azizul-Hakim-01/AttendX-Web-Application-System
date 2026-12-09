import { useCallback, useEffect, useState } from "react";
import api from "../api/axiosConfig";
import Sidebar from "../components/Sidebar";

const S = {
    root: {
        display: "flex",
        minHeight: "100vh",
        background: "#f0f2f7",
        fontFamily: "'DM Sans', 'Segoe UI', sans-serif",
    },
    main: { flex: 1, padding: "24px 28px", overflowY: "auto" },
    panel: {
        background: "#fff",
        border: "1px solid #e2e8f0",
        borderRadius: "14px",
        padding: "20px",
        marginBottom: "20px",
    },
    button: {
        padding: "7px 13px",
        borderRadius: "7px",
        border: "1px solid #bbf7d0",
        background: "#f0fdf4",
        color: "#15803d",
        fontSize: "12px",
        fontWeight: 600,
        cursor: "pointer",
    },
    th: {
        padding: "11px 13px",
        textAlign: "left",
        fontSize: "11px",
        color: "#94a3b8",
        textTransform: "uppercase",
        letterSpacing: ".5px",
        background: "#f8fafc",
        borderBottom: "1px solid #e2e8f0",
        whiteSpace: "nowrap",
    },
    td: {
        padding: "12px 13px",
        fontSize: "13px",
        color: "#334155",
        borderBottom: "1px solid #f1f5f9",
    },
};

const adminTabs = [
    { key: "students", label: "Students" },
    { key: "faculty", label: "Faculty" },
    { key: "subjects", label: "Subjects" },
    { key: "enrollments", label: "Enrollments" },
    { key: "attendance", label: "Attendance" },
];

const facultyTabs = [
    { key: "attendance", label: "Attendance" },
];

const endpoints = {
    students: "/students/recently-deleted",
    faculty: "/faculty/recently-deleted",
    subjects: "/subjects/recently-deleted",
    enrollments: "/enrollments/recently-deleted",
    attendance: "/attendance/recently-deleted",
};

const restoreEndpoints = {
    students: (id) => `/students/${id}/restore`,
    faculty: (id) => `/faculty/${id}/restore`,
    subjects: (id) => `/subjects/${id}/restore`,
    enrollments: (id) => `/enrollments/${id}/restore`,
    attendance: (id) => `/attendance/${id}/restore`,
};

function formatDate(value) {
    if (!value) return "�";

    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;

    return date.toLocaleString();
}

function RecentlyDeleted() {
    const role = localStorage.getItem("role");
    const tabs = role === "ADMIN" ? adminTabs : facultyTabs;

    const [activeTab, setActiveTab] = useState("students");
    const [records, setRecords] = useState({
        students: [],
        faculty: [],
        subjects: [],
        enrollments: [],
        attendance: [],
    });
    const [loading, setLoading] = useState(true);
    const [restoringId, setRestoringId] = useState(null);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const loadRecords = useCallback(async () => {
        setLoading(true);
        setError("");

        try {
            const keys = role === "ADMIN"
                ? adminTabs.map((tab) => tab.key)
                : ["attendance"];

            const responses = await Promise.all(
                keys.map((key) => api.get(endpoints[key]))
            );

            const updated = {
                students: [],
                faculty: [],
                subjects: [],
                enrollments: [],
                attendance: [],
            };

            keys.forEach((key, index) => {
                updated[key] = responses[index].data || [];
            });

            setRecords(updated);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data ||
                "Could not load recently deleted records."
            );
        } finally {
            setLoading(false);
        }
    }, [role]);

    useEffect(() => {
        if (role !== "ADMIN" && role !== "FACULTY") return;
        loadRecords();
    }, [role, loadRecords]);

    useEffect(() => {
        if (!tabs.some((tab) => tab.key === activeTab)) {
            setActiveTab(tabs[0].key);
        }
    }, [activeTab, tabs]);

    const restoreRecord = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to restore this record?"
        );

        if (!confirmed) return;

        setRestoringId(id);
        setError("");
        setSuccess("");

        try {
            await api.post(restoreEndpoints[activeTab](id));
            setSuccess("Record restored successfully.");
            await loadRecords();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data ||
                "Could not restore this record."
            );
        } finally {
            setRestoringId(null);
        }
    };

    const currentRecords = records[activeTab] || [];

    const renderCell = (record) => {
        switch (activeTab) {
            case "students":
                return (
                    <>
                        <td style={S.td}>{record.rollNo || "-"}</td>
                        <td style={S.td}>{record.name || "-"}</td>
                        <td style={S.td}>{record.email || "-"}</td>
                        <td style={S.td}>{record.department || "-"}</td>
                        <td style={S.td}>{record.semester ?? "�"}</td>
                    </>
                );

            case "faculty":
                return (
                    <>
                        <td style={S.td}>{record.name || "-"}</td>
                        <td style={S.td}>{record.email || "-"}</td>
                        <td style={S.td}>{record.department || "-"}</td>
                    </>
                );

            case "subjects":
                return (
                    <>
                        <td style={S.td}>{record.subjectName || "-"}</td>
                    </>
                );

            case "enrollments":
                return (
                    <>
                        <td style={S.td}>{record.rollNo || "-"}</td>
                        <td style={S.td}>{record.studentName || "-"}</td>
                        <td style={S.td}>{record.studentEmail || "-"}</td>
                        <td style={S.td}>{record.subjectName || "-"}</td>
                    </>
                );

            case "attendance":
                return (
                    <>
                        <td style={S.td}>
                            {record.student?.rollNo || "-"}
                        </td>
                        <td style={S.td}>
                            {record.student?.name || "-"}
                        </td>
                        <td style={S.td}>
                            {record.subject?.subjectName || "-"}
                        </td>
                        <td style={S.td}>
                            {record.attendanceDate || "-"}
                        </td>
                        <td style={S.td}>
                            <span style={{
                                padding: "4px 9px",
                                borderRadius: "20px",
                                fontSize: "11px",
                                fontWeight: 600,
                                background: record.status === "PRESENT"
                                    ? "#dcfce7" : "#fee2e2",
                                color: record.status === "PRESENT"
                                    ? "#15803d" : "#b91c1c",
                            }}>
                                {record.status || "-"}
                            </span>
                        </td>
                    </>
                );

            default:
                return null;
        }
    };

    const headers = {
        students: ["Roll No", "Name", "Email", "Department", "Semester"],
        faculty: ["Name", "Email", "Department"],
        subjects: ["Subject Name"],
        enrollments: ["Roll No", "Student", "Email", "Subject"],
        attendance: ["Roll No", "Student", "Subject", "Date", "Status"],
    };

    if (role !== "ADMIN" && role !== "FACULTY") {
        return <div>Access denied.</div>;
    }

    return (
        <div style={S.root}>
            <Sidebar />

            <main style={S.main}>
                <h1 style={{
                    fontSize: "22px",
                    fontWeight: 700,
                    color: "#0f172a",
                    margin: 0,
                }}>
                    Recently Deleted
                </h1>

                <p style={{
                    fontSize: "13px",
                    color: "#94a3b8",
                    marginTop: "5px",
                    marginBottom: "24px",
                }}>
                    Review deleted records and restore them when needed.
                </p>

                <section style={S.panel}>
                    <div style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        flexWrap: "wrap",
                        gap: "12px",
                        marginBottom: "18px",
                    }}>
                        <div style={{
                            display: "flex",
                            flexWrap: "wrap",
                            gap: "8px",
                        }}>
                            {tabs.map((tab) => {
                                const active = activeTab === tab.key;

                                return (
                                    <button
                                        key={tab.key}
                                        onClick={() => {
                                            setActiveTab(tab.key);
                                            setError("");
                                            setSuccess("");
                                        }}
                                        style={{
                                            padding: "9px 15px",
                                            borderRadius: "8px",
                                            border: active
                                                ? "1px solid #6366f1"
                                                : "1px solid #e2e8f0",
                                            background: active
                                                ? "#eef2ff" : "#fff",
                                            color: active
                                                ? "#4f46e5" : "#64748b",
                                            fontSize: "12px",
                                            fontWeight: 600,
                                            cursor: "pointer",
                                        }}
                                    >
                                        {tab.label}
                                        <span style={{
                                            marginLeft: "7px",
                                            opacity: .75,
                                        }}>
                                            {records[tab.key]?.length || 0}
                                        </span>
                                    </button>
                                );
                            })}
                        </div>

                        <button
                            onClick={loadRecords}
                            disabled={loading}
                            style={{
                                ...S.button,
                                borderColor: "#cbd5e1",
                                background: "#f8fafc",
                                color: "#475569",
                            }}
                        >
                            {loading ? "Refreshing..." : "Refresh"}
                        </button>
                    </div>

                    {error && (
                        <div style={{
                            padding: "11px 14px",
                            borderRadius: "8px",
                            background: "#fef2f2",
                            color: "#b91c1c",
                            fontSize: "13px",
                            marginBottom: "14px",
                            overflowWrap: "anywhere",
                        }}>
                            {String(error)}
                        </div>
                    )}

                    {success && (
                        <div style={{
                            padding: "11px 14px",
                            borderRadius: "8px",
                            background: "#f0fdf4",
                            color: "#15803d",
                            fontSize: "13px",
                            marginBottom: "14px",
                        }}>
                            {success}
                        </div>
                    )}

                    {loading ? (
                        <div style={{
                            textAlign: "center",
                            padding: "45px 10px",
                            color: "#94a3b8",
                            fontSize: "13px",
                        }}>
                            Loading deleted records...
                        </div>
                    ) : currentRecords.length === 0 ? (
                        <div style={{
                            textAlign: "center",
                            padding: "50px 10px",
                            color: "#94a3b8",
                            fontSize: "14px",
                        }}>
                            <div style={{
                                fontSize: "30px",
                                marginBottom: "10px",
                            }}>
                                ?
                            </div>
                            No deleted {activeTab} records found.
                        </div>
                    ) : (
                        <div style={{ overflowX: "auto" }}>
                            <table style={{
                                width: "100%",
                                borderCollapse: "collapse",
                                minWidth: "650px",
                            }}>
                                <thead>
                                    <tr>
                                        {headers[activeTab].map((header) => (
                                            <th key={header} style={S.th}>
                                                {header}
                                            </th>
                                        ))}
                                        {activeTab !== "enrollments" && (
                                            <>
                                                <th style={S.th}>Deleted At</th>
                                                <th style={S.th}>Deleted By</th>
                                            </>
                                        )}
                                        <th style={S.th}>Action</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {currentRecords.map((record) => {
                                        const id = activeTab === "enrollments"
                                            ? record.enrollmentId
                                            : record.id;

                                        return (
                                            <tr key={id}>
                                                {renderCell(record)}
                                                {activeTab !== "enrollments" && (
    <>
        <td style={S.td}>
            {formatDate(record.deletedAt)}
        </td>
        <td style={S.td}>
            {record.deletedBy || "-"}
        </td>
    </>
)}
                                                <td style={S.td}>
                                                    <button
                                                        style={{
                                                            ...S.button,
                                                            opacity: restoringId === id
                                                                ? .6 : 1,
                                                        }}
                                                        disabled={restoringId !== null}
                                                        onClick={() => restoreRecord(id)}
                                                    >
                                                        {restoringId === id
                                                            ? "Restoring..."
                                                            : "Restore"}
                                                    </button>
                                                </td>
                                            </tr>
                                        );
                                    })}
                                </tbody>
                            </table>
                        </div>
                    )}
                </section>
            </main>
        </div>
    );
}

export default RecentlyDeleted;
