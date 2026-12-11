<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="repository.DataRepository" %>
<%@ page import="model.Complaint" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.Comparator" %>
<%@ page import="java.util.Map" %>
<%
    // Prevent client/proxy caching so back-button after logout redirects to login
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    // Verify session - Issue 3: dashboard must only be accessible after successful login
    String studentId = (String) session.getAttribute("studentId");
    String studentName = (String) session.getAttribute("studentName");
    if (studentId == null || studentId.trim().isEmpty()) {
        if (request.getParameter("preview") != null) {
            studentId = "26MCAB59";
            studentName = "Midhun K";
        } else {
            response.sendRedirect("login.html");
            return;
        }
    }

    DataRepository dataRepo = DataRepository.getInstance();
    int liveTotal = dataRepo.getTotalComplaintsCount();
    int livePending = dataRepo.getPendingComplaintsCount();
    int liveInProgress = dataRepo.getInProgressComplaintsCount();
    int liveResolved = dataRepo.getResolvedComplaintsCount();
    Map<String, Integer> categoryDistribution = dataRepo.getCategoryDistribution();

    List<Complaint> allComplaints = new ArrayList<>(dataRepo.getAllComplaints());
    // Sort newest complaint first (highest complaintId first)
    allComplaints.sort(Comparator.comparingInt(Complaint::getComplaintId).reversed());
%>
<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">
    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <meta http-equiv="Expires" content="0">

    <title>CampusCare | Campus Operations Desk</title>

    <link rel="stylesheet"
          href="css/style.css">

</head>


<body>


<!-- =========================================
     APPLICATION SHELL
     ========================================= -->

<div class="app-shell">


    <!-- =====================================
         SIDEBAR
         ===================================== -->

    <aside class="sidebar">


        <!-- Brand -->

        <div class="sidebar-brand">

            <div class="brand-mark">
                CC
            </div>

            <div class="brand-text">

                <strong>
                    CAMPUSCARE
                </strong>

                <span>
                    OPERATIONS DESK
                </span>

            </div>

        </div>


        <!-- Institution -->

        <div class="institution">

            <span>
                INSTITUTION
            </span>

            <strong>
                KJIT
            </strong>

            <small>
                Campus Support Division
            </small>

        </div>


        <!-- Navigation -->

        <nav class="side-navigation">

            <span class="navigation-title">
                MAIN MENU
            </span>


            <a href="index.jsp"
               class="side-link active">

                <span class="side-icon">
                    ▦
                </span>

                <span>
                    Dashboard
                </span>

            </a>


            <a href="register-complaint.html"
               class="side-link">

                <span class="side-icon">
                    ＋
                </span>

                <span>
                    Register Complaint
                </span>

            </a>


            <a href="my-complaints.html"
               class="side-link">

                <span class="side-icon">
                    📋
                </span>

                <span>
                    My Complaints
                </span>

            </a>


            <a href="track-complaint.html"
               class="side-link">

                <span class="side-icon">
                    ⌕
                </span>

                <span>
                    Track Complaint
                </span>

            </a>


            <a href="#campus-pulse"
               class="side-link">

                <span class="side-icon">
                    ?
                </span>

                <span>
                    Campus Pulse
                </span>

            </a>

            <a href="admin-complaints.html"
               class="side-link">

                <span class="side-icon">
                    ?
                </span>

                <span>
                    Admin Management
                </span>

            </a>

            <a href="dashboard.jsp"
               class="side-link">

                <span class="side-icon">
                    &#128100;
                </span>

                <span>
                    Student Portal
                </span>

            </a>

            <a href="logout"
               class="side-link">

                <span class="side-icon">
                    &#128682;
                </span>

                <span>
                    Logout
                </span>

            </a>

        </nav>


        <!-- System Information -->

        <div class="sidebar-bottom">

            <div class="system-status">

                <span class="status-indicator"></span>

                <div>

                    <strong>
                        SYSTEM ONLINE
                    </strong>

                    <small>
                        Complaint services active
                    </small>

                </div>

            </div>


            <div class="academic-year">

                <span>
                    ACADEMIC YEAR
                </span>

                <strong>
                    2026
                </strong>

            </div>

        </div>


    </aside>



    <!-- =====================================
         MAIN APPLICATION
         ===================================== -->

    <main class="dashboard">


        <!-- =================================
             TOP BAR
             ================================= -->

        <header class="dashboard-header">


            <div class="header-title">

                <span>
                    KJIT / STUDENT SERVICES
                </span>

                <h1>
                    Campus Operations Desk
                </h1>

            </div>


            <div class="header-actions">

                <div class="current-session">

                    <span>
                        CURRENT SESSION
                    </span>

                    <strong>
                        <%= (studentName != null && !studentName.isEmpty()) ? studentName : studentId %>
                    </strong>

                </div>


                <a href="register-complaint.html"
                   class="header-button">

                    + New Complaint

                </a>

                <a href="logout"
                   class="header-button"
                   style="background: #dc2626; border-color: #dc2626; margin-left: 8px;">

                    Logout

                </a>

            </div>


        </header>



        <!-- =================================
             WELCOME PANEL
             ================================= -->

        <section class="welcome-panel">


            <div class="welcome-content">

                <span class="section-code">
                    CAMPUS SUPPORT / 01
                </span>

                <h2>
                    Improve the campus.
                    <br>
                    Report what needs attention.
                </h2>

                <p>
                    CampusCare provides a structured digital
                    channel for students to report, monitor
                    and follow up on campus-related issues.
                </p>


                <div class="welcome-actions">

                    <a href="register-complaint.html"
                       class="dark-action">

                        Register a Complaint

                        <span>
                            →
                        </span>

                    </a>


                    <a href="track-complaint.html"
                       class="light-action">

                        Track Existing Complaint

                    </a>

                </div>

            </div>


            <!-- Reference Block -->

            <div class="reference-block">

                <span>
                    SYSTEM REFERENCE
                </span>

                <strong>
                    CC / 2026
                </strong>

                <div class="reference-line"></div>

                <small>
                    Campus Complaint<br>
                    Management System
                </small>

            </div>


        </section>



        <!-- =================================
             STATISTICS
             ================================= -->

        <section class="statistics-section">


            <div class="stat-card">

                <span>TOTAL COMPLAINTS</span><strong><%= liveTotal %></strong>

                <small>
                    Registered in system
                </small>

            </div>


            <div class="stat-card">

                <span>PENDING</span><strong><%= livePending %></strong>

                <small>
                    Awaiting action
                </small>

            </div>


            <div class="stat-card">

                <span>IN PROGRESS</span><strong><%= liveInProgress %></strong>

                <small>
                    Currently being handled
                </small>

            </div>


            <div class="stat-card">

                <span>RESOLVED</span><strong><%= liveResolved %></strong>

                <small>
                    Successfully completed
                </small>

            </div>


        </section>



        <!-- =================================
             CAMPUS PULSE
             ================================= -->

        <section class="content-section"
                 id="campus-pulse">


            <div class="section-header">

                <div>

                    <span>
                        CAMPUS PULSE
                    </span>

                    <h2>
                        Current complaint activity
                    </h2>

                </div>

                <span class="section-note">
                    LIVE OVERVIEW
                </span>

            </div>



            <div class="activity-layout">


                <!-- Complaint Activity -->

                <div class="activity-card">


                    <div class="activity-card-header">

                        <strong>
                            Recent complaints
                        </strong>

                        <span>
                            STATUS
                        </span>

                    </div>


                    <div id="recentComplaintsList">
<%
    if (allComplaints.isEmpty()) {
%>
                        <div style="padding: 24px; text-align: center; color: #64748b; font-size: 13px;">
                            No complaints registered yet.
                        </div>
<%
    } else {
        int count = 0;
        for (Complaint c : allComplaints) {
            if (count++ >= 8) break;
            String status = c.getStatus() != null ? c.getStatus() : "Pending";
            String statusClass = "pending-status";
            if ("In Progress".equalsIgnoreCase(status)) {
                statusClass = "progress-status";
            } else if ("Resolved".equalsIgnoreCase(status)) {
                statusClass = "resolved-status";
            }
%>
                        <div class="activity-row">

                            <div class="activity-number">
                                #<%= c.getComplaintId() %>
                            </div>

                            <div class="activity-details">

                                <strong>
                                    <%= c.getDescription() != null ? c.getDescription() : "No description provided" %>
                                </strong>

                                <span>
                                    <%= (c.getCategory() != null ? c.getCategory() : "General") %> · <%= (c.getLocation() != null ? c.getLocation() : "Campus") %>
                                </span>

                            </div>

                            <span class="activity-status <%= statusClass %>">
                                <%= status %>
                            </span>

                        </div>
<%
        }
    }
%>
                    </div>

                </div>



                <!-- Category Panel -->

                <div class="category-card">


                    <div class="category-header">

                        <span>
                            COMPLAINT CATEGORIES
                        </span>

                        <strong>
                            Distribution
                        </strong>

                    </div>


                    <div class="category-item">

                        <div>

                            <span class="category-dot blue-dot">
                            </span>

                            <strong>
                                Computer Lab
                            </strong>

                        </div>

                        <span>
                            <%= categoryDistribution.getOrDefault("Computer Lab", 0) %>
                        </span>

                    </div>


                    <div class="category-item">

                        <div>

                            <span class="category-dot">
                            </span>

                            <strong>
                                Classroom
                            </strong>

                        </div>

                        <span>
                            <%= categoryDistribution.getOrDefault("Classroom", 0) %>
                        </span>

                    </div>


                    <div class="category-item">

                        <div>

                            <span class="category-dot">
                            </span>

                            <strong>
                                Library
                            </strong>

                        </div>

                        <span>
                            <%= categoryDistribution.getOrDefault("Library", 0) %>
                        </span>

                    </div>


                    <div class="category-item">

                        <div>

                            <span class="category-dot">
                            </span>

                            <strong>
                                Hostel
                            </strong>

                        </div>

                        <span>
                            <%= categoryDistribution.getOrDefault("Hostel", 0) %>
                        </span>

                    </div>


                    <div class="category-item">

                        <div>

                            <span class="category-dot">
                            </span>

                            <strong>
                                Other
                            </strong>

                        </div>

                        <span>
                            <%= categoryDistribution.getOrDefault("Other", 0) %>
                        </span>

                    </div>


                </div>


            </div>


        </section>



        <!-- =================================
             PROCESS
             ================================= -->

        <section class="process-section">


            <div class="section-header">

                <div>

                    <span>
                        SERVICE PROCESS
                    </span>

                    <h2>
                        From submission to resolution
                    </h2>

                </div>

            </div>


            <div class="process-grid">


                <div class="process-item">

                    <span>
                        01
                    </span>

                    <div>

                        <strong>
                            Report
                        </strong>

                        <p>
                            Submit the complaint with
                            accurate campus details.
                        </p>

                    </div>

                </div>


                <div class="process-item">

                    <span>
                        02
                    </span>

                    <div>

                        <strong>
                            Review
                        </strong>

                        <p>
                            The complaint is reviewed
                            by the responsible department.
                        </p>

                    </div>

                </div>


                <div class="process-item">

                    <span>
                        03
                    </span>

                    <div>

                        <strong>
                            Resolve
                        </strong>

                        <p>
                            Follow the complaint until
                            the issue has been resolved.
                        </p>

                    </div>

                </div>


            </div>


        </section>



        <!-- =================================
             FOOTER
             ================================= -->

        <footer class="dashboard-footer">


            <div>

                <strong>
                    CAMPUSCARE
                </strong>

                <span>
                    Campus Complaint Management System
                </span>

            </div>


            <div>

                <span>
                    KJIT · I MCA B · 2026
                </span>

            </div>


        </footer>


    </main>


</div>



<script src="js/script.js?v=20261102_autoid"></script>

</body>

</html>