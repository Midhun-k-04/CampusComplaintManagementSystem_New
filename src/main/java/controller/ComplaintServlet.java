package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import exception.InvalidComplaintException;
import model.Complaint;
import repository.DataRepository;
import service.ComplaintService;
import validation.Validation;

/**
 * RESTful Servlet handling complaint submission, status tracking, statistics, and administrative updates.
 */
@WebServlet({"/complaints", "/complaint"})
public class ComplaintServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ComplaintService complaintService = new ComplaintService();
    private final DataRepository repository = DataRepository.getInstance();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");
        String idParam = request.getParameter("id");
        if (idParam == null) {
            idParam = request.getParameter("complaintId");
        }

        // 1. Get complaint statistics
        if ("stats".equalsIgnoreCase(action)) {
            int total = repository.getTotalComplaintsCount();
            int pending = repository.getPendingComplaintsCount();
            int inProgress = repository.getInProgressComplaintsCount();
            int resolved = repository.getResolvedComplaintsCount();
            java.util.Map<String, Integer> catDist = repository.getCategoryDistribution();
            StringBuilder catJson = new StringBuilder("{");
            int ci = 0;
            for (java.util.Map.Entry<String, Integer> entry : catDist.entrySet()) {
                if (ci++ > 0) catJson.append(",");
                catJson.append("\"").append(escapeJson(entry.getKey())).append("\":").append(entry.getValue());
            }
            catJson.append("}");

            out.print("{\"success\":true,\"total\":" + total
                    + ",\"pending\":" + pending
                    + ",\"inProgress\":" + inProgress
                    + ",\"resolved\":" + resolved
                    + ",\"categories\":" + catJson.toString() + "}");
            out.flush();
            return;
        }

        // 2. Get next sequential ID suggestion
        if ("nextId".equalsIgnoreCase(action)) {
            int nextId = repository.getNextComplaintId();
            out.print("{\"success\":true,\"nextId\":" + nextId + "}");
            out.flush();
            return;
        }

        // 3. Current active session check
        if ("session".equalsIgnoreCase(action) || "me".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("studentId") != null) {
                String sid = (String) session.getAttribute("studentId");
                String sname = (String) session.getAttribute("studentName");
                String semail = (String) session.getAttribute("studentEmail");
                out.print("{\"authenticated\":true,\"studentId\":\"" + escapeJson(sid)
                        + "\",\"studentName\":\"" + escapeJson(sname != null ? sname : "")
                        + "\",\"email\":\"" + escapeJson(semail != null ? semail : "") + "\"}");
            } else {
                out.print("{\"authenticated\":false}");
            }
            out.flush();
            return;
        }

        // 4. Get complaints belonging to logged-in student (with student privacy isolation)
        if ("myComplaints".equalsIgnoreCase(action) || "my".equalsIgnoreCase(action) || "student".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            String sessionStudentId = (session != null) ? (String) session.getAttribute("studentId") : null;
            String reqStudentId = request.getParameter("studentId");

            // Prioritize session studentId to guarantee student privacy / isolation
            String targetStudentId = (sessionStudentId != null && !sessionStudentId.trim().isEmpty())
                    ? sessionStudentId
                    : reqStudentId;

            if (targetStudentId == null || targetStudentId.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.print("{\"success\":false,\"authenticated\":false,\"message\":\"Please log in to view your complaints.\"}");
                out.flush();
                return;
            }

            List<Complaint> studentList = repository.getComplaintsByStudent(targetStudentId);
            studentList.sort((a, b) -> Integer.compare(b.getComplaintId(), a.getComplaintId()));
            out.print(complaintsToJsonArray(studentList));
            out.flush();
            return;
        }

        // 5. List all complaints (sorted newest first)
        if ("list".equalsIgnoreCase(action)) {
            List<Complaint> all = complaintService.getAllComplaints();
            all.sort((a, b) -> Integer.compare(b.getComplaintId(), a.getComplaintId()));
            out.print(complaintsToJsonArray(all));
            out.flush();
            return;
        }

        // 4. Query a specific complaint by ID
        if (idParam != null && !idParam.trim().isEmpty()) {
            try {
                int complaintId = Integer.parseInt(idParam.trim());
                Complaint complaint = complaintService.searchComplaint(complaintId);

                if (complaint != null) {
                    HttpSession session = request.getSession(false);
                    String sessionStudentId = (session != null) ? (String) session.getAttribute("studentId") : null;
                    String reqStudentId = request.getParameter("studentId");
                    String loggedInStudentId = (sessionStudentId != null && !sessionStudentId.trim().isEmpty())
                            ? sessionStudentId.trim()
                            : (reqStudentId != null && !reqStudentId.trim().isEmpty() ? reqStudentId.trim() : null);

                    String roleParam = request.getParameter("role");
                    boolean isAdmin = "admin".equalsIgnoreCase(roleParam);

                    // A logged-in student must only be able to view complaints that belong to their own Student ID
                    if (!isAdmin && loggedInStudentId != null && !complaint.getStudentId().equalsIgnoreCase(loggedInStudentId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        out.print("{\"success\":false,\"message\":\"You are not authorized to view this complaint.\"}");
                    } else if (!isAdmin && loggedInStudentId == null) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        out.print("{\"success\":false,\"message\":\"You are not authorized to view this complaint.\"}");
                    } else {
                        out.print(complaintToJson(complaint));
                    }
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"success\":false,\"message\":\"Complaint #" + complaintId + " not found.\"}");
                }
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\":false,\"message\":\"Invalid Complaint ID format. ID must be a numeric integer.\"}");
            }
            out.flush();
            return;
        }

        // Default: return all complaints
        List<Complaint> all = complaintService.getAllComplaints();
        out.print(complaintsToJsonArray(all));
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");

        // Action: Update status
        if ("updateStatus".equalsIgnoreCase(action)) {
            handleUpdateStatus(request, response, out);
            return;
        }

        // Action: Register complaint (default)
        handleRegisterComplaint(request, response, out);
    }

    private void handleRegisterComplaint(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        String studentId = request.getParameter("studentId");
        String studentName = request.getParameter("studentName");
        String category = request.getParameter("category");
        String location = request.getParameter("location");
        String description = request.getParameter("description");

        // Auto-fill student details from session if available and not explicitly provided
        HttpSession session = request.getSession(false);
        if (session != null) {
            if ((studentId == null || studentId.trim().isEmpty()) && session.getAttribute("studentId") != null) {
                studentId = (String) session.getAttribute("studentId");
            }
            if ((studentName == null || studentName.trim().isEmpty()) && session.getAttribute("studentName") != null) {
                studentName = (String) session.getAttribute("studentName");
            }
        }

        // Validation
        if (!Validation.validateStudentId(studentId)) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Student ID cannot be empty.");
            return;
        }
        if (!Validation.validateStudentIdFormat(studentId)) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Invalid Student ID format. Example: 26MCAB59");
            return;
        }
        if (!Validation.validateStudentName(studentName)) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Student Name must contain only letters and spaces.");
            return;
        }
        if (!Validation.validateCategory(category)) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Please select a complaint category.");
            return;
        }
        if (!Validation.validateLocation(location)) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Location cannot be empty.");
            return;
        }
        if (!Validation.validateDescription(description)) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Complaint description must contain at least 10 characters.");
            return;
        }

        // Complaint ID is strictly auto-generated by the system for all new complaints
        int complaintId = 0;

        Complaint complaint = new Complaint(
                complaintId,
                studentId.trim().toUpperCase(),
                studentName.trim(),
                category.trim(),
                description.trim(),
                location.trim(),
                "Pending"
        );

        try {
            complaintService.addComplaint(complaint);
            out.print("{\"success\":true,\"message\":\"Complaint registered successfully! (Complaint ID: #"
                    + complaint.getComplaintId() + ")\",\"complaint\":"
                    + complaintToJson(complaint) + "}");
            out.flush();
        } catch (InvalidComplaintException e) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            sendError(response, out, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error saving complaint.");
        }
    }

    private void handleUpdateStatus(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        String idParam = request.getParameter("complaintId");
        String newStatus = request.getParameter("newStatus");
        if (newStatus == null || newStatus.trim().isEmpty()) {
            newStatus = request.getParameter("status");
        }

        if (idParam == null || idParam.trim().isEmpty()) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Complaint ID is required.");
            return;
        }

        int complaintId;
        try {
            complaintId = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Complaint ID must be an integer.");
            return;
        }

        if (newStatus == null || newStatus.trim().isEmpty()) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "New status is required.");
            return;
        }

        String statusClean = newStatus.trim();
        if (!"Pending".equalsIgnoreCase(statusClean)
                && !"In Progress".equalsIgnoreCase(statusClean)
                && !"Resolved".equalsIgnoreCase(statusClean)) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, "Invalid status. Allowed values: Pending, In Progress, Resolved.");
            return;
        }

        // Canonical case
        if ("pending".equalsIgnoreCase(statusClean)) statusClean = "Pending";
        else if ("in progress".equalsIgnoreCase(statusClean)) statusClean = "In Progress";
        else if ("resolved".equalsIgnoreCase(statusClean)) statusClean = "Resolved";

        try {
            boolean updated = complaintService.updateStatus(complaintId, statusClean);
            if (updated) {
                Complaint refreshed = complaintService.searchComplaint(complaintId);
                out.print("{\"success\":true,\"message\":\"Complaint status updated successfully.\",\"complaint\":"
                        + complaintToJson(refreshed) + "}");
                out.flush();
            } else {
                sendError(response, out, HttpServletResponse.SC_NOT_FOUND, "Complaint #" + complaintId + " not found.");
            }
        } catch (InvalidComplaintException e) {
            sendError(response, out, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            sendError(response, out, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error updating complaint.");
        }
    }

    private void sendError(HttpServletResponse response, PrintWriter out, int statusCode, String message) {
        response.setStatus(statusCode);
        out.print("{\"success\":false,\"message\":\"" + escapeJson(message) + "\"}");
        out.flush();
    }

    private String complaintToJson(Complaint c) {
        if (c == null) return "null";
        return "{"
                + "\"success\":true,"
                + "\"complaintId\":" + c.getComplaintId() + ","
                + "\"studentId\":\"" + escapeJson(c.getStudentId()) + "\","
                + "\"studentName\":\"" + escapeJson(c.getStudentName()) + "\","
                + "\"category\":\"" + escapeJson(c.getCategory()) + "\","
                + "\"location\":\"" + escapeJson(c.getLocation()) + "\","
                + "\"description\":\"" + escapeJson(c.getDescription()) + "\","
                + "\"status\":\"" + escapeJson(c.getStatus()) + "\","
                + "\"createdAt\":\"" + escapeJson(c.getCreatedAt() != null ? c.getCreatedAt() : "") + "\","
                + "\"updatedAt\":\"" + escapeJson(c.getUpdatedAt() != null ? c.getUpdatedAt() : "") + "\""
                + "}";
    }

    private String complaintsToJsonArray(List<Complaint> list) {
        StringBuilder sb = new StringBuilder("[");
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(complaintToJson(list.get(i)));
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\r", "\\r")
                   .replace("\n", "\\n");
    }
}

