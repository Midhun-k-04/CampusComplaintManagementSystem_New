import docx

doc_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'
doc = docx.Document(doc_path)

for p_idx in range(310, 375):
    if p_idx < len(doc.paragraphs):
        t = doc.paragraphs[p_idx].text.strip()
        has_img = any('graphic' in r._element.xml for r in doc.paragraphs[p_idx].runs)
        if t or has_img:
            print(f"P {p_idx:3d}: (img={has_img}) {t[:80]}")

