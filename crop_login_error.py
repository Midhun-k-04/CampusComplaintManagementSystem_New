from PIL import Image

im = Image.open(r"C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\live_login_error.png")
print("Full size:", im.size)

# Find bounding box of content (card is centered on light background)
# The login card is in the center
# Width is 1280, center is 640. Card is ~440px wide -> 420 to 860
card = im.crop((380, 80, 900, 720))
card.save(r"C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\cropped_login_error.png")
print("Cropped login error size:", card.size)

