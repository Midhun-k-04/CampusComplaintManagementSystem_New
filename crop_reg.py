from PIL import Image

im = Image.open(r"C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\live_register_complaint.png")
print("Full size:", im.size)
# Crop card from (360, 40) to (920, 930)
card = im.crop((360, 30, 920, 920))
card.save(r"C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\cropped_register_complaint.png")
print("Cropped register complaint size:", card.size)

