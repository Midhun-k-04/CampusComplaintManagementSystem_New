from PIL import Image
import os

images = [
    'Current_Live_Register_Complaint_Page.png',
    'Phase3_Screenshot6_Complaint_Page_Updated.png',
    'Phase3_Screenshot_My_Complaints_Page.png',
    'Phase4_Screenshot_Dashboard_Live_Complaints.png',
    'Phase4_Screenshot2_Invalid_Login.png',
    'Phase3_Screenshot1_Register_Page_Updated.png',
    'Phase3_Screenshot4_Track_Complaint_Updated.png',
    'Phase3_Screenshot5_Login_Page_Updated.png',
    'Phase3_Screenshot6B_Complaint_Registered_Success.png',
    'Phase3_Screenshot3_Admin_Complaint_Management.png'
]

folder = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem'
for img_name in images:
    p = os.path.join(folder, img_name)
    if os.path.exists(p):
        im = Image.open(p)
        print(f"{img_name:50s} Size: {im.size} Mode: {im.mode}")
    else:
        print(f"{img_name:50s} NOT FOUND")

