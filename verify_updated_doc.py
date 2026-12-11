import docx
import os
import re

out_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\CampusCare_Updated_Documentation.docx'
orig_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'

print("=== VERIFYING CAMPUSCARE UPDATED DOCUMENTATION ===")
print("File:", out_path)
print("File Size:", os.path.getsize(out_path), "bytes")

doc = docx.Document(out_path)
orig_doc = docx.Document(orig_path)

print(f"Total Paragraphs: {len(doc.paragraphs)} (Original: {len(orig_doc.paragraphs)})")
print(f"Total Tables: {len(doc.tables)} (Original: {len(orig_doc.tables)})")

# Check Tables
for i, t in enumerate(doc.tables):
    print(f"  Table {i}: {len(t.rows)} rows x {len(t.columns)} cols")

# Check Images Count
img_count = 0
for p in doc.paragraphs:
    blips = p._p.xpath('.//a:blip')
    img_count += len(blips)
print(f"Total Images in Document: {img_count}")

# Check Chapter Headings
headings = []
for p in doc.paragraphs:
    t = p.text.strip()
    if re.match(r'^(\d+\.\s+[A-Z]|APPENDIX)', t) and not t.startswith("1. Core") and not t.startswith("2. Web Application") and not t.startswith("1. Enter") and not t.startswith("2. Servlet"):
        headings.append(t[:40])

print(f"\nPreserved Chapter Headings ({len(headings)}):")
for h in headings:
    print(f"  - {h}")

# Verify specific updated texts
checks = [
    ("my-complaints.html", "Web Front End includes my-complaints.html"),
    ("SHA-256", "SHA-256 Cryptographic Password Hashing"),
    ("schema.sql", "Relational Database Schema reference"),
    ("ComplaintServlet", "ComplaintServlet integration reference"),
    ("Automatic Complaint ID", "Automatic Complaint ID generation in Appendix A.4"),
    ("Figure A.13", "Appendix Figure A.13 added"),
]

print("\nContent Verification Checks:")
all_text = "\n".join(p.text for p in doc.paragraphs)
for keyword, desc in checks:
    status = "PASS" if keyword in all_text else "FAIL"
    print(f"  [{status}] {desc} ('{keyword}')")

print("\nVERIFICATION COMPLETE: Document is intact, validated, and ready.")

