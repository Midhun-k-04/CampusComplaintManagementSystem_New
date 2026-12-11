import docx
from PIL import Image
import io

doc = docx.Document(r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Updated.docx')

for rId in ['rId23', 'rId27', 'rId28', 'rId36', 'rId38']:
    part = doc.part.related_parts[rId]
    im = Image.open(io.BytesIO(part.blob))
    print(f"{rId}: size={im.size}")

