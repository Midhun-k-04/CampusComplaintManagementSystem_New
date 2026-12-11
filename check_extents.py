import docx
import xml.etree.ElementTree as ET

doc_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'
doc = docx.Document(doc_path)

target_paras = [246, 279, 281, 283, 346, 358, 454, 466, 470]

for p_idx in target_paras:
    p = doc.paragraphs[p_idx]
    for r in p.runs:
        if 'graphic' in r._element.xml:
            root = ET.fromstring(r._element.xml)
            extent = root.find('.//{http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing}extent')
            blip = root.find('.//{http://schemas.openxmlformats.org/drawingml/2006/main}blip')
            cx = extent.attrib.get('cx') if extent is not None else None
            cy = extent.attrib.get('cy') if extent is not None else None
            embed = blip.attrib.get('{http://schemas.openxmlformats.org/officeDocument/2006/relationships}embed') if blip is not None else None
            print(f"Para {p_idx:3d} | Rel: {embed} | cx={cx} ({int(cx)/914400:.2f} in), cy={cy} ({int(cy)/914400:.2f} in)")

