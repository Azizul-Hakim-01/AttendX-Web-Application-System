
import { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import api from "../api/axiosConfig";

function ResetPassword() {
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");

    const [newPassword, setNewPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(false);

    const resetPassword = async (e) => {
        e.preventDefault();

        setError("");

        if (!token) {
            setError("Invalid or missing password reset link.");
            return;
        }

        if (newPassword.length < 8) {
            setError("Password must contain at least 8 characters.");
            return;
        }

        if (newPassword !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        setLoading(true);

        try {
            await api.post("/auth/reset-password", {
                token,
                newPassword,
            });

            setSuccess(true);
            setNewPassword("");
            setConfirmPassword("");
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Password reset failed. The link may have expired or already been used."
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
                        Reset Your Password
                    </h2>

                    <p style={{
                        fontSize: "13px",
                        color: "#64748b",
                        margin: 0,
                        lineHeight: 1.6,
                    }}>
                        Enter your new password and confirm it below.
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
                            marginBottom: "20px",
                        }}>
                            Password reset successfully! You can now sign in using your new password.
                        </div>

                        <Link
                            to="/"
                            style={{
                                display: "block",
                                textAlign: "center",
                                background: "linear-gradient(135deg,#6366f1,#3b82f6)",
                                color: "#ffffff",
                                padding: "12px",
                                borderRadius: "8px",
                                textDecoration: "none",
                                fontSize: "13px",
                                fontWeight: 600,
                            }}
                        >
                            Go to Sign In
                        </Link>
                    </div>
                ) : (
                    <form onSubmit={resetPassword}>
                        {!token && (
                            <div style={{
                                background: "#fee2e2",
                                color: "#991b1b",
                                padding: "12px",
                                borderRadius: "8px",
                                fontSize: "13px",
                                marginBottom: "16px",
                            }}>
                                Invalid or missing password reset link.
                            </div>
                        )}

                        <div style={{ marginBottom: "16px" }}>
                            <label style={labelStyle}>New Password</label>
                            <input
                                type="password"
                                value={newPassword}
                                onChange={(e) => setNewPassword(e.target.value)}
                                placeholder="Enter new password"
                                style={inputStyle}
                                minLength={8}
                                autoComplete="new-password"
                                required
                                disabled={!token || loading}
                            />
                        </div>

                        <div style={{ marginBottom: "18px" }}>
                            <label style={labelStyle}>Confirm Password</label>
                            <input
                                type="password"
                                value={confirmPassword}
                                onChange={(e) => setConfirmPassword(e.target.value)}
                                placeholder="Confirm new password"
                                style={inputStyle}
                                autoComplete="new-password"
                                required
                                disabled={!token || loading}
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
                            disabled={!token || loading}
                            style={{
                                width: "100%",
                                padding: "12px",
                                border: "none",
                                borderRadius: "8px",
                                background: !token || loading
                                    ? "#94a3b8"
                                    : "linear-gradient(135deg,#6366f1,#3b82f6)",
                                color: "#ffffff",
                                fontSize: "13px",
                                fontWeight: 600,
                                cursor: !token || loading ? "not-allowed" : "pointer",
                            }}
                        >
                            {loading ? "Resetting Password..." : "Reset Password"}
                        </button>
                    </form>
                )}

                {!success && (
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
                )}
            </div>
        </div>
    );
}

export default ResetPassword;
