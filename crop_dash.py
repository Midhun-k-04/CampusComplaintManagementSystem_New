from PIL import Image

im = Image.open(r"C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\docs\screenshots\08_student_dashboard_live.png")
print("Full size:", im.size)
# Center card
card = im.crop((370, 40, 910, 860))
card.save(r"C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\cropped_dashboard.png")
print("Cropped dashboard size:", card.size)

