import re
from PIL import Image, ImageDraw, ImageFont

def render_vscode_snippet(filename, filepath_tab, code_str, output_png):
    BG_COLOR = "#1E1E1E"
    TAB_BG = "#2D2D2D"
    HEADER_BG = "#323233"
    GUTTER_COLOR = "#858585"
    KEYWORD_COLOR = "#C586C0"
    TYPE_COLOR = "#4EC9B0"
    STRING_COLOR = "#CE9178"
    COMMENT_COLOR = "#6A9955"
    NUMBER_COLOR = "#B5CEA8"
    ANNOTATION_COLOR = "#DCDCAA"
    XML_TAG_COLOR = "#569CD6"

    font_code = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 15)
    font_bold = ImageFont.truetype("C:/Windows/Fonts/consolab.ttf", 15)
    font_tab = ImageFont.truetype("C:/Windows/Fonts/segoeui.ttf", 12)

    lines = code_str.strip().split("\n")
    line_h = 24
    header_h = 38
    padding_left = 65
    padding_right = 35
    padding_bottom = 20

    max_line_len = max(len(l) for l in lines)
    width = max(800, min(950, max_line_len * 10 + padding_left + padding_right))
    height = header_h + len(lines) * line_h + padding_bottom

    img = Image.new("RGB", (width, height), color=BG_COLOR)
    draw = ImageDraw.Draw(img)

    draw.rectangle([0, 0, width, header_h], fill=HEADER_BG)

    dot_y = 19
    draw.ellipse([14, dot_y-5, 24, dot_y+5], fill="#FF5F56")
    draw.ellipse([32, dot_y-5, 42, dot_y+5], fill="#FFBD2E")
    draw.ellipse([50, dot_y-5, 60, dot_y+5], fill="#27C93F")

    tab_w = len(filepath_tab) * 8 + 45
    draw.rectangle([80, 0, 80 + tab_w, header_h], fill=TAB_BG)
    draw.line([80, header_h-1, 80 + tab_w, header_h-1], fill=BG_COLOR, width=2)
    draw.text((95, 10), filepath_tab, fill="#E1E1E1", font=font_tab)

    gutter_x = padding_left - 15
    draw.line([gutter_x, header_h, gutter_x, height], fill="#2D2D2D", width=1)

    curr_y = header_h + 12

    for idx, line in enumerate(lines):
        line_num = str(idx + 1)
        bbox = font_code.getbbox(line_num)
        ln_w = bbox[2] - bbox[0]
        draw.text((gutter_x - 12 - ln_w, curr_y), line_num, fill=GUTTER_COLOR, font=font_code)

        render_line_tokens(draw, line, padding_left, curr_y, font_code, font_bold)
        curr_y += line_h

    img.save(output_png, quality=95)
    print(f"Saved: {output_png} (size: {img.size})")

def render_line_tokens(draw, line, start_x, y, font, font_bold):
    KEYWORD_SET = {
        "package", "import", "public", "private", "protected", "class", "interface",
        "extends", "implements", "void", "return", "if", "else", "for", "while",
        "new", "throw", "throws", "try", "catch", "static", "final", "boolean",
        "int", "double", "float", "long", "short", "byte", "char", "null", "true", "false",
        "super", "this", "@Override"
    }
    TYPE_SET = {
        "String", "Complaint", "ComplaintOperations", "ComplaintService", "Student",
        "StudentService", "DataRepository", "Validation", "InvalidComplaintException",
        "ArrayList", "List", "HttpServlet", "HttpServletRequest", "HttpServletResponse",
        "HttpSession", "IOException", "ServletException", "URLEncoder"
    }

    token_pattern = re.compile(
        r'(\/\*.*?\*\/|\/\/.*|<!--.*?-->|<%--.*?--%>)'
        r'|(".*?"|\'.*?\')'
        r'|(@\w+)'
        r'|(<\/?[\w:-]+|\/?>|<%[@=]?|%>)'
        r'|([A-Za-z_]\w*)'
        r'|(\d+)'
        r'|([^\s\w]+)'
        r'|(\s+)'
    )

    x = start_x
    for match in token_pattern.finditer(line):
        token = match.group(0)
        c1, c2, c3, c4, c5, c6, c7, c8 = match.groups()

        color = "#D4D4D4"
        cur_font = font

        if c1:
            color = "#6A9955"
        elif c2:
            color = "#CE9178"
        elif c3:
            color = "#DCDCAA"
        elif c4:
            color = "#569CD6"
        elif c5:
            if c5 in KEYWORD_SET:
                color = "#C586C0"
            elif c5 in TYPE_SET:
                color = "#4EC9B0"
            elif line.strip().startswith("<") and not line.strip().startswith("<!--"):
                color = "#9CDCFE"
            else:
                color = "#D4D4D4"
        elif c6:
            color = "#B5CEA8"
        elif c7:
            if c7 in ["<", ">", "/", "<=", ">=", "==", "!=", "&&", "||"]:
                color = "#569CD6"
            else:
                color = "#D4D4D4"

        draw.text((x, y), token, fill=color, font=cur_font)
        bbox = font.getbbox(token)
        x += (bbox[2] - bbox[0])

# 1. LoginServlet.java
login_servlet_code = '''package controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Student;
import service.StudentService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final StudentService studentService = new StudentService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentId = request.getParameter("studentId");
        String password = request.getParameter("password");

        try {
            Student student = studentService.authenticate(studentId, password);
            HttpSession session = request.getSession(true);
            session.setAttribute("studentId", student.getStudentId());
            session.setAttribute("studentName", student.getStudentName());
            session.setAttribute("studentEmail", student.getEmail());
            response.sendRedirect("dashboard.jsp");
        } catch (IllegalArgumentException e) {
            String err = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect("login.html?error=" + err);
        }
    }
}'''

render_vscode_snippet("LoginServlet.java", "src/main/java/controller/LoginServlet.java",
                      login_servlet_code, "vscode_8_6_loginservlet_updated.png")

# 2. dashboard.jsp
dashboard_jsp_code = '''<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    String studentId = (String) session.getAttribute("studentId");
    String studentName = (String) session.getAttribute("studentName");
    if (studentId == null || studentId.trim().isEmpty()) {
        response.sendRedirect("login.html");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head><title>Dashboard | CampusCare</title></head>
<body>
    <h1>CampusCare Dashboard</h1>
    <p>Welcome, <strong><%= studentName != null ? studentName : studentId %></strong></p>
    <a href="register-complaint.html"><button>Register New Complaint</button></a>
    <a href="my-complaints.html"><button>View My Complaints</button></a>
    <a href="track-complaint.html"><button>Track Complaint</button></a>
    <a href="logout"><button>Logout</button></a>
</body>
</html>'''

render_vscode_snippet("dashboard.jsp", "src/main/webapp/dashboard.jsp",
                      dashboard_jsp_code, "vscode_8_8_dashboardjsp_updated.png")

