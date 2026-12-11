import docx
import os

doc_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'
doc = docx.Document(doc_path)

print(f'Paragraphs: {len(doc.paragraphs)}')
print(f'Tables: {len(doc.tables)}')
for i, table in enumerate(doc.tables):
    print(f'Table {i}: {len(table.rows)} rows, {len(table.columns)} cols')

img_count = 0
images_info = []
for p_idx, p in enumerate(doc.paragraphs):
    for r in p.runs:
        if 'graphic' in r._element.xml:
            img_count += 1
            # Find caption if nearby
            caption = ""
            for offset in range(-2, 3):
                idx = p_idx + offset
                if 0 <= idx < len(doc.paragraphs):
                    t = doc.paragraphs[idx].text.strip()
                    if t.startswith(('Figure', 'Table')):
                        caption = t
            images_info.append((img_count, p_idx, caption, p.text[:50]))

print(f'Total inline images found: {img_count}')
for info in images_info:
    print(f'Img {info[0]} at para {info[1]}: caption="{info[2]}" run_text="{info[3]}"')

