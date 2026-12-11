import subprocess
import os
import urllib.request
import urllib.parse
import http.cookiejar

CHROME = r"C:\Program Files\Google\Chrome\Application\chrome.exe"
OUT_DIR = r"C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots"
os.makedirs(OUT_DIR, exist_ok=True)

def snap(url, filename, width=1280, height=900):
    dest = os.path.join(OUT_DIR, filename)
    cmd = [
        CHROME,
        "--headless=new",
        "--disable-gpu",
        "--no-sandbox",
        f"--window-size={width},{height}",
        f"--screenshot={dest}",
        url
    ]
    res = subprocess.run(cmd, capture_output=True)
    if os.path.exists(dest):
        print(f"Captured: {filename} ({os.path.getsize(dest)} bytes)")
    else:
        print(f"FAILED: {filename}")

# Test simple pages
snap("http://localhost:8080/campuscare_new/index.jsp", "live_index.png", 1280, 800)
snap("http://localhost:8080/campuscare_new/login.html", "live_login.png", 1280, 800)
snap("http://localhost:8080/campuscare_new/login.html?error=Invalid+Student+ID+or+Password.", "live_login_error.png", 1280, 800)
snap("http://localhost:8080/campuscare_new/student-register.html", "live_register.png", 1280, 850)
snap("http://localhost:8080/campuscare_new/register-complaint.html", "live_register_complaint.png", 1280, 950)
snap("http://localhost:8080/campuscare_new/track-complaint.html", "live_track_complaint.png", 1280, 850)
snap("http://localhost:8080/campuscare_new/admin-complaints.html", "live_admin_complaints.png", 1280, 850)
snap("http://localhost:8080/campuscare_new/my-complaints.html", "live_my_complaints.png", 1280, 850)

