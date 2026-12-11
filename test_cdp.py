import subprocess
import time
import json
import urllib.request
import base64
import os

CHROME = r"C:\Program Files\Google\Chrome\Application\chrome.exe"
proc = subprocess.Popen([
    CHROME,
    "--headless=new",
    "--remote-debugging-port=9222",
    "--disable-gpu",
    "--no-sandbox"
])

time.sleep(2)

try:
    # Get version or websocket
    req = urllib.request.urlopen("http://localhost:9222/json/version")
    ver_data = json.loads(req.read().decode("utf-8"))
    print("CDP Version:", ver_data.get("Browser"))
finally:
    proc.terminate()

