from PIL import Image

im = Image.open(r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\Phase4_Screenshot_Dashboard_Live_Complaints.png')
# Center card
card = im.crop((370, 40, 910, 860))
card.save(r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\live_screenshots\cropped_dash_live.png')
print('Cropped dash live:', card.size)

