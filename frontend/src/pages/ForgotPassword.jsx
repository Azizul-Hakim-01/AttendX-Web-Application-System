
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../api/axiosConfig";

function ForgotPassword() {
    const [role, setRole] = useState("STUDENT");
    const [email, setEmail] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(false);
    const [remainingSeconds, setRemainingSeconds] = useState(180);

    useEffect(() => {
        if (!success) return;

        setRemainingSeconds(180);

        const timer = setInterval(() => {
            setRemainingSeconds((previous) =>
                Math.max(previous - 1, 0)
            );
        }, 1000);

        return () => clearInterval(timer);
    }, [success]);

    const requestReset = async (e) => {
        e.preventDefault();

        setError("");
        setSuccess(false);

        if (!email.trim()) {
            setError("Please enter your registered email address.");
            return;
        }

        setLoading(true);

        try {
            await api.post("/auth/forgot-password", {
                role,
                email: email.trim(),
            });

            setSuccess(true);
            setEmail("");
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to process your request. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    const inputStyle = {
        width: "100%",
        padding: "11px 14px",
        borderRadius: "8px",
        border: "1px solid #cbd5e1",
        background: "#f8fafc",
        fontSize: "13px",
        color: "#0f172a",
        outline: "none",
        boxSizing: "border-box",
    };

    const labelStyle = {
        fontSize: "12px",
        fontWeight: 600,
        color: "#475569",
        display: "block",
        marginBottom: "6px",
    };

    return (
        <div style={{
            minHeight: "100vh",
            background: "#f0f2f7",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            fontFamily: "'DM Sans', 'Segoe UI', sans-serif",
            padding: "20px",
        }}>
            <div style={{
                width: "100%",
                maxWidth: "440px",
                background: "#ffffff",
                borderRadius: "16px",
                padding: "36px",
                border: "1px solid #e2e8f0",
                boxShadow: "0 10px 35px rgba(15,23,42,0.06)",
            }}>
                <div style={{ marginBottom: "26px" }}>
                    <div style={{
                        width: "44px",
                        height: "44px",
                        borderRadius: "12px",
                        background: "linear-gradient(135deg,#6366f1,#3b82f6)",
                        display: "flex",
                        alignItems: "center",
                        justifyContent: "center",
                        fontSize: "22px",
                        marginBottom: "18px",
                    }}>
                        🔐
                    </div>

                    <h2 style={{
                        fontSize: "22px",
                        fontWeight: 700,
                        color: "#0f172a",
                        margin: "0 0 8px",
                    }}>
                        Forgot Password?
                    </h2>

                    <p style={{
                        fontSize: "13px",
                        color: "#64748b",
                        margin: 0,
                        lineHeight: 1.6,
                    }}>
                        Enter your account type and registered email address.
                        We will send you a password reset link.
                    </p>
                </div>

                {success ? (
                    <div>
                        <div style={{
                            background: "#dcfce7",
                            color: "#166534",
                            padding: "13px",
                            borderRadius: "8px",
                            fontSize: "13px",
                            lineHeight: 1.6,
                            marginBottom: "20px",
                        }}>
                            If an account matches the provided information,
                            a password reset link will be sent to its registered
                            email address. The link expires after 3 minutes.
                        </div>
                        <div style={{
                            textAlign: "center",
                            padding: "18px",
                            marginBottom: "20px",
                            background: "#eff6ff",
                            borderRadius: "10px",
                            border: "1px solid #bfdbfe",
                        }}>
                            <div style={{
                                fontSize: "12px",
                                color: "#475569",
                                marginBottom: "8px",
                                fontWeight: 600,
                            }}>
                                RESET LINK EXPIRY COUNTDOWN
                            </div>

                            <div style={{
                                fontSize: "36px",
                                fontWeight: 700,
                                color: remainingSeconds > 0 ? "#2563eb" : "#dc2626",
                                fontVariantNumeric: "tabular-nums",
                            }}>
                                {remainingSeconds}s
                            </div>

                            <div style={{
                                fontSize: "12px",
                                color: "#64748b",
                                marginTop: "6px",
                            }}>
                                {remainingSeconds > 0
                                    ? "Your reset link is valid for the remaining time."
                                    : "The 3-minute validity period has ended. Request a new link."}
                            </div>
                        </div>

                        <button
                            type="button"
                            onClick={() => setSuccess(false)}
                            style={{
                                width: "100%",
                                padding: "12px",
                                border: "none",
                                borderRadius: "8px",
                                background: "linear-gradient(135deg,#6366f1,#3b82f6)",
                                color: "#ffffff",
                                fontSize: "13px",
                                fontWeight: 600,
                                cursor: "pointer",
                            }}
                        >
                            Send Another Reset Link
                        </button>
                    </div>
                ) : (
                    <form onSubmit={requestReset}>
                        <div style={{ marginBottom: "16px" }}>
                            <label style={labelStyle}>Account Type</label>
                            <select
                                value={role}
                                onChange={(e) => setRole(e.target.value)}
                                style={inputStyle}
                                disabled={loading}
                            >
                                <option value="STUDENT">Student</option>
                                <option value="FACULTY">Faculty</option>
                            </select>
                        </div>

                        <div style={{ marginBottom: "18px" }}>
                            <label style={labelStyle}>Registered Email</label>
                            <input
                                type="email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                placeholder="Enter your registered email"
                                style={inputStyle}
                                autoComplete="email"
                                required
                                disabled={loading}
                            />
                        </div>

                        {error && (
                            <div style={{
                                background: "#fee2e2",
                                color: "#991b1b",
                                padding: "12px",
                                borderRadius: "8px",
                                fontSize: "13px",
                                marginBottom: "16px",
                            }}>
                                {error}
                            </div>
                        )}

                        <button
                            type="submit"
                            disabled={loading}
                            style={{
                                width: "100%",
                                padding: "12px",
                                border: "none",
                                borderRadius: "8px",
                                background: loading
                                    ? "#94a3b8"
                                    : "linear-gradient(135deg,#6366f1,#3b82f6)",
                                color: "#ffffff",
                                fontSize: "13px",
                                fontWeight: 600,
                                cursor: loading ? "not-allowed" : "pointer",
                            }}
                        >
                            {loading ? "Sending..." : "Send Reset Link"}
                        </button>
                    </form>
                )}

                <div style={{
                    textAlign: "center",
                    marginTop: "22px",
                    fontSize: "13px",
                }}>
                    <Link
                        to="/"
                        style={{
                            color: "#4f46e5",
                            textDecoration: "none",
                            fontWeight: 600,
                        }}
                    >
                        Back to Sign In
                    </Link>
                </div>
            </div>
        </div>
    );
}

export default ForgotPassword;
