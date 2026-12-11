import docx
import os
import shutil

doc_path = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem\CampusCare_Final_Project_Documentation_Code_Screenshots.docx'
doc = docx.Document(doc_path)

out_dir = r'C:\Users\krishnakumar\Desktop\CampusComplaintManagementSystem_New\extracted_orig_images'
os.makedirs(out_dir, exist_ok=True)

# Map part to file
count = 0
for rel_id, part in doc.part.related_parts.items():
    if "image" in part.content_type:
        count += 1
        ext = part.content_type.split("/")[-1]
        fn = f"image_{count}_{rel_id}.{ext}"
        with open(os.path.join(out_dir, fn), "wb") as f:
            f.write(part.blob)

print(f"Extracted {count} images to {out_dir}")

