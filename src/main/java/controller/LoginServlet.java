package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.Student;
import service.StudentService;

/**
 * Servlet handling student authentication and session creation.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentId = request.getParameter("studentId");
        String password = request.getParameter("password");
        if (studentId != null && password != null) {
            doPost(request, response);
            return;
        }
        response.sendRedirect("login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String studentId = request.getParameter("studentId");
        String password = request.getParameter("password");

        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                || (request.getHeader("Accept") != null && request.getHeader("Accept").contains("application/json"));

        try {
            Student student = studentService.authenticate(studentId, password);

            // Create new session or obtain existing
            HttpSession session = request.getSession(true);
            session.setAttribute("studentId", student.getStudentId());
            session.setAttribute("studentName", student.getStudentName());
            session.setAttribute("studentEmail", student.getEmail());

            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.print("{\"success\":true,\"message\":\"Login successful!\",\"studentId\":\""
                        + escapeJson(student.getStudentId()) + "\",\"studentName\":\""
                        + escapeJson(student.getStudentName()) + "\",\"redirectUrl\":\"dashboard.jsp\"}");
                out.flush();
            } else {
                response.sendRedirect("dashboard.jsp");
            }

        } catch (IllegalArgumentException e) {
            String errorMsg = e.getMessage();
            if (isAjax) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.print("{\"success\":false,\"message\":\"" + escapeJson(errorMsg) + "\"}");
                out.flush();
            } else {
                String encodedErr = URLEncoder.encode(errorMsg, StandardCharsets.UTF_8);
                response.sendRedirect("login.html?error=" + encodedErr);
            }
        } catch (Exception e) {
            String errorMsg = "An unexpected error occurred during login. Please try again.";
            if (isAjax) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.print("{\"success\":false,\"message\":\"" + escapeJson(errorMsg) + "\"}");
                out.flush();
            } else {
                String encodedErr = URLEncoder.encode(errorMsg, StandardCharsets.UTF_8);
                response.sendRedirect("login.html?error=" + encodedErr);
            }
        }
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
