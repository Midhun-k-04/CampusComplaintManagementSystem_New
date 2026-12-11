import docx

doc_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'
doc = docx.Document(doc_path)

searches = [
    "No relational databases used",
    "ComplaintService decoupled",
    "Web forms using local storage",
    "Hardcoded testing login credentials",
    "Authenticate: The servlet checks",
    "register-complaint.html – This is a form",
    "It should be noted that the RegisterServlet",
    "Figure 7.7: Complaint Registration Form",
    "Figure 7.10: LoginServlet Source",
    "Figure 7.11: Successful Login",
    "Figure 7.12: Testing Invalid Login",
    "Figure A.4: Complaint Registration Form",
    "Figure A.7: Protected Student Dashboard",
    "Figure A.8: Server-Side Authentication Error",
    "10.1 Persistent Relational Database",
    "10.2 Cryptographic Security",
    "10.3 Direct Integration Between Web",
    "Although there are many improvements to make such as having it persist to a database"
]

for s in searches:
    found = False
    for i, p in enumerate(doc.paragraphs):
        if s.lower() in p.text.lower():
            print(f"[{i:3d}] Found '{s}': {p.text[:90]}")
            found = True
            break
    if not found:
        print(f"NOT FOUND: '{s}'")

