from pathlib import Path
import json
import pypdfium2 as pdfium
from PIL import Image, ImageOps, ImageDraw, ImageFont

root = Path(__file__).resolve().parents[1]
summary=[]
for folder in sorted((root/'.qa').iterdir()):
    files=list(folder.glob('*.pdf'))
    if not files: continue
    pdf=pdfium.PdfDocument(str(files[0]))
    thumbs=[]
    for i,page in enumerate(pdf):
        im=page.render(scale=1.5).to_pil().convert('RGB')
        im.save(folder/f'page-{i+1:02d}.png')
        text=page.get_textpage().get_text_range()
        (folder/f'page-{i+1:02d}.txt').write_text(text,encoding='utf-8')
        summary.append({'doc':files[0].stem,'page':i+1,'chars':len(text),'first':text[:100],'last':text[-130:]})
        th=im.copy(); th.thumbnail((420,595))
        tile=Image.new('RGB',(450,640),'#dddddd'); tile.paste(th,((450-th.width)//2,30))
        ImageDraw.Draw(tile).text((15,8),f'{files[0].stem[:2]} / {i+1}',fill='black')
        thumbs.append(tile)
    for j in range(0,len(thumbs),6):
        group=thumbs[j:j+6]; sheet=Image.new('RGB',(450*3,640*2),'white')
        for k,im in enumerate(group): sheet.paste(im,((k%3)*450,(k//3)*640))
        sheet.save(folder/f'overview-{j//6+1}.png')
(root/'.qa'/'pages.json').write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps([{'doc':x['doc'],'page':x['page'],'chars':x['chars'],'first':x['first'][:45]} for x in summary],ensure_ascii=True))
