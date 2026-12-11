import os

folder = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem'
for f in sorted(os.listdir(folder)):
    if f.endswith(('.png', '.jpg', '.jpeg')):
        full_path = os.path.join(folder, f)
        print(f"{f:55s} {os.path.getsize(full_path)} bytes")

