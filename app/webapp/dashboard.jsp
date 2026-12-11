<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    // Prevent client/proxy caching so back-button after logout redirects to login
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    // Verify session
    String studentId = (String) session.getAttribute("studentId");
    String studentName = (String) session.getAttribute("studentName");
    String studentEmail = (String) session.getAttribute("studentEmail");

    if (studentId == null || studentId.trim().isEmpty()) {
        response.sendRedirect("login.html");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <meta http-equiv="Expires" content="0">
    <title>Student Dashboard | CampusCare</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

    <div class="login-page">

        <div class="login-card" style="max-width: 500px;">

            <div class="login-logo">
                CC
            </div>

            <h1>CampusCare Dashboard</h1>

            <p class="login-subtitle">
                Welcome, <strong><%= (studentName != null && !studentName.isEmpty()) ? studentName : studentId %></strong>
            </p>

            <div class="form-group" style="text-align: left; background: #f8fafc; padding: 15px; border-radius: 8px; border: 1px solid #e2e8f0; margin-bottom: 20px;">
                <p style="margin: 0 0 8px 0; color: #334155; font-size: 14px;">
                    <strong>Student ID:</strong> <span style="color: #0284c7; font-weight: 600;"><%= studentId %></span>
                </p>
                <% if (studentName != null && !studentName.isEmpty()) { %>
                <p style="margin: 0 0 8px 0; color: #334155; font-size: 14px;">
                    <strong>Full Name:</strong> <%= studentName %>
                </p>
                <% } %>
                <% if (studentEmail != null && !studentEmail.isEmpty()) { %>
                <p style="margin: 0; color: #334155; font-size: 14px;">
                    <strong>Email:</strong> <%= studentEmail %>
                </p>
                <% } %>
            </div>

            <div style="display: flex; flex-direction: column; gap: 12px; margin-bottom: 20px;">
                <a href="register-complaint.html" style="text-decoration: none;">
                    <button type="button" class="login-btn" style="width: 100%;">
                        📝 Register New Complaint
                    </button>
                </a>

                <a href="my-complaints.html" style="text-decoration: none;">
                    <button type="button" class="login-btn" style="width: 100%; background: #16a34a;">
                        📋 View My Complaints (Live Status)
                    </button>
                </a>

                <a href="track-complaint.html" style="text-decoration: none;">
                    <button type="button" class="login-btn" style="width: 100%; background: #0284c7;">
                        🔍 Track Complaint Status
                    </button>
                </a>

                <a href="index.jsp" style="text-decoration: none;">
                    <button type="button" class="login-btn" style="width: 100%; background: #475569;">
                        🏠 Go to CampusCare Homepage
                    </button>
                </a>

                <a href="logout" style="text-decoration: none;">
                    <button type="button" class="login-btn" style="width: 100%; background: #dc2626;">
                        🚪 Logout
                    </button>
                </a>
            </div>

            <p style="font-size: 12px; color: #64748b; margin-top: 15px;">
                Session active &bull; Protected via <strong>Jakarta HttpSession</strong>
            </p>

        </div>

    </div>

    <script>
        sessionStorage.setItem("studentId", "<%= studentId %>");
        sessionStorage.setItem("studentName", "<%= (studentName != null ? studentName : "") %>");
    </script>
</body>
</html>
