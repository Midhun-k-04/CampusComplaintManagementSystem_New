import docx
import xml.etree.ElementTree as ET

doc_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'
doc = docx.Document(doc_path)

ns = {
    'a': 'http://schemas.openxmlformats.org/drawingml/2006/main',
    'r': 'http://schemas.openxmlformats.org/officeDocument/2006/relationships',
    'w': 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'
}

for p_idx, p in enumerate(doc.paragraphs):
    for r in p.runs:
        if 'graphic' in r._element.xml:
            root = ET.fromstring(r._element.xml)
            blips = root.findall('.//{http://schemas.openxmlformats.org/drawingml/2006/main}blip')
            for b in blips:
                embed_id = b.attrib.get('{http://schemas.openxmlformats.org/officeDocument/2006/relationships}embed')
                # Find caption
                caption = ""
                for offset in range(-2, 3):
                    idx = p_idx + offset
                    if 0 <= idx < len(doc.paragraphs):
                        t = doc.paragraphs[idx].text.strip()
                        if t.startswith(('Figure', 'Table', 'A.')):
                            caption += f" [{t}]"
                print(f"Para {p_idx:3d} | Rel: {embed_id} | Caption: {caption}")

