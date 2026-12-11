from PIL import Image

imgs = [
    r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\Current_Live_Register_Complaint_Page.png',
    r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\Phase3_Screenshot6_Complaint_Page_Updated.png',
    r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\docs\screenshots\03_register_complaint_form_no_id.png'
]

for p in imgs:
    im = Image.open(p)
    print(p, im.size)

