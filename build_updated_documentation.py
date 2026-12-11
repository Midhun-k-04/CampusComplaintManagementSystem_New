import docx
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from PIL import Image
import xml.etree.ElementTree as ET
import os
import shutil

orig_doc_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'
out_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\CampusCare_Updated_Documentation.docx'

print("Loading original document...")
doc = docx.Document(orig_doc_path)

# -----------------------------------------------------------------------------
# 1. Image Replacement Map
# -----------------------------------------------------------------------------
# Replace binary image blobs in doc.part.related_parts
image_replacements = {
    # Figure 7.7 & Figure A.4: Complaint Registration Form
    'rId25': r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\cropped_register_complaint.png',
    # Figure 7.10: LoginServlet source code snippet
    'rId28': r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\vscode_8_6_loginservlet_updated.png',
    # Figure 7.11 & Figure A.7: Protected Student Dashboard
    'rId29': r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\cropped_dash_live.png',
    # Figure 7.12 & Figure A.8: Server-side Authentication Error (styled alert banner)
    'rId30': r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\cropped_login_error.png',
    # Section 8.6: LoginServlet code image
    'rId38': r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\vscode_8_6_loginservlet_updated.png',
    # Section 8.8: dashboard.jsp code image
    'rId40': r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\vscode_8_8_dashboardjsp_updated.png',
}

for rel_id, new_img_path in image_replacements.items():
    if rel_id in doc.part.related_parts:
        part = doc.part.related_parts[rel_id]
        with open(new_img_path, 'rb') as f:
            new_blob = f.read()
        part._blob = new_blob
        print(f"Replaced image blob for {rel_id} with {os.path.basename(new_img_path)}")

# -----------------------------------------------------------------------------
# 2. Adjust XML Dimensions (cx, cy) for replaced images
# -----------------------------------------------------------------------------
# Target paragraphs where these images reside
ns = {
    'wp': 'http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing',
    'a': 'http://schemas.openxmlformats.org/drawingml/2006/main',
    'r': 'http://schemas.openxmlformats.org/officeDocument/2006/relationships'
}

def resize_image_in_paragraph(p, rel_id, img_path, max_w_in=5.4, max_h_in=5.2):
    with Image.open(img_path) as im:
        w_px, h_px = im.size
    aspect = h_px / w_px
    scaled_h = max_w_in * aspect
    if scaled_h <= max_h_in:
        final_w_emu = int(max_w_in * 914400)
        final_h_emu = int(scaled_h * 914400)
    else:
        final_h_emu = int(max_h_in * 914400)
        final_w_emu = int((max_h_in / aspect) * 914400)

    for r in p.runs:
        r_elem = r._element
        blips = r_elem.xpath(f'.//a:blip[@r:embed="{rel_id}"]')
        if blips:
            extents = r_elem.xpath('.//wp:extent')
            for ext in extents:
                ext.set('cx', str(final_w_emu))
                ext.set('cy', str(final_h_emu))
            a_exts = r_elem.xpath('.//a:xfrm/a:ext')
            for a_ext in a_exts:
                a_ext.set('cx', str(final_w_emu))
                a_ext.set('cy', str(final_h_emu))
            print(f"  Adjusted extent in P: w={final_w_emu/914400:.2f} in, h={final_h_emu/914400:.2f} in")

for p_idx, p in enumerate(doc.paragraphs):
    for rel_id, img_path in image_replacements.items():
        if rel_id in p._element.xml:
            resize_image_in_paragraph(p, rel_id, img_path)

# -----------------------------------------------------------------------------
# 3. Precise Text Updates
# -----------------------------------------------------------------------------
def replace_para_text(p, old_sub, new_sub):
    if old_sub in p.text:
        # Preserve run style by setting on first run or clear others
        p.text = p.text.replace(old_sub, new_sub)
        return True
    return False

# Section 4.1: Implemented & Verified Features
p79 = doc.paragraphs[79]
p79.text = "Web Front End. Multiple HTML5/CSS3 pages were created to provide a front end. These pages are: index.jsp, login.html, student-register.html, register-complaint.html, track-complaint.html, my-complaints.html, dashboard.html, admin-complaints.html."

p81 = doc.paragraphs[81]
p81.text = "Login Servlet. The LoginServlet was implemented using Jakarta Servlet 6.0, to process POST requests. It extracts and validates user credentials against StudentService and DataRepository using SHA-256 cryptographic password hashing, and creates an HttpSession. It will then redirect users to dashboard.jsp."

p82 = doc.paragraphs[82]
p82.text = "Dashboard page. A protected dashboard page (dashboard.jsp) has been created to check session attributes, display logged-in student details, provide direct links to register complaints, track status, view my complaints, and redirect users back to login.html if they are not authenticated."

p84 = doc.paragraphs[84]
p84.text = "Maven Build & Tomcat Deployment. All the code was compiled using the pom.xml file. The WAR file has been created called campuscare_new.war. The application has been deployed to Apache Tomcat 10.1.60 under the /campuscare_new context."

# Section 4.2: System Boundaries and Exclusions
p87 = doc.paragraphs[87]
p87.text = "Relational Database Schema & Persistent Data Repository: An enterprise relational schema (schema.sql) defining students and complaints tables with auto-incrementing primary keys, constraints, and foreign key relationships has been established. At runtime, data is persisted to disk by DataRepository to ensure durability across server restarts. Future work includes production JDBC connection pooling."

p88 = doc.paragraphs[88]
p88.text = "ComplaintService Integrated with Web Tier: The Java ComplaintService and DataRepository are directly integrated with the web application via ComplaintServlet (handling /complaints and /complaint endpoints), processing live complaint registration, automated ID assignment, status searches, admin updates, and real-time dashboard metrics."

p89 = doc.paragraphs[89]
p89.text = "Web Forms Connected to Backend Servlets: Complaint submission, tracking, and management forms communicate directly with ComplaintServlet and RegisterServlet via asynchronous JavaScript (fetch) and standard HTTP requests, storing complaints and users in the backend service layer rather than relying on browser local storage."

p90 = doc.paragraphs[90]
p90.text = "Dynamic Authentication with Password Hashing: The LoginServlet no longer relies on static hardcoded test credentials. It authenticates users dynamically via StudentService against credentials persisted in DataRepository, verifying passwords using SHA-256 cryptographic hashing."

# Section 6.3: Web User Interface Navigation Workflow
p135 = doc.paragraphs[135]
p135.text = "The web application provides a structured portal. The index.jsp page contains a dashboard with a sidebar that displays information about the institution, status counters and links to navigate. From here users can click on login.html to input their credentials, student-register.html to view the registration form, register-complaint.html to input their complaint information, track-complaint.html to check on the status of their ticket, my-complaints.html to review their submitted complaints, and admin-complaints.html to manage the status of complaints."

# Section 6.4: Server-Side Authentication and Session Workflow
p141 = doc.paragraphs[141]
p141.text = "4. Authenticate: The servlet verifies credentials dynamically against StudentService and DataRepository using SHA-256 password hashing. If credentials match, session creation proceeds; if they do not match, the user is redirected to login.html?error=... where an inline styled alert banner is displayed."

p143 = doc.paragraphs[143]
p143.text = "6. Add Student ID to Session & Redirect to Dashboard: The student ID, full name, and email are bound to the session by calling session.setAttribute(). The browser is then redirected to dashboard.jsp."

# Section 7.3.2: Web Pages and Structure
p228 = doc.paragraphs[228]
p228.text = "The web page was created using eight main pages:"

p232 = doc.paragraphs[232]
p232.text = "register-complaint.html – This is a form for registering a complaint. Contains fields for Student ID, Name, Category drop down box, Location and Description. The Complaint ID is assigned automatically by the backend upon submission."

p235 = doc.paragraphs[235]
# Append my-complaints.html after dashboard.html
p235.text = "dashboard.html – This is the initial dashboard prototype. Contains quick links to all parts of the portal.\nmy-complaints.html – Dedicated student grievance dashboard displaying live statuses, summary counts, and history of all complaints submitted by the authenticated student."

# Section 7.3.5: Technical Clarification on Client Data Handling
p241 = doc.paragraphs[241]
p241.text = "It is important to note that while Phase 3 initially prototyped forms using localStorage in the browser, the updated system integrates all web forms directly with the server-side ComplaintServlet and persistent DataRepository for production data persistence."

# Section 7.4.2: Controller Module: LoginServlet.java
p262 = doc.paragraphs[262]
p262.text = "Comparing the values provided against genuine registered student records via StudentService.authenticate(), which verifies passwords using cryptographic SHA-256 hashing against DataRepository (replacing hardcoded test credentials)."

p264 = doc.paragraphs[264]
p264.text = "If credentials do not match, the user is redirected to login.html?error=... with a URL-encoded error message, which is dynamically rendered inside an alert banner on the login card, or returned as an HTTP 401 JSON error for AJAX requests."

# Section 7.4.3: Protected View Module: dashboard.jsp
p267 = doc.paragraphs[267]
p267.text = "If the value of the variable studentId is null (no user is logged in) then the server will send a redirect to login.html. If there is a valid session, the dashboard card displays the student's full name, ID, and email address, along with action buttons to Register New Complaint, View My Complaints, Track Complaint, Go to CampusCare, and Logout."

# Section 7.4.5: Registration Controller: RegisterServlet.java
p271 = doc.paragraphs[271]
p271.text = "The RegisterServlet uses the @WebServlet annotation to map this servlet to the '/register' endpoint. This means any POST requests made to the student registration form will be sent here. The servlet extracts the variables studentId, studentName, email, password and confirmPassword. The servlet then checks if all fields have a value. Then it checks if the studentId matches the regex pattern ^[0-9]{2}MCAB[0-9]{2}$, this is the pattern for university Student IDs. If the studentName only contains letters, the email is valid, the password is at least 8 characters long and matches the confirmPassword then it is valid. In the updated system, RegisterServlet forwards validated credentials to StudentService.register(), which hashes the password using SHA-256 and persists the student record into DataRepository, allowing the student to immediately log in."

# Section 8.6: Functional Explanation
p348 = doc.paragraphs[348]
p348.text = "Functionality: Login credentials are extracted and validated. StudentService authenticates the student against DataRepository using SHA-256 password hashing. If valid, an HttpSession is created storing studentId, studentName, and studentEmail, and the student is redirected to dashboard.jsp. If invalid, the servlet redirects to login.html with an error query parameter."

# Section 8.8: Functional Explanation
p360 = doc.paragraphs[360]
p360.text = "Functionality: The JSP scriptlet prevents unauthorised users from accessing the page and sets strict no-cache HTTP headers. If session.getAttribute('studentId') is null, the user is redirected to login.html. If authenticated, the dashboard renders the student's profile information and action links for registering complaints, viewing personal grievance history, and terminating the session."

# Section 10: Future Enhancements
p414 = doc.paragraphs[414]
p414.text = "While an enterprise relational schema (schema.sql) and thread-safe persistent file repository (DataRepository) have now been established, future improvements will transition from direct file-backed persistence to connection-pooled JDBC transactions using HikariCP and MySQL/PostgreSQL:"

p422 = doc.paragraphs[422]
p422.text = "Cryptographic hashing using SHA-256 via PasswordUtil is now implemented in the application to ensure passwords are never stored in plaintext. In future production releases, adaptive key derivation algorithms such as BCrypt (org.mindrot:jbcrypt) or Argon2 with configurable work factors and individual salts will be introduced."

p424 = doc.paragraphs[424]
p424.text = "In the updated system, ComplaintServlet and ComplaintService directly integrate the web forms with the service layer. Future enhancements will expand this foundation to provide formal RESTful API documentation using OpenAPI/Swagger specifications and comprehensive JSON endpoints."

# Section 11: Conclusion
p438 = doc.paragraphs[438]
p438.text = "With the successful implementation of persistent storage, cryptographic password hashing, automated ticket ID assignment, and direct web-backend integration through ComplaintServlet, the application reliably meets all requirements of the Java and Web Programming Laboratory. The skills and techniques learned will help create advanced enterprise applications in later semesters."

# APPENDIX A.4
p456 = doc.paragraphs[456]
p456.text = "Description: Standardized complaint form capturing Student ID, Student Name, Category of Facility (Computer Lab, Classroom, Library, Hostel, Transport, Other), Location and Description (Text area with min 10 characters). A unique Complaint ID is generated automatically by the backend upon submission."

# APPENDIX A.7
p468 = doc.paragraphs[468]
p468.text = "This shows the logged in students page. The user can see the session attributes have been successfully bound (Student ID, Full Name, Email). The page is protected using HttpSession and strict no-cache headers. Action buttons allow students to Register New Complaint, View My Complaints, Track Complaint, Go to CampusCare, and Logout."

# APPENDIX A.8
p472 = doc.paragraphs[472]
p472.text = "This shows the server-side authentication error feedback. When invalid credentials are submitted to LoginServlet, the user is redirected to login.html?error=... and an inline red alert banner ('Invalid Student ID or Password.') is dynamically displayed directly on the login card."

# -----------------------------------------------------------------------------
# 4. Add Appendix A.13: My Complaints Student Grievance Portal
# -----------------------------------------------------------------------------
my_complaints_img = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\docs\screenshots\06_my_complaints_portal.png'
if not os.path.exists(my_complaints_img):
    my_complaints_img = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\Phase3_Screenshot_My_Complaints_Page.png'

# Find the end of Appendix (before Section 12 References)
ref_idx = -1
for i, p in enumerate(doc.paragraphs):
    if "12.REFERENCES" in p.text or "12. REFERENCES" in p.text:
        ref_idx = i
        break

if ref_idx != -1:
    ref_p = doc.paragraphs[ref_idx]
    
    # Add Heading A.13
    p_h = doc.add_paragraph()
    p_h.text = "A.13 Student Live Grievance History and Tracking Portal (my-complaints.html)"
    p_h.style = doc.paragraphs[453].style
    ref_p._p.addprevious(p_h._p)
    
    # Add Image
    p_img = doc.add_paragraph()
    p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run_img = p_img.add_run()
    run_img.add_picture(my_complaints_img, width=Inches(5.6))
    ref_p._p.addprevious(p_img._p)
    
    # Add Caption
    p_cap = doc.add_paragraph()
    p_cap.text = "Figure A.13: Student Live Grievance History and Tracking Portal (my-complaints.html)"
    p_cap.style = doc.paragraphs[455].style
    p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
    ref_p._p.addprevious(p_cap._p)
    
    # Add Description
    p_desc = doc.add_paragraph()
    p_desc.text = "Description: Shows the dedicated student grievance dashboard. Authenticated students can view dynamic summary tiles (Total, Pending, In Progress, Resolved) and track all complaints submitted under their student account in real-time with live progress badges and submission timestamps."
    p_desc.style = doc.paragraphs[456].style
    ref_p._p.addprevious(p_desc._p)
    print("Added Section A.13 and Figure A.13 for my-complaints.html!")

# -----------------------------------------------------------------------------
# 5. Save Updated Document
# -----------------------------------------------------------------------------
doc.save(out_path)
print(f"Successfully saved updated document to: {out_path}")

# Also copy to original project folder for convenience
shutil.copy2(out_path, r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Updated_Documentation.docx')
print("Also copied to C:\\Users\\krishnakumar\\Desktop\\CampusComplaintManagementSystem\\CampusCare_Updated_Documentation.docx")

