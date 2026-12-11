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

import model.Student;
import service.StudentService;

/**
 * Servlet handling student registration with persistence and validation.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("student-register.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String studentId = request.getParameter("studentId");
        String studentName = request.getParameter("studentName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                || (request.getHeader("Accept") != null && request.getHeader("Accept").contains("application/json"));

        try {
            Student registered = studentService.register(studentId, studentName, email, password, confirmPassword);

            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.print("{\"success\":true,\"message\":\"Registration successful! You can now log in.\",\"studentId\":\""
                        + escapeJson(registered.getStudentId()) + "\"}");
                out.flush();
            } else {
                String successMsg = URLEncoder.encode("Registration successful! Please log in with your credentials.", StandardCharsets.UTF_8);
                response.sendRedirect("login.html?success=" + successMsg);
            }

        } catch (IllegalArgumentException e) {
            String errorMsg = e.getMessage();
            if (isAjax) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.print("{\"success\":false,\"message\":\"" + escapeJson(errorMsg) + "\"}");
                out.flush();
            } else {
                String encodedErr = URLEncoder.encode(errorMsg, StandardCharsets.UTF_8);
                response.sendRedirect("student-register.html?error=" + encodedErr);
            }
        } catch (Exception e) {
            String errorMsg = "An unexpected error occurred during registration. Please try again.";
            if (isAjax) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.print("{\"success\":false,\"message\":\"" + escapeJson(errorMsg) + "\"}");
                out.flush();
            } else {
                String encodedErr = URLEncoder.encode(errorMsg, StandardCharsets.UTF_8);
                response.sendRedirect("student-register.html?error=" + encodedErr);
            }
        }
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
