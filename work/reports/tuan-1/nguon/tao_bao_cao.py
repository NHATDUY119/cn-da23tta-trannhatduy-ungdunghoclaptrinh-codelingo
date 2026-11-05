from pathlib import Path
import json, math, textwrap
from docx import Document
from docx.shared import Cm, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
FIG = ROOT / 'so-do'
SRC = ROOT / 'nguon'
FONT = Path('C:/Windows/Fonts')
TITLE = 'Xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI'
NAME = 'Trần Nhật Duy'
GV = 'ThS. Nguyễn Hoàng Duy Thiện'
REFS = [
('Sololearn', 'Giới thiệu khóa học và môi trường thực hành', 'https://www.sololearn.com/en/'),
('Mimo', 'Giới thiệu lộ trình học và hướng dẫn bằng AI', 'https://mimo.org/'),
('W3Schools', 'Python Tutorial', 'https://www.w3schools.com/python/'),
('W3Schools', 'C Tutorial', 'https://www.w3schools.com/c/'),
('Python Software Foundation', 'The Python Tutorial phiên bản 3.12', 'https://docs.python.org/3.12/tutorial/'),
('GNU Project', 'The GNU C Reference Manual', 'https://www.gnu.org/software/gnu-c-manual/gnu-c-manual.html'),
('Google', 'Hướng dẫn kiến trúc ứng dụng Android', 'https://developer.android.com/topic/architecture'),
('Google', 'Tài liệu Jetpack Compose', 'https://developer.android.com/develop/ui/compose/documentation'),
('Google', 'Lưu dữ liệu cục bộ bằng Room', 'https://developer.android.com/training/data-storage/room'),
('Express', 'Tài liệu Express', 'https://expressjs.com/'),
('Supabase', 'Tổng quan PostgreSQL trong Supabase', 'https://supabase.com/docs/guides/database/overview'),
('Google', 'Tạo văn bản bằng Gemini API', 'https://ai.google.dev/gemini-api/docs/text-generation'),
('Object Management Group', 'Đặc tả UML 2.5.1', 'https://www.omg.org/spec/UML/2.5.1'),
]

class Book:
    def __init__(self, stem):
        self.stem=stem; self.d=Document(); self.md=[]; self.page_no=0
        s=self.d.sections[0]
        s.page_width=Cm(21); s.page_height=Cm(29.7)
        s.top_margin=Cm(2.2); s.bottom_margin=Cm(2.0); s.left_margin=Cm(3); s.right_margin=Cm(2)
        for name,size in [('Normal',13),('Title',17),('Heading 1',15),('Heading 2',13),('Heading 3',13)]:
            st=self.d.styles[name]; st.font.name='Times New Roman'; st.font.size=Pt(size); st.font.color.rgb=RGBColor(0,0,0)
            st.element.get_or_add_rPr().rFonts.set(qn('w:eastAsia'),'Times New Roman')
            st.paragraph_format.space_after=Pt(6)
            st.paragraph_format.line_spacing=1.18
        self.d.styles['Normal'].paragraph_format.widow_control=True
        for n in ['Heading 1','Heading 2','Heading 3']:
            self.d.styles[n].paragraph_format.keep_with_next=True
        for n in ['List Bullet','List Number']:
            st=self.d.styles[n]; st.font.name='Times New Roman'; st.font.size=Pt(13)
            st.paragraph_format.space_after=Pt(4); st.paragraph_format.line_spacing=1.12
        footer=s.footer.paragraphs[0]; footer.alignment=WD_ALIGN_PARAGRAPH.CENTER
        f=OxmlElement('w:fldSimple'); f.set(qn('w:instr'),'PAGE'); footer._p.append(f)
        self.d.core_properties.author=NAME; self.d.core_properties.title=TITLE
    def page(self,title=None):
        if self.page_no: self.d.add_page_break(); self.md.append('\n---\n')
        self.page_no+=1
        if title: self.h(title,1)
    def h(self,t,level=2):
        self.d.add_heading(t,level=level); self.md.append('#'*(level+1)+' '+t+'\n')
    def p(self,t,bold=False,center=False):
        p=self.d.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER if center else WD_ALIGN_PARAGRAPH.JUSTIFY
        p.add_run(t).bold=bold; self.md.append(t+'\n'); return p
    def bullets(self,items):
        for t in items: self.d.add_paragraph(t,'List Bullet'); self.md.append('- '+t)
        self.md.append('')
    def table(self,heads,rows,widths=None):
        t=self.d.add_table(rows=1,cols=len(heads)); t.style='Table Grid'; t.autofit=False
        if widths:
            for c,w in zip(t.columns,widths): c.width=Cm(w)
        for c,x in zip(t.rows[0].cells,heads): c.text=x
        trpr=t.rows[0]._tr.get_or_add_trPr(); repeat=OxmlElement('w:tblHeader'); trpr.append(repeat)
        for row in rows:
            for c,x in zip(t.add_row().cells,row): c.text=str(x)
        for ri,row in enumerate(t.rows):
            pr=row._tr.get_or_add_trPr(); pr.append(OxmlElement('w:cantSplit'))
            for ci,c in enumerate(row.cells):
                if widths: c.width=Cm(widths[ci])
                for p in c.paragraphs:
                    p.paragraph_format.space_after=Pt(4); p.paragraph_format.space_before=Pt(3); p.paragraph_format.line_spacing=1.05
                    for r in p.runs: r.font.size=Pt(11); r.bold=(ri==0)
                if ri==0:
                    sh=OxmlElement('w:shd'); sh.set(qn('w:fill'),'EDEDED'); c._tc.get_or_add_tcPr().append(sh)
        self.d.add_paragraph().paragraph_format.space_after=Pt(0)
        self.md.extend(['| '+' | '.join(heads)+' |','| '+' | '.join(['---']*len(heads))+' |'])
        self.md.extend('| '+' | '.join(str(x).replace('\n','; ') for x in row)+' |' for row in rows); self.md.append('')
    def code(self,t):
        p=self.d.add_paragraph(); p.paragraph_format.line_spacing=1; p.paragraph_format.space_after=Pt(7)
        for i,line in enumerate(t.splitlines()):
            r=p.add_run(('\n' if i else '')+line); r.font.name='Consolas'; r.font.size=Pt(10)
        p.paragraph_format.keep_together=True
        self.md.extend(['```',t,'```',''])
    def picture(self,path,caption,width=15.5):
        p=self.d.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
        r=p.add_run(); r.add_picture(str(path),width=Cm(width))
        p.paragraph_format.space_after=Pt(3)
        self.p(caption,center=True); self.md.append(f'![{caption}](../so-do/{path.name})\n')
    def field(self,instr,placeholder):
        p=self.d.add_paragraph(); r=p.add_run(); fld=OxmlElement('w:fldChar'); fld.set(qn('w:fldCharType'),'begin'); r._r.append(fld)
        r=p.add_run(); ins=OxmlElement('w:instrText'); ins.set(qn('xml:space'),'preserve'); ins.text=instr; r._r.append(ins)
        r=p.add_run(); fld=OxmlElement('w:fldChar'); fld.set(qn('w:fldCharType'),'separate'); r._r.append(fld)
        p.add_run(placeholder)
        r=p.add_run(); fld=OxmlElement('w:fldChar'); fld.set(qn('w:fldCharType'),'end'); r._r.append(fld)
    def refs(self,indices):
        for i in indices:
            a,t,u=REFS[i-1]; self.p(f'[{i}] {a}. {t}. {u}. Truy cập ngày 27/10/2026.')
    def save(self):
        self.d.save(ROOT/(self.stem+'.docx')); (SRC/(self.stem+'.md')).write_text('\n'.join(self.md),encoding='utf-8')

def cover(b,sub=None):
    b.page()
    for t in ['TRƯỜNG KỸ THUẬT VÀ CÔNG NGHỆ','KHOA CÔNG NGHỆ THÔNG TIN']:
        b.p(t,True,True)
    b.p(''); b.p('ISO 9001:2015',False,True); b.p('')
    p=b.d.add_paragraph('BÁO CÁO THỰC TẬP ĐỒ ÁN',style='Title'); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
    b.p('CHUYÊN NGÀNH',True,True); b.p('')
    b.p(TITLE.upper(),True,True)
    if sub: b.p(sub,True,True)
    b.p(''); b.p('Sinh viên: '+NAME); b.p('Lớp: DA23TTA'); b.p('MSSV: 110123008'); b.p('GVHD: '+GV)
    b.p(''); b.p(''); b.p('VĨNH LONG, NĂM 2026',True,True)

def fnt(size=26,bold=False): return ImageFont.truetype(str(FONT/('arialbd.ttf' if bold else 'arial.ttf')),size)
class Diagram:
    def __init__(self,w=1500,h=1700):
        self.im=Image.new('RGB',(w,h),'white'); self.d=ImageDraw.Draw(self.im); self.w=w; self.h=h
    def text(self,xy,t,size=25,bold=False):
        self.d.multiline_text(xy,t,font=fnt(size,bold),fill='black',anchor='mm',align='center',spacing=5)
    def arrow(self,pts,label=None):
        self.d.line(pts,fill='black',width=3)
        x,y=pts[-1]; px,py=pts[-2]; a=math.atan2(y-py,x-px)
        self.d.polygon([(x,y),(x-15*math.cos(a-.4),y-15*math.sin(a-.4)),(x-15*math.cos(a+.4),y-15*math.sin(a+.4))],fill='black')
        if label:
            x1,y1=pts[len(pts)//2-1]; x2,y2=pts[len(pts)//2]
            self.text(((x1+x2)/2+35,(y1+y2)/2-18),label,21)
    def box(self,c,t,w=650,h=95):
        x,y=c; self.d.rounded_rectangle((x-w/2,y-h/2,x+w/2,y+h/2),radius=18,outline='black',width=3); self.text(c,t)
    def diamond(self,c,t,w=300,h=120):
        x,y=c; self.d.polygon([(x,y-h/2),(x+w/2,y),(x,y+h/2),(x-w/2,y)],outline='black',fill='white',width=3); self.text(c,t,23)
    def start(self,c):
        x,y=c; self.d.ellipse((x-15,y-15,x+15,y+15),fill='black')
    def end(self,c):
        x,y=c; self.d.ellipse((x-20,y-20,x+20,y+20),outline='black',width=3); self.d.ellipse((x-12,y-12,x+12,y+12),fill='black')
    def actor(self,c,t):
        x,y=c; self.d.ellipse((x-20,y-70,x+20,y-30),outline='black',width=3)
        self.d.line([(x,y-30),(x,y+35)],fill='black',width=3); self.d.line([(x-40,y),(x+40,y)],fill='black',width=3)
        self.d.line([(x,y+35),(x-35,y+75)],fill='black',width=3); self.d.line([(x,y+35),(x+35,y+75)],fill='black',width=3)
        self.text((x,y+115),t,24)
    def save(self,name): self.im.save(FIG/(name+'.png'))

def diagrams():
    g=Diagram(1600,1580); g.d.rectangle((300,40,1270,1510),outline='black',width=3); g.text((785,85),'CodeLingo dành cho người học',30,True)
    labels=['UC01 Đăng ký và đăng nhập','UC02 Học Python và C','UC03 Thực hành trên Terminal','UC04 Hỏi AI Tutor','UC05 Ôn tập Sổ lỗi','UC06 Xem tiến độ và radar','UC07 Nhiệm vụ và phần thưởng','UC08 Boss battle','UC09 Xem bảng xếp hạng','UC10 Cập nhật giáo trình OTA']
    ys=[190+i*132 for i in range(10)]
    g.actor((130,440),'Khách'); g.actor((130,1090),'Học viên'); g.actor((1430,430),'Dịch vụ AI'); g.actor((1430,850),'Dịch vụ\nthực thi')
    for y,t in zip(ys,labels):
        g.d.ellipse((470,y-46,1150,y+46),outline='black',width=3); g.text((810,y),t,24)
    for idx in [0,1,2,3,4,5,6,7,9]: g.d.line([(172,440),(470,ys[idx])],fill='black',width=2)
    for idx in range(1,10): g.d.line([(172,1090),(470,ys[idx])],fill='black',width=2)
    g.d.line([(1150,ys[3]),(1385,430)],fill='black',width=2); g.d.line([(1150,ys[2]),(1385,850)],fill='black',width=2)
    g.save('uc-nguoi-hoc')
    (FIG/'uc-nguoi-hoc.puml').write_text('@startuml\nleft to right direction\nactor "Khách" as Guest\nactor "Học viên" as Student\nactor "Dịch vụ AI" as AI\nactor "Dịch vụ thực thi" as Run\nrectangle "CodeLingo dành cho người học" {\n'+''.join(f'usecase "{t}" as UC{i+1:02d}\n' for i,t in enumerate(labels))+'}\n'+''.join(f'Guest -- UC{i+1:02d}\n' for i in [0,1,2,3,4,5,6,7,9])+''.join(f'Student -- UC{i:02d}\n' for i in range(2,11))+'AI -- UC04\nRun -- UC03\n@enduml',encoding='utf-8')
    g=Diagram(1500,1000); g.d.rectangle((380,45,1420,950),outline='black',width=3); g.text((900,90),'CodeLingo Web Admin CMS',30,True); g.actor((160,470),'Quản trị viên')
    labs=['UC11 Đăng nhập quản trị','UC12 Xem và khóa hoặc mở khóa tài khoản','UC13 Biên soạn chương bài và câu hỏi','UC14 Sinh câu hỏi gợi ý bằng AI','UC15 Xuất bản giáo trình có phiên bản','UC16 Xem thống kê học tập']
    for i,t in enumerate(labs):
        y=210+i*130; g.d.ellipse((490,y-45,1350,y+45),outline='black',width=3); g.text((920,y),t,23); g.d.line([(200,470),(490,y)],fill='black',width=2)
    g.save('uc-quan-tri')
    (FIG/'uc-quan-tri.puml').write_text('@startuml\nleft to right direction\nactor "Quản trị viên" as Admin\nrectangle "Web Admin CMS" {\n'+''.join(f'usecase "{t}" as UC{i+11}\n' for i,t in enumerate(labs))+'}\n'+''.join(f'Admin -- UC{i}\n' for i in range(11,17))+'@enduml',encoding='utf-8')
    # Hoạt động học tập, các nhánh và điểm gộp được thể hiện tường minh.
    g=Diagram(1500,1740); x=730; g.start((x,45)); g.arrow([(x,60),(x,100)]); g.box((x,145),'Chọn Python hoặc C và chọn bài học')
    g.arrow([(x,193),(x,235)]); g.diamond((x,295),'Còn lượt thử?')
    g.arrow([(880,295),(1290,295),(1290,1590)],'[Không]'); g.box((1230,1640),'Thông báo hết lượt',w=390,h=90); g.arrow([(1230,1685),(1230,1710)]); g.end((1230,1718))
    g.arrow([(x,355),(x,400)],'[Có]'); g.box((x,448),'Hiển thị câu hỏi và nhận đáp án')
    g.arrow([(x,496),(x,540)]); g.diamond((x,600),'Đáp án đúng?')
    g.arrow([(580,600),(245,600),(245,695)],'[Sai]'); g.box((245,745),'Lưu câu sai vào Sổ lỗi\nCập nhật lượt thử',w=430,h=105)
    g.arrow([(880,600),(1040,600),(1040,695)],'[Đúng]'); g.box((1040,745),'Ghi nhận câu đúng',w=400,h=105)
    g.arrow([(245,798),(245,860),(x,860)]); g.arrow([(1040,798),(1040,860),(x,860)]); g.diamond((x,860),'',w=65,h=65)
    g.arrow([(x,893),(x,935)]); g.box((x,982),'Hiển thị giải thích hoặc hỏi AI theo nhu cầu')
    g.arrow([(x,1030),(x,1070)]); g.diamond((x,1130),'Còn câu hỏi?')
    g.arrow([(580,1130),(45,1130),(45,448),(405,448)],'[Có]')
    g.arrow([(x,1190),(x,1235)],'[Không]'); g.box((x,1283),'Tổng kết bài và ghi nhận tiến độ')
    g.arrow([(x,1331),(x,1370)]); g.diamond((x,1430),'Đã đăng nhập?')
    g.arrow([(580,1430),(260,1430),(260,1515)],'[Không]'); g.box((260,1565),'Lưu dữ liệu khách trên máy',w=460,h=90)
    g.arrow([(880,1430),(930,1430),(930,1515)],'[Có]'); g.box((930,1565),'Ghi sự kiện vào hàng đợi Room\nĐồng bộ khi có mạng',w=620,h=100)
    g.arrow([(260,1610),(260,1660),(730,1660)]); g.arrow([(930,1615),(930,1660),(730,1660)]); g.diamond((730,1660),'',w=55,h=55); g.arrow([(730,1688),(730,1710)]); g.end((730,1718)); g.save('ad-hoc-tap')
    (FIG/'ad-hoc-tap.puml').write_text('''@startuml
start
:Chọn ngôn ngữ và bài học;
if (Còn lượt thử?) then (Có)
  repeat
    :Hiển thị câu hỏi và nhận đáp án;
    if (Đáp án đúng?) then (Có)
      :Ghi nhận câu đúng;
    else (Không)
      :Lưu Sổ lỗi và cập nhật lượt thử;
    endif
    :Hiển thị giải thích hoặc hỏi AI;
  repeat while (Còn câu hỏi?) is (Có) not (Không)
  :Tổng kết và ghi nhận tiến độ;
  if (Đã đăng nhập?) then (Có)
    :Ghi sự kiện vào hàng đợi Room;
    :Đồng bộ khi có mạng;
  else (Không)
    :Lưu dữ liệu khách trên máy;
  endif
else (Không)
  :Thông báo hết lượt;
endif
stop
@enduml''',encoding='utf-8')
    # Các sơ đồ tuyến tính có nhánh lỗi rẽ sang bên phải.
    specs=[
      ('ad-terminal','Nhập ngôn ngữ mã nguồn và stdin','Dữ liệu hợp lệ?','Báo dữ liệu không hợp lệ','Backend gọi dịch vụ thực thi','Nhận kết quả hợp lệ?','Báo timeout hoặc không khả dụng','Hiển thị stdout stderr và trạng thái','Sửa mã hoặc kết thúc'),
      ('ad-ai-tutor','Chọn câu hỏi và gửi yêu cầu giải thích','Có nội dung câu hỏi?','Yêu cầu bổ sung nội dung','Backend gọi Gemini với ngữ cảnh bài tập','Dịch vụ phản hồi?','Báo lỗi cấu hình hoặc dịch vụ','Hiển thị giải thích và ví dụ','Hỏi tiếp hoặc lưu ghi chú AI'),
      ('ad-xuat-ban','Quản trị viên mở giáo trình trên CMS','Có quyền ADMIN?','Từ chối truy cập','Biên soạn và gửi giáo trình cùng revision','Hợp lệ và đúng revision?','Trả lỗi dữ liệu hoặc xung đột','Lưu transaction và tăng revision','Ứng dụng kiểm tra phiên bản qua OTA')]
    for name,a,q,e,call,q2,e2,res,last in specs:
        g=Diagram(1500,1560); x=530; g.start((x,45)); g.arrow([(x,60),(x,100)]); g.box((x,150),a,w=800)
        g.arrow([(x,198),(x,250)]); g.diamond((x,310),q,w=460)
        g.arrow([(760,310),(1240,310),(1240,430)],'[Không]'); g.box((1220,480),e,w=480,h=115); g.arrow([(1220,538),(1220,600)]); g.end((1220,620))
        g.arrow([(x,370),(x,440)],'[Có]'); g.box((x,490),call,w=800,h=110)
        g.arrow([(x,545),(x,640)]); g.diamond((x,700),q2,w=460)
        g.arrow([(760,700),(1240,700),(1240,820)],'[Không]'); g.box((1220,875),e2,w=500,h=120); g.arrow([(1220,935),(1220,995)]); g.end((1220,1015))
        g.arrow([(x,760),(x,875)],'[Có]'); g.box((x,930),res,w=850,h=110)
        g.arrow([(x,985),(x,1120)]); g.box((x,1175),last,w=850,h=110)
        g.arrow([(x,1230),(x,1390)]); g.end((x,1410)); g.save(name)
        (FIG/(name+'.puml')).write_text(f'@startuml\nstart\n:{a};\nif ({q}) then (Có)\n:{call};\nif ({q2}) then (Có)\n:{res};\n:{last};\nelse (Không)\n:{e2};\nendif\nelse (Không)\n:{e};\nendif\nstop\n@enduml',encoding='utf-8')
    g=Diagram(1500,900)
    for y,t in [(110,'View\nJetpack Compose'),(310,'ViewModel\nTrạng thái và sự kiện UI'),(510,'Repository\nDữ liệu cục bộ và dữ liệu từ REST API')]: g.box((750,y),t,w=1050,h=120)
    for y in [170,370]: g.arrow([(750,y),(750,y+80)])
    g.box((380,770),'Room và cache JSON',w=600,h=120); g.box((1110,770),'Backend Node.js\nPostgreSQL và dịch vụ ngoài',w=650,h=120)
    g.arrow([(500,570),(380,710)]); g.arrow([(1000,570),(1110,710)]); g.save('kien-truc-mvvm')

def weekly():
    b=Book('01_Bao_cao_tuan_1')
    b.page(); b.p('TRƯỜNG KỸ THUẬT VÀ CÔNG NGHỆ',True,True); b.p('KHOA CÔNG NGHỆ THÔNG TIN',True,True)
    b.d.add_paragraph('BÁO CÁO TIẾN ĐỘ TUẦN 1',style='Title')
    b.p('Thực tập đồ án chuyên ngành',True,True); b.p('Thời gian theo đề cương: 19/10/2026 – 25/10/2026',center=True)
    b.p('Đề tài: '+TITLE,True); b.p('Sinh viên: Trần Nhật Duy | MSSV: 110123008 | Lớp: DA23TTA'); b.p('Giảng viên hướng dẫn: '+GV)
    b.h('1. Mục tiêu tuần 1')
    b.p('Hoàn thành bộ tài liệu khảo sát, học liệu và phân tích yêu cầu làm cơ sở thiết kế CodeLingo; có bản thảo phần đầu, Chương 1 và Chương 2 của báo cáo đồ án.')
    b.h('2. Nội dung và sản phẩm bàn giao')
    b.table(['Công việc','Sản phẩm','Vị trí'],[
      ('Khảo sát nền tảng học lập trình','Bảng so sánh Sololearn, Mimo và W3Schools; rút ra yêu cầu cho CodeLingo','SP01, mục 1'),
      ('Biên soạn kiến thức Python và C','6 chủ đề cho mỗi ngôn ngữ; ví dụ, bài tập, đáp án và lỗi thường gặp','SP02, mục 2'),
      ('Phân tích yêu cầu hệ thống','14 yêu cầu chức năng, 8 yêu cầu phi chức năng và tiêu chí nghiệm thu','SP03, mục 3'),
      ('Mô hình hóa luồng sử dụng','2 sơ đồ use case; 4 sơ đồ hoạt động; mô tả use case trọng tâm','SP04, mục 4'),
      ('Soạn bản thảo báo cáo','Phần đầu; Chương 1–2; khung Chương 3–5 và phụ lục','SP05, bản thảo riêng')],[4,7.5,4.5])
    b.p('Bộ sản phẩm được đóng gói trong tài liệu 02_San_pham_tuan_1 và bản thảo 03_Ban_thao_bao_cao_do_an. Các sơ đồ có kèm ảnh PNG và nguồn PlantUML.')
    b.page('3. Kết quả của đợt báo cáo')
    b.bullets([
      'Xác định người dùng chính: người mới học Python/C; phân biệt chế độ khách, học viên đăng nhập và quản trị viên.',
      'Chốt luồng học: đọc lý thuyết, trả lời câu hỏi, xem giải thích, ôn lại câu sai và thực hành trên Terminal.',
      'Xác định các nhóm chức năng hỗ trợ: AI Tutor, tiến độ, radar kỹ năng, nhiệm vụ, phần thưởng, Boss battle và OTA giáo trình.',
      'Chọn kiến trúc MVVM cho Android; Kotlin, Jetpack Compose và Room; backend Node.js/Express; PostgreSQL, định hướng triển khai trên Supabase.',
      'Xác định AI Tutor và chạy mã là chức năng cần mạng; dữ liệu khách lưu cục bộ; tiến độ tài khoản dùng hàng đợi sự kiện để đồng bộ.'
    ])
    b.h('4. Phạm vi đánh giá và điểm cần hoàn thiện')
    b.bullets([
      'Khảo sát thực hiện qua tài liệu công khai. Chưa có số liệu khảo sát người dùng hoặc đo hiệu quả học tập.',
      'Các đầu ra tuần 1 là tài liệu phân tích và bản thảo. Việc có thành phần tương ứng trong mã nguồn không đồng nghĩa với nghiệm thu sản phẩm.',
      'Đề cương chọn Android 8.0 trở lên; cấu hình hiện tại dùng minSdk 24. Cần thống nhất cấu hình và phạm vi kiểm thử ở giai đoạn triển khai.',
      'Terminal chạy mã độc lập đã có luồng gọi API. Dạng câu hỏi CODE_RUN có cấu trúc ở backend; model Question phía Android hiện mới thể hiện trắc nghiệm và điền đáp án. Cần kiểm chứng tích hợp trước khi báo cáo hoàn thành dạng bài này.',
      'Biểu đồ radar được tính bằng quy tắc trong ứng dụng; chưa có đánh giá độ chính xác như một thang đo năng lực chuẩn hóa.'
    ])
    b.h('5. Khó khăn và hướng xử lý')
    b.table(['Vấn đề','Hướng xử lý'],[
      ('Học liệu phải phù hợp màn hình nhỏ','Chia mỗi bài thành lý thuyết ngắn, ví dụ chạy được và câu hỏi kiểm tra.'),
      ('AI và dịch vụ thực thi phụ thuộc bên ngoài','Đặc tả trạng thái chờ, timeout, lỗi cấu hình và thao tác thử lại.'),
      ('Dữ liệu cục bộ và Cloud cần nhất quán','Tách dữ liệu theo tài khoản; mô tả hàng đợi đồng bộ và chống ghi nhận lặp.')],[6,10])
    b.page('6. Kế hoạch đợt báo cáo tiếp theo')
    b.p('Theo đề cương, tuần báo cáo 2 diễn ra từ ngày 09/11/2026 đến ngày 15/11/2026.')
    b.table(['Nội dung cần làm','Đầu ra cần có'],[
      ('Thiết kế ERD và mô tả dữ liệu','ERD; danh mục bảng; khóa chính, khóa ngoại và ràng buộc.'),
      ('Chuẩn bị PostgreSQL trên Supabase','Cơ sở dữ liệu thử nghiệm; cấu hình kết nối; biên bản kiểm tra kết nối.'),
      ('Thiết kế dữ liệu Android','Các Entity, DAO, quy tắc cache và hàng đợi đồng bộ.'),
      ('Thiết kế giao diện chính','Bộ mẫu màn hình và luồng điều hướng; cập nhật theo phản hồi GVHD.'),
      ('Soạn prompt AI Tutor','Mẫu giải thích kiến thức, phân tích lỗi và gợi ý theo ngữ cảnh.'),
      ('Viết Chương 3','Bản thảo phân tích, thiết kế và kế hoạch cài đặt.')],[7,9])
    b.h('7. Nội dung đề nghị giảng viên góp ý')
    b.bullets(['Phạm vi kiến thức Python/C và thứ tự các bài học cơ bản.','Danh mục yêu cầu, các luồng use case và tiêu chí nghiệm thu.','Bố cục Chương 1–2 và mức độ chi tiết của các sơ đồ.'])
    b.p('Vĩnh Long, ngày 27 tháng 10 năm 2026',center=True)
    b.table(['Giảng viên hướng dẫn','Sinh viên thực hiện'],[('(Nhận xét, ký và ghi rõ họ tên)','(Ký và ghi rõ họ tên)'),('\n\n\nNguyễn Hoàng Duy Thiện','\n\n\nTrần Nhật Duy')],[8,8])
    b.save()

TOPICS=[
('Cú pháp và xuất dữ liệu','Viết được chương trình đầu tiên; nhận biết lệnh in và cấu trúc chương trình.',
 'Python dùng print() để in dữ liệu; chuỗi được đặt trong dấu nháy. Dấu # bắt đầu chú thích.',
 'print("CodeLingo")',
 'C dùng printf() khai báo trong stdio.h. Ví dụ dùng main trong môi trường thực thi thông thường và return 0 để kết thúc thành công.',
 '#include <stdio.h>\nint main(void) {\n    printf("CodeLingo\\n");\n    return 0;\n}',
 'CodeLingo','Đổi chuỗi xuất ra thành Xin chao.','Xin chao','Quên đóng ngoặc hoặc dấu nháy; thiếu dấu chấm phẩy trong C.'),
('Biến kiểu dữ liệu và nhập dữ liệu','Đọc một số nguyên và dùng giá trị đó trong biểu thức.',
 'input() trả về chuỗi; int() chuyển chuỗi biểu diễn số nguyên thành giá trị int. Tên biến phân biệt chữ hoa và chữ thường.',
 'n = int(input())\nprint(n + 1)',
 'Khai báo int trước khi dùng biến. scanf("%d", &n) ghi giá trị vào biến n; cần kiểm tra số giá trị đọc được.',
 '#include <stdio.h>\nint main(void) {\n    int n;\n    if (scanf("%d", &n) != 1) return 1;\n    printf("%d\\n", n + 1);\n    return 0;\n}',
 'Với stdin = 4, stdout = 5.','Đọc số nguyên n trong [−100, 100], in gấp đôi n.','n = 0 → 0; n = 4 → 8; n = −3 → −6.','Cộng chuỗi khi chưa ép kiểu ở Python; thiếu & trước biến int trong scanf.'),
('Toán tử và biểu thức','Tính được thương nguyên, số dư và so sánh hai số nguyên.',
 'Python có / cho phép chia thực, // cho chia lấy sàn và % cho số dư. Với các toán hạng không âm, // cho phần nguyên của phép chia.',
 'a, b = 7, 2\nprint(a // b, a % b)',
 'Phép chia giữa hai int trong C cho thương cắt về 0; % cho số dư. Ví dụ dùng số dương để so sánh với Python.',
 '#include <stdio.h>\nint main(void) {\n    int a = 7, b = 2;\n    printf("%d %d\\n", a / b, a % b);\n    return 0;\n}',
 '3 1','Tính thương nguyên và số dư của 10 chia 3.','3 1. Với 0 chia 3: 0 0.','Nhầm = với ==; chia cho 0; coi quy tắc chia số âm của hai ngôn ngữ là giống nhau.'),
('Cấu trúc rẽ nhánh','Kiểm tra điều kiện và chọn một nhánh xử lý.',
 'Dùng if, elif, else; dấu hai chấm mở đầu khối lệnh. Thụt lề xác định các câu lệnh thuộc một nhánh.',
 'n = int(input())\nif n % 2 == 0:\n    print("CHAN")\nelse:\n    print("LE")',
 'C dùng if và else; khối lệnh nằm trong ngoặc nhọn. Biểu thức n % 2 == 0 kiểm tra số nguyên chẵn.',
 '#include <stdio.h>\nint main(void) {\n    int n;\n    if (scanf("%d", &n) != 1) return 1;\n    if (n % 2 == 0) printf("CHAN\\n");\n    else printf("LE\\n");\n    return 0;\n}',
 'Với stdin = 6, stdout = CHAN.','Phân loại số nguyên chẵn hoặc lẻ.','0 → CHAN; 7 → LE; −4 → CHAN.','Sai thụt lề trong Python; đặt dấu ; ngay sau if trong C.'),
('Vòng lặp','Dùng vòng lặp để cộng các số từ 1 đến n.',
 'for duyệt dãy giá trị. range(1, n + 1) sinh các số từ 1 đến n; cận cuối không được lấy.',
 'n = int(input())\ns = 0\nfor i in range(1, n + 1):\n    s += i\nprint(s)',
 'for gồm khởi tạo, điều kiện và cập nhật. Ví dụ dùng n trong [0, 100] để kết quả nằm trong miền giá trị int thông dụng.',
 '#include <stdio.h>\nint main(void) {\n    int n, s = 0;\n    if (scanf("%d", &n) != 1) return 1;\n    for (int i = 1; i <= n; i++) s += i;\n    printf("%d\\n", s);\n    return 0;\n}',
 'Với stdin = 5, stdout = 15.','Tính tổng từ 1 đến n với 0 ≤ n ≤ 100.','0 → 0; 1 → 1; 5 → 15; 100 → 5050.','Nhầm cận cuối; quên cập nhật biến điều khiển trong while; chưa khởi tạo tổng.'),
('Hàm và tái sử dụng mã','Khai báo, gọi hàm có tham số và nhận giá trị trả về.',
 'def khai báo hàm; return trả kết quả. Biến tham số là tên nhận dữ liệu khi gọi hàm.',
 'def tong(a, b):\n    return a + b\n\nprint(tong(3, 4))',
 'Hàm C khai báo kiểu trả về và kiểu từng tham số. Ví dụ định nghĩa tong trước main để dùng trực tiếp.',
 '#include <stdio.h>\nint tong(int a, int b) { return a + b; }\nint main(void) {\n    printf("%d\\n", tong(3, 4));\n    return 0;\n}',
 '7','Viết hàm bình phương một số nguyên trong [−100, 100].','0 → 0; 5 → 25; −3 → 9. Đáp án: trả về n * n.','Quên return; gọi sai số đối số; nhầm biến cục bộ với biến ngoài hàm.')]

FR=[
('FR01','Tài khoản và chế độ khách','Đăng ký, đăng nhập; khách học bằng dữ liệu riêng trên máy.','Đăng ký hợp lệ tạo tài khoản; đăng nhập sai báo lỗi; khách không ghi tiến độ Cloud.'),
('FR02','Lộ trình và cẩm nang','Chọn Python/C; xem chương, bài và nội dung lý thuyết.','Đổi ngôn ngữ hiển thị đúng giáo trình; mở được cẩm nang của chương.'),
('FR03','Bài tập và tổng kết','Trắc nghiệm, điền đáp án; phản hồi đúng/sai và kết quả bài.','Mỗi câu có đáp án và giải thích; tổng kết ghi nhận số câu đúng.'),
('FR04','Terminal chạy mã','Gửi Python/C và stdin; hiển thị stdout, stderr và trạng thái.','Ca mẫu có kết quả mong đợi; mã lỗi và timeout không hiển thị là chạy thành công.'),
('FR05','AI Tutor và ghi chú','Giải thích câu hỏi, mã, đáp án; hỏi tiếp và lưu ghi chú.','Yêu cầu có ngữ cảnh; lưu và đọc lại ghi chú; lỗi dịch vụ có thông báo.'),
('FR06','Sổ lỗi','Lưu câu trả lời sai; cho phép làm lại.','Câu sai xuất hiện trong đúng tài khoản; làm đúng cập nhật trạng thái tương ứng.'),
('FR07','Tiến độ và radar','Xem bài đã học và biểu đồ tổng hợp theo quy tắc.','Thay đổi dữ liệu học cập nhật phần hiển thị; chỉ số có giới hạn miền giá trị.'),
('FR08','Gamification','XP, lượt thử, streak, nhiệm vụ và Shop.','Điểm và phần thưởng theo quy tắc; nhận thưởng lặp không làm tăng số dư hai lần.'),
('FR09','Boss battle','Thử thách câu hỏi theo chặng và tổng kết trận.','Chọn Boss, trả lời câu hỏi; kết thúc khi đạt điều kiện thắng hoặc thua.'),
('FR10','Bảng xếp hạng','Xem danh sách xếp hạng từ máy chủ.','Hiển thị thứ tự và điểm theo phản hồi API; báo lỗi khi không tải được.'),
('FR11','Đồng bộ tiến độ','Hàng đợi sự kiện cho tài khoản; lấy trạng thái máy chủ xác nhận.','Gửi lại cùng sự kiện không cộng lặp; tài khoản khác không thấy dữ liệu riêng.'),
('FR12','OTA giáo trình','Kiểm tra revision; tải giáo trình và giữ dữ liệu dự phòng.','Bản hợp lệ mới thay cache; lỗi tải vẫn đọc được cache hoặc assets.'),
('FR13','Quản trị tài khoản','ADMIN xem người dùng; khóa/mở khóa và xem thống kê.','Học viên bị từ chối truy cập; thay đổi trạng thái đúng người dùng được chọn.'),
('FR14','Quản trị học liệu','Biên soạn chương/bài/câu hỏi; gợi ý AI; xuất bản theo revision.','Dữ liệu sai bị từ chối; revision xung đột không ghi đè; xuất bản thành công tăng phiên bản.')]
NFR=[
('NFR01','Tương thích','Phạm vi nghiệm thu Android 8.0 trở lên; kiểm tra cài đặt và luồng học trên cấu hình đại diện.'),
('NFR02','Phân quyền và bí mật','API quản trị kiểm tra JWT và ADMIN; mật khẩu băm; Gemini key chỉ đặt trên backend.'),
('NFR03','Dữ liệu theo tài khoản','Cache tiến độ, Sổ lỗi và hàng đợi gắn userId; chuyển tài khoản không trộn dữ liệu.'),
('NFR04','Toàn vẹn giao dịch','Máy chủ xác nhận điểm và phần thưởng; định danh sự kiện chống xử lý lặp.'),
('NFR05','Lỗi dịch vụ chạy mã','Kiểm tra ngôn ngữ và đầu vào; thời gian chờ backend 10 giây; hiển thị TIMEOUT/UNAVAILABLE.'),
('NFR06','Khả năng dùng khi mất mạng','Đọc giáo trình từ cache hoặc assets; lưu hàng đợi cục bộ. AI, chạy mã và xếp hạng cần mạng.'),
('NFR07','Giao diện','Tiếng Việt rõ ràng; code dễ đọc; có trạng thái tải, rỗng, thành công và lỗi ở các luồng chính.'),
('NFR08','Bảo trì và kiểm thử','View → ViewModel → Repository; tách truy cập dữ liệu khỏi UI; lưu ca kiểm thử cho luồng quan trọng.')]

def products():
    b=Book('02_San_pham_tuan_1'); b.page('BỘ SẢN PHẨM TUẦN 1')
    b.p('Đề tài: '+TITLE,True); b.p('Sinh viên: Trần Nhật Duy | MSSV: 110123008 | Lớp: DA23TTA'); b.p('GVHD: '+GV)
    b.p('Kỳ báo cáo: 19/10/2026 – 25/10/2026. Ngày biên soạn và rà soát tài liệu: 27/10/2026.')
    b.table(['Mã','Sản phẩm','Nội dung'],[('SP01','Khảo sát nền tảng','3 nền tảng; tiêu chí, ưu điểm, giới hạn và hướng áp dụng.'),('SP02','Bộ học liệu cơ bản','6 chủ đề × 2 ngôn ngữ; 12 ví dụ; bài tập và đáp án.'),('SP03','Đặc tả yêu cầu','Tác nhân; 14 yêu cầu chức năng; 8 yêu cầu phi chức năng.'),('SP04','Bộ sơ đồ UML','2 use case; 4 hoạt động; mô tả use case trọng tâm.'),('SP05','Bản thảo cuốn báo cáo','Phần đầu; Chương 1–2; khung Chương 3–5, lưu tại tài liệu riêng.')],[1.5,5,9.5])
    b.h('1. SP01 Khảo sát nền tảng học lập trình')
    b.h('1.1. Phương pháp và tiêu chí',3)
    b.p('Khảo sát tài liệu công khai của nhà cung cấp [1]–[4], truy cập ngày 27/10/2026. Đánh giá gồm: phạm vi Python/C, cách chia bài, bài tập và chạy mã, hỗ trợ khi sai, khả năng áp dụng vào CodeLingo. Các nhận xét dưới đây là phân tích tài liệu; không phải kết quả dùng thử toàn bộ ứng dụng hoặc khảo sát người học.')
    b.bullets(['Ghi nhận chức năng được mô tả rõ trên trang chính thức.','Phân biệt giới hạn thông tin công bố với hạn chế đã được kiểm chứng.','Rút ra yêu cầu phù hợp quy mô đồ án; không sao chép nội dung khóa học.'])
    b.page('1.2. Bảng tổng hợp khảo sát')
    b.table(['Nền tảng','Điểm tham khảo','Giới hạn và nhận xét','Áp dụng'],[
      ('Sololearn [1]','Có khóa nhập môn Python/C; bài học ngắn, câu hỏi trong bài và mục Code Compiler.','Nguồn công khai mô tả nhiều khóa; chưa đủ căn cứ đánh giá chất lượng phản hồi cho từng lỗi của người học.','Chia bài ngắn; kết hợp câu hỏi và Terminal.'),
      ('Mimo [2]','Có lộ trình Python, bài học tương tác, bài tập, dự án và hướng dẫn bằng AI.','Danh mục được xem có Python; chưa xác nhận khóa C từ nguồn đã đọc. Chưa đo độ chính xác hướng dẫn AI.','Gợi ý ngắn theo ngữ cảnh; tăng dần mức thực hành.'),
      ('W3Schools [3][4]','Có mục học Python/C theo chủ đề, ví dụ và bài tập; có công cụ thử mã trên trang học.','Dữ liệu khảo sát chủ yếu là cấu trúc tài liệu web; chưa đánh giá đầy đủ trải nghiệm trên ứng dụng di động.','Cẩm nang tra cứu theo chương; ví dụ và đầu ra rõ ràng.')],[2.4,4.6,5.2,3.8])
    b.h('1.3. Kết luận khảo sát')
    b.bullets(['CodeLingo tập trung Python và C ở mức cơ bản, trình bày bằng tiếng Việt.','Mỗi bài cần gắn lý thuyết, ví dụ và câu hỏi kiểm tra.','Sổ lỗi giúp người học tìm lại câu sai; AI Tutor bổ sung giải thích theo bài tập.','Terminal cần tách stdout, stderr và trạng thái; mất mạng phải có thông báo.','Gamification được dùng để ghi nhận hoạt động; hiệu quả tạo động lực cần được đánh giá bằng dữ liệu ở giai đoạn sau.'])
    b.h('2. SP02 Bộ nội dung kiến thức cơ bản')
    b.p('Bộ học liệu gồm 6 chủ đề cho mỗi ngôn ngữ. Đây là nội dung biên soạn để rà soát và đưa vào giáo trình, chưa phải bằng chứng đã nhập toàn bộ vào ứng dụng. Cấu trúc bám theo chương, bài và câu hỏi hiện có; tham khảo [5][6].')
    for i,t in enumerate(TOPICS,1):
        title,obj,py,pycode,c,ccode,out,ex,ans,err=t
        b.page(f'2.{i}. Chủ đề {i} {title}')
        b.p('Mã học liệu: PY'+str(i).zfill(2)+' và C'+str(i).zfill(2)+'. Mục tiêu: '+obj)
        b.h('Python',3); b.p(py); b.code(pycode)
        b.h('C',3); b.p(c); b.code(ccode)
        b.p('Kết quả ví dụ: '+out)
        b.p('Bài tập áp dụng cho cả hai ngôn ngữ: '+ex)
        b.p('Đáp án hoặc ca kiểm tra: '+ans)
        b.p('Lỗi thường gặp: '+err)
    b.page('2.7. Quy tắc tổ chức và rà soát học liệu')
    b.bullets(['Mỗi bài có ID ổn định, tên, mô tả, thời lượng ước tính và danh sách câu hỏi.','Câu trắc nghiệm có các lựa chọn, chỉ số đáp án từ 0 và giải thích.','Câu điền đáp án dùng correctAnswerIdx = −1; đáp án chuẩn nằm ở options[0].','Ví dụ Terminal có ngôn ngữ, code, stdin và đầu ra mong đợi; bài có stdin phải nói rõ miền đầu vào.','Trước xuất bản cần chạy ví dụ trên dịch vụ thực thi được cấu hình và rà lại lỗi chính tả, cú pháp, đáp án.'])
    b.h('Mẫu câu hỏi theo model Android',3)
    b.code(json.dumps({'id':'t1_py_q01','questionText':'Đoạn mã sau in ra giá trị nào?','codeSnippet':'print(7 // 2)','options':['3','3.5','4','2'],'correctAnswerIdx':0,'explanation':'Hai toán hạng không âm; phép // lấy phần nguyên: 7 // 2 = 3.'},ensure_ascii=False,indent=2))
    b.p('Lưu ý tích hợp: backend có cấu trúc CODE_RUN và testCases, nhưng model Question phía Android hiện chỉ có các trường nêu trên. Bộ học liệu tuần 1 dùng trắc nghiệm, điền đáp án và bài thực hành Terminal độc lập; tích hợp chấm CODE_RUN cần kiểm chứng riêng.')
    b.h('Đối chiếu với giáo trình trong dự án',3)
    b.p('Assets Android có các chương cú pháp, biến/nhập xuất, điều khiển luồng, vòng lặp và hàm. Bộ tuần 1 chỉ chọn phần cơ bản theo đề cương; các chương OOP, file, con trỏ hoặc struct trong dữ liệu hiện có chưa nằm trong bộ học liệu này.')
    b.page('3. SP03 Đặc tả yêu cầu hệ thống')
    b.h('3.1. Mục đích và ranh giới')
    b.p('CodeLingo gồm ứng dụng Android, REST API, PostgreSQL và Web Admin CMS. Hai dịch vụ bên ngoài hỗ trợ tạo giải thích AI và thực thi Python/C. Tài liệu này mô tả yêu cầu và tiêu chí nghiệm thu; trạng thái triển khai được đối chiếu riêng trong phụ lục.')
    b.table(['Tác nhân','Quyền và phạm vi'],[('Khách','Học và lưu dữ liệu trên máy; dùng các công cụ trực tuyến khi có mạng. Không đồng bộ tiến độ vào Cloud.'),('Học viên','Đăng nhập; học và đồng bộ dữ liệu tài khoản; xem bảng xếp hạng.'),('Quản trị viên','Đăng nhập CMS; quản lý tài khoản, học liệu, xuất bản và xem thống kê.'),('Dịch vụ AI','Nhận ngữ cảnh qua backend và trả nội dung giải thích hoặc gợi ý câu hỏi.'),('Dịch vụ thực thi','Nhận ngôn ngữ, code, stdin và trả kết quả chạy.')],[4,12])
    b.h('3.2. Điều kiện chung')
    b.bullets(['Các API ghi dữ liệu tài khoản phải xác thực người gửi; API quản trị yêu cầu ADMIN.','Nội dung lý thuyết và câu hỏi có thể đọc từ cache hoặc assets; dịch vụ trực tuyến yêu cầu kết nối.','PostgreSQL là cơ sở dữ liệu máy chủ; Supabase là phương án triển khai theo đề cương.','Phạm vi kiến thức tuần 1: cú pháp, biến/kiểu dữ liệu, nhập xuất, toán tử, rẽ nhánh, vòng lặp và hàm.'])
    for start,end in [(0,7),(7,14)]:
        b.page(f'3.3. Yêu cầu chức năng FR{start+1:02d} đến FR{end:02d}')
        b.table(['Mã và nhóm','Yêu cầu','Tiêu chí nghiệm thu'],[(i+'\n'+t,r,a) for i,t,r,a in FR[start:end]],[3.4,5.4,7.2])
    b.page('3.4. Yêu cầu phi chức năng')
    b.table(['Mã','Nhóm','Yêu cầu và cách kiểm tra'],NFR,[1.8,3.6,10.6])
    b.p('Các tiêu chí trên là mục tiêu kiểm tra của dự án, chưa phải kết quả đã đo. Riêng giới hạn chạy mã đối chiếu compilerService.js: code tối đa 50.000 ký tự, stdin tối đa 10.000 ký tự; thời gian chờ gọi dịch vụ 10 giây.')
    b.h('3.5. Quy tắc nghiệp vụ')
    b.bullets(['Mỗi tài khoản sở hữu tiến độ và Sổ lỗi riêng; dữ liệu khách giữ cục bộ.','Kết quả trả lời và tổng kết gắn bài học, câu hỏi và revision giáo trình.','Máy chủ xác nhận các giao dịch tiến độ và phần thưởng; gửi lại sự kiện không được cộng thưởng lặp.','Xuất bản giáo trình phải qua kiểm tra cấu trúc và expectedRevision; xung đột được trả về để biên tập lại.','Radar tổng hợp dữ liệu theo quy tắc của ứng dụng; dùng để tham khảo tiến độ học.'])
    b.page('3.6. Các use case trọng tâm')
    cases=[
      ('UC02 Học Python và C','Khách hoặc học viên; có giáo trình và còn lượt thử.','Chọn ngôn ngữ → mở bài → trả lời → xem giải thích → tiếp tục → tổng kết.','Câu sai vào Sổ lỗi; khách lưu trên máy, học viên ghi hàng đợi đồng bộ. Hết lượt lúc bắt đầu: hiển thị thông báo.'),
      ('UC03 Thực hành Terminal','Khách hoặc học viên; có mạng và backend hoạt động.','Nhập Python/C, code và stdin → chạy → backend kiểm tra → gọi dịch vụ → xem stdout/stderr.','Code rỗng hoặc quá giới hạn bị từ chối. Timeout, lỗi dịch vụ hoặc mã lỗi có trạng thái riêng.'),
      ('UC04 Hỏi AI Tutor','Khách hoặc học viên; có câu hỏi và ngữ cảnh bài tập.','Gửi yêu cầu → backend lập prompt → gọi Gemini → hiển thị giải thích → hỏi tiếp hoặc lưu ghi chú.','Thiếu câu hỏi: báo dữ liệu sai. Thiếu cấu hình hoặc không có phản hồi: báo lỗi và cho thử lại.'),
      ('UC15 Xuất bản giáo trình','Quản trị viên đăng nhập; đang biên soạn một revision.','Sửa chương/bài/câu hỏi → gửi cùng expectedRevision → kiểm tra → lưu transaction → tăng revision.','Không phải ADMIN: từ chối. Dữ liệu sai: trả lỗi. Revision xung đột: không ghi đè; tải lại dữ liệu.')]
    for t,pre,flow,post in cases:
        b.h(t,3); b.p('Tác nhân và điều kiện: '+pre); b.p('Luồng chính: '+flow); b.p('Kết quả và ngoại lệ: '+post)
    b.page('4. SP04 Sơ đồ use case người học')
    b.picture(FIG/'uc-nguoi-hoc.png','Hình SP04.1 Sơ đồ use case người học',14.8)
    b.p('Đường nối biểu diễn tác nhân tham gia use case. Khách và học viên có phạm vi lưu dữ liệu khác nhau. AI Tutor và Terminal cần mạng; các công cụ này không yêu cầu tiến độ khách được ghi vào Cloud.')
    b.page('4.1. Sơ đồ use case quản trị')
    b.picture(FIG/'uc-quan-tri.png','Hình SP04.2 Sơ đồ use case quản trị',15.5)
    b.p('Quản trị viên phải có quyền ADMIN ở backend. Chức năng sinh câu hỏi bằng AI cung cấp bản gợi ý; quản trị viên cần kiểm tra nội dung và đáp án trước khi xuất bản.')
    b.table(['Use case','Yêu cầu liên quan'],[('UC01–UC02','FR01–FR03'),('UC03–UC05','FR04–FR06'),('UC06–UC09','FR07–FR10'),('UC10','FR12'),('UC11–UC12 và UC16','FR01, FR13'),('UC13–UC15','FR14')],[7,9])
    for title,file,caption,note in [
      ('4.2. Hoạt động học và làm bài','ad-hoc-tap','Hình SP04.3 Luồng học và làm bài','Luồng thể hiện bài tập trắc nghiệm hoặc điền đáp án. Với tài khoản đăng nhập, kết quả cục bộ cần được máy chủ xác nhận qua đồng bộ; không coi trạng thái tạm trên máy là số dư đã xác nhận.'),
      ('4.3. Hoạt động thực thi mã nguồn','ad-terminal','Hình SP04.4 Luồng chạy mã trên Terminal','Kết quả hợp lệ có thể chứa lỗi biên dịch hoặc lỗi chạy; UI cần hiển thị đúng trạng thái. Sơ đồ kết thúc ở một lượt chạy; người học có thể sửa và chạy lại.'),
      ('4.4. Hoạt động hỏi AI Tutor','ad-ai-tutor','Hình SP04.5 Luồng giải thích bằng AI','Backend gửi ngữ cảnh câu hỏi, code và đáp án; API key giữ phía máy chủ. Nội dung AI là hỗ trợ tham khảo, cần đối chiếu với lý thuyết và kết quả chạy.'),
      ('4.5. Hoạt động xuất bản và OTA','ad-xuat-ban','Hình SP04.6 Luồng xuất bản giáo trình','Xuất bản thành công tạo revision mới. Ứng dụng tải nội dung khi kiểm tra cập nhật; việc xuất bản không đồng nghĩa mọi thiết bị nhận ngay bản mới.')]:
        b.page(title); b.picture(FIG/(file+'.png'),caption,14.7); b.p(note)
    b.page('5. Đối chiếu yêu cầu với mã nguồn')
    b.table(['Nhóm','Thành phần đối chiếu','Kết luận rà soát'],[
      ('Tài khoản','AuthViewModel; AuthRepository; authRoutes.js','Có thành phần Android/backend cho xác thực và chế độ khách.'),
      ('Bài học và cẩm nang','LessonViewModel; ChapterTheoryData; assets/lessons','Có dữ liệu chương/bài/câu hỏi; có lý thuyết và ví dụ.'),
      ('Terminal và AI','LearningToolsViewModel; ApiService; compilerService; aiRoutes','Có luồng gọi API. Hoạt động trực tuyến phụ thuộc cấu hình và dịch vụ ngoài.'),
      ('Sổ lỗi và đồng bộ','MistakeReviewViewModel; ProgressSyncRepository; progressService','Có hàng đợi sự kiện và cơ chế máy chủ xác nhận.'),
      ('Radar và Boss','AppViewModel.getUserCompetency; BossBattleViewModel','Có quy tắc tính chỉ số và luồng trận đấu; chưa đánh giá hiệu quả học tập.'),
      ('Quản trị và OTA','public/app.js; curriculumRoutes; curriculumService; CurriculumRepository','Có biên soạn/xuất bản theo revision; cache và assets dự phòng.'),
      ('CODE_RUN trong bài','Models.kt; curriculumService; progressService','Backend có cấu trúc; model Android chưa có testCases/questionType. Cần kiểm chứng tích hợp.')],[2.6,6.3,7.1])
    b.p('Đối chiếu ở mức đọc mã nguồn ngày 27/10/2026, không thay thế kiểm thử tích hợp, đo hiệu năng hoặc kiểm thử trên thiết bị. Danh mục này không xác nhận các thành phần được hoàn thành trong riêng tuần 1.')
    b.h('6. SP05 Bản thảo báo cáo')
    b.p('Tài liệu 03_Ban_thao_bao_cao_do_an có hai trang bìa, phần đầu, tóm tắt, Chương 1 và Chương 2. Chương 3–5 bố trí các mục để cập nhật theo quá trình thực hiện; kết quả kiểm thử, APK, slide và poster thuộc các đợt sau.')
    b.page('TÀI LIỆU THAM KHẢO')
    b.refs([1,2,3,4,5,6,7,13])
    b.p('Nguồn nội bộ: đề cương chi tiết do sinh viên cung cấp; README.md; app/src/main/assets/lessons; app/src/main/java/com/example/data/Models.kt; các ViewModel, Repository và route/service được nêu trong mục 5.')
    b.save()

def manuscript():
    b=Book('03_Ban_thao_bao_cao_do_an'); cover(b); cover(b)
    b.page('LỜI CAM ĐOAN')
    b.p('Tôi tên Trần Nhật Duy, MSSV 110123008, sinh viên lớp DA23TTA. Tôi cam đoan nội dung báo cáo đề tài “'+TITLE+'” được trình bày trung thực trong phạm vi công việc đã thực hiện.')
    b.p('Các tài liệu tham khảo được ghi nguồn. Những nội dung chưa triển khai hoặc chưa kiểm chứng được trình bày là kế hoạch và yêu cầu, không được xem là kết quả hoàn thành.')
    b.p('Tôi chịu trách nhiệm về tính chính xác của nội dung báo cáo và việc sử dụng tài liệu tham khảo theo quy định của nhà trường.')
    b.p('Vĩnh Long, ngày ...... tháng ...... năm 2026',center=True); b.p('Sinh viên thực hiện',True,True); b.p(''); b.p(''); b.p(NAME,True,True)
    b.page('LỜI CẢM ƠN')
    b.p('Tôi xin cảm ơn quý thầy cô Khoa Công nghệ thông tin, Trường Kỹ thuật và Công nghệ đã giảng dạy các kiến thức nền tảng để tôi thực hiện đồ án chuyên ngành.')
    b.p('Tôi xin cảm ơn ThS. Nguyễn Hoàng Duy Thiện, giảng viên hướng dẫn đề tài. Tôi mong nhận được ý kiến góp ý của thầy và quý thầy cô để hoàn thiện nội dung báo cáo và ứng dụng CodeLingo.')
    b.p('Sinh viên thực hiện',True,True); b.p(NAME,True,True)
    for t,sign in [('NHẬN XÉT CỦA GIẢNG VIÊN HƯỚNG DẪN','Giảng viên hướng dẫn'),('NHẬN XÉT CỦA GIẢNG VIÊN CHẤM ĐỒ ÁN','Giảng viên chấm')]:
        b.page(t)
        for _ in range(14): b.p('........................................................................................................')
        b.p(sign,True,True); b.p('(Ký và ghi rõ họ tên)',False,True)
    b.page('MỤC LỤC'); b.field('TOC \\o "1-2" \\h \\z \\u','Mục lục được cập nhật khi mở tài liệu trong Word.')
    b.page('DANH MỤC CHỮ VIẾT TẮT')
    b.table(['Thuật ngữ','Tên đầy đủ','Ý nghĩa trong đề tài'],[
      ('AI','Artificial Intelligence','Trí tuệ nhân tạo hỗ trợ giải thích bài học và lỗi lập trình.'),('API','Application Programming Interface','Giao diện trao đổi dữ liệu giữa ứng dụng và backend.'),('APK','Android Package','Gói cài đặt ứng dụng Android.'),('CMS','Content Management System','Trang quản trị học liệu.'),('ERD','Entity Relationship Diagram','Sơ đồ mô tả thực thể và quan hệ dữ liệu.'),('JSON','JavaScript Object Notation','Định dạng dữ liệu giáo trình và REST API.'),('JWT','JSON Web Token','Token xác thực và phân quyền.'),('MVVM','Model View ViewModel','Mô hình tổ chức UI, trạng thái và dữ liệu.'),('OTA','Over The Air','Cập nhật giáo trình từ xa.'),('REST','Representational State Transfer','Kiểu thiết kế API qua HTTP.'),('UI','User Interface','Giao diện người dùng.'),('UML','Unified Modeling Language','Ngôn ngữ mô hình hóa hệ thống.'),('XP','Experience Points','Điểm kinh nghiệm trong ứng dụng.')],[2.4,5.5,8.1])
    b.page('DANH MỤC BẢNG BIỂU')
    b.table(['Bảng','Tên bảng','Vị trí'],[('1.1','Mục tiêu và đầu ra của đề tài','Mục 1.2'),('1.2','Kế hoạch theo các đợt báo cáo','Mục 1.6'),('2.1','Đối chiếu kiến thức Python và C','Mục 2.1'),('2.2','Vai trò các công nghệ trong hệ thống','Mục 2.3'),('2.3','Các cơ chế Gamification','Mục 2.5')],[1.7,10.5,3.8])
    b.h('DANH MỤC HÌNH ẢNH',1)
    b.table(['Hình','Tên hình','Vị trí'],[('2.1','Quan hệ các thành phần MVVM trong CodeLingo','Mục 2.2')],[1.7,10.5,3.8])
    b.p('Bộ sơ đồ use case và hoạt động tuần 1 được trình bày đầy đủ trong tài liệu sản phẩm kèm theo; các hình phân tích chi tiết sẽ bổ sung ở Chương 3.')
    b.page('TÓM TẮT ĐỒ ÁN')
    b.p('Đề tài hướng đến xây dựng CodeLingo, ứng dụng học lập trình trên Android dành cho người mới bắt đầu với Python và C. Ứng dụng kết hợp nội dung lý thuyết, câu hỏi thực hành, Terminal chạy mã và trợ lý AI để hỗ trợ quá trình tự học.')
    b.p('Hệ thống được tổ chức thành ứng dụng Android, backend REST API, cơ sở dữ liệu PostgreSQL và Web Admin CMS. Android sử dụng Kotlin, Jetpack Compose, Room và kiến trúc MVVM. Backend sử dụng Node.js và Express; AI Tutor và chức năng chạy mã được tích hợp qua dịch vụ bên ngoài.')
    b.p('Các chức năng hỗ trợ gồm Sổ lỗi, theo dõi tiến độ, radar kỹ năng, điểm kinh nghiệm, lượt thử, chuỗi ngày học, nhiệm vụ, Boss battle và cập nhật giáo trình OTA. Các cơ chế này được xem xét theo phạm vi triển khai và kế hoạch kiểm thử của đồ án.')
    b.p('Ở đợt báo cáo tuần 1, đầu ra là tài liệu khảo sát, bộ học liệu cơ bản, đặc tả yêu cầu, sơ đồ use case và hoạt động, cùng bản thảo phần tổng quan và cơ sở lý thuyết. Chưa có kết luận định lượng về hiệu quả học tập, độ chính xác AI hoặc hiệu năng hệ thống.')
    b.p('Từ khóa: Android, Kotlin, Jetpack Compose, MVVM, Python, C, AI Tutor, Gamification.')
    b.page('CHƯƠNG 1 TỔNG QUAN')
    b.h('1.1. Lý do chọn đề tài')
    b.p('Người mới học lập trình cần hiểu cú pháp, luyện tư duy xử lý bài toán và kiểm tra kết quả bằng chương trình chạy được. Khi tự học, người học có thể gặp lỗi nhưng chưa biết nguyên nhân hoặc cách sửa. Việc tách rời tài liệu, bài tập và công cụ chạy mã cũng khiến quá trình thực hành bị gián đoạn.')
    b.p('Thiết bị Android cho phép học trong các khoảng thời gian ngắn. Tuy vậy, nội dung phải phù hợp màn hình nhỏ, thao tác nhập code và điều kiện kết nối mạng. Đề tài lựa chọn Python và C để xây dựng lộ trình nhập môn có lý thuyết ngắn, ví dụ và bài tập đi kèm.')
    b.p('CodeLingo được phát triển theo hướng tích hợp bài học, Terminal và AI Tutor. Sổ lỗi hỗ trợ xem lại câu trả lời sai; tiến độ và các cơ chế Gamification ghi nhận hoạt động học. Hiệu quả của cách tổ chức này cần được kiểm tra ở giai đoạn đánh giá sản phẩm.')
    b.h('1.2. Mục tiêu đề tài')
    b.h('1.2.1. Mục tiêu chung',3)
    b.p('Có ứng dụng Android hỗ trợ người mới học Python và C thông qua lý thuyết, bài tập và chạy mã; tích hợp trợ lý AI cùng các cơ chế ghi nhận tiến độ học tập.')
    b.h('1.2.2. Mục tiêu cụ thể',3)
    b.p('Bảng 1.1 Mục tiêu và đầu ra của đề tài',center=True)
    b.table(['Mục tiêu','Đầu ra cần đạt'],[('Nội dung học tập','Lộ trình và bộ bài học Python/C cơ bản có lý thuyết, ví dụ, câu hỏi và giải thích.'),('Thực hành và hỗ trợ','Terminal chạy mã; AI Tutor giải thích theo ngữ cảnh; Sổ lỗi cho phép làm lại.'),('Theo dõi quá trình học','Tiến độ, radar kỹ năng và các chức năng Gamification theo quy tắc xác định.'),('Quản lý hệ thống','Backend, PostgreSQL và Web Admin CMS để quản lý tài khoản, học liệu và dữ liệu học.'),('Hoàn thiện sản phẩm','APK, hồ sơ thiết kế, kết quả kiểm thử, báo cáo, slide và poster.')],[4.3,11.7])
    b.page('1.3. Nội dung thực hiện')
    b.bullets(['Khảo sát tài liệu của các nền tảng học lập trình, tổng hợp điểm có thể tham khảo.','Biên soạn nội dung Python/C và tổ chức dữ liệu chương, bài, câu hỏi.','Phân tích yêu cầu chức năng, phi chức năng và quy tắc nghiệp vụ.','Thiết kế UML, ERD, giao diện và kiến trúc trao đổi dữ liệu.','Phát triển Android, backend, cơ sở dữ liệu và Web Admin CMS.','Tích hợp dịch vụ thực thi mã và AI Tutor; xây dựng luồng đồng bộ, cache và OTA.','Kiểm thử chức năng, ghi nhận lỗi, điều chỉnh sản phẩm và hoàn thiện hồ sơ báo cáo.'])
    b.h('1.4. Đối tượng và phạm vi')
    b.h('1.4.1. Đối tượng nghiên cứu',3)
    b.bullets(['Cách tổ chức lý thuyết và bài tập lập trình cơ bản trên Android.','Mô hình MVVM, lưu trữ cục bộ và trao đổi dữ liệu qua REST API.','Cách tích hợp AI để giải thích kiến thức, gợi ý và phân tích lỗi.','Các cơ chế theo dõi tiến độ và Gamification phù hợp với ứng dụng học tập.'])
    b.h('1.4.2. Phạm vi nghiên cứu',3)
    b.p('Người dùng chính là học sinh, sinh viên và người mới bắt đầu học lập trình. Nội dung cốt lõi gồm cú pháp, biến, kiểu dữ liệu, nhập xuất, toán tử, rẽ nhánh, vòng lặp và hàm trong Python và C.')
    b.p('Phạm vi triển khai gồm ứng dụng Android, REST API, PostgreSQL và trang quản trị. Đề cương đặt phạm vi Android 8.0 trở lên và định hướng PostgreSQL trên Supabase. Cấu hình Gradle hiện dùng minSdk 24; cấu hình hỗ trợ và danh sách thiết bị kiểm thử cần được thống nhất trước nghiệm thu.')
    b.p('Đề tài sử dụng dịch vụ AI và dịch vụ thực thi mã sẵn có. Không huấn luyện mô hình AI mới hoặc tự xây dựng trình biên dịch. Chức năng trực tuyến phụ thuộc kết nối; nội dung có sẵn hoặc đã cache có thể được đọc cục bộ.')
    b.page('1.5. Phương pháp thực hiện')
    b.bullets(['Nghiên cứu tài liệu: đọc tài liệu chính thức về Android, Python/C, backend, PostgreSQL, Gemini API và UML.','Khảo sát và phân tích: đối chiếu tài liệu công khai của Sololearn, Mimo, W3Schools để xác định yêu cầu.','Phân tích và thiết kế: mô tả tác nhân, use case, hoạt động, dữ liệu và giao diện.','Xây dựng và tích hợp: phát triển từng thành phần, kiểm tra hợp đồng API và kết nối hệ thống.','Kiểm thử và đánh giá: xây dựng ca kiểm thử, kiểm tra kết quả mong đợi, ghi lỗi và xác nhận sau sửa.'])
    b.h('1.6. Kế hoạch và sản phẩm dự kiến')
    b.p('Bảng 1.2 Kế hoạch theo các đợt báo cáo',center=True)
    b.table(['Đợt','Thời gian theo đề cương','Đầu ra chính'],[('Tuần 1','19/10–25/10/2026','Khảo sát; học liệu; yêu cầu; use case/hoạt động; phần đầu và Chương 1–2.'),('Tuần 2','09/11–15/11/2026','ERD; dữ liệu máy chủ và cục bộ; giao diện; prompt AI; Chương 3.'),('Tuần 3','30/11–06/12/2026','Backend/CMS; Android; đồng bộ; chạy mã; AI Tutor; bản thảo Chương 4.'),('Tuần 4','21/12–27/12/2026','Kiểm thử; sửa lỗi; APK; Chương 4–5; slide và poster.')],[2,4.7,9.3])
    b.h('1.7. Bố cục báo cáo')
    b.bullets(['Chương 1: vấn đề, mục tiêu, phạm vi, phương pháp và kế hoạch.','Chương 2: kiến thức nền tảng và cơ sở lựa chọn công nghệ.','Chương 3: yêu cầu, phân tích, thiết kế và cài đặt hệ thống.','Chương 4: kết quả chức năng, giao diện, kiểm thử và đánh giá.','Chương 5: kết luận, hạn chế và hướng phát triển.'])
    b.page('CHƯƠNG 2 CƠ SỞ LÝ THUYẾT')
    b.h('2.1. Kiến thức lập trình Python và C')
    b.p('Python là ngôn ngữ có kiểu động và được sử dụng qua trình thông dịch. Trong phạm vi đồ án, người học làm quen với biến, biểu thức, điều kiện, vòng lặp và hàm. Tài liệu Python chính thức cung cấp cấu trúc tham khảo cho các nhóm kiến thức này [5].')
    b.p('C cho phép khai báo kiểu dữ liệu, viết hàm và điều khiển luồng xử lý. Mã C được dịch trước khi thực thi trong môi trường đã cấu hình. Với bài nhập môn, chương trình dùng thư viện nhập xuất chuẩn và hàm main; hướng dẫn được đối chiếu tài liệu GNU C [6].')
    b.p('Bảng 2.1 Đối chiếu kiến thức Python và C',center=True)
    b.table(['Nhóm','Python','C'],[('Biến và kiểu','Gán giá trị; int, float, str, bool.','Khai báo kiểu như int, float, char.'),('Nhập xuất','input(), print(); chuyển kiểu khi cần.','scanf(), printf(); đúng định dạng và địa chỉ biến.'),('Toán tử','+, −, *, /, //, %, so sánh và logic.','+, −, *, /, %, so sánh và logic.'),('Rẽ nhánh','if/elif/else; thụt lề xác định khối.','if/else; khối lệnh dùng ngoặc nhọn.'),('Vòng lặp','for, range, while.','for, while, do-while.'),('Hàm','def; tham số; return.','Kiểu trả về; tham số; định nghĩa và gọi hàm.')],[3,6.5,6.5])
    b.h('2.1.1. Tổ chức một bài học',3)
    b.p('Mỗi bài được chia thành mục tiêu, lý thuyết ngắn, ví dụ, kết quả và câu hỏi. Câu trắc nghiệm kiểm tra đọc hiểu; câu điền đáp án kiểm tra cú pháp; Terminal hỗ trợ nhập và chạy chương trình. Các hình thức này được lựa chọn theo dữ liệu và luồng đang có trong dự án.')
    b.h('2.1.2. Phân loại lỗi cơ bản',3)
    b.p('Nội dung phân biệt lỗi cú pháp hoặc biên dịch, lỗi trong khi chạy và lỗi logic. Lỗi logic có thể vẫn cho chương trình kết thúc bình thường nhưng trả kết quả sai. Vì vậy, bài thực hành cần đầu vào và đầu ra mong đợi, gồm trường hợp thường và trường hợp biên.')
    b.page('2.2. Android Kotlin Jetpack Compose và MVVM')
    b.p('Kotlin là ngôn ngữ triển khai ứng dụng Android trong đề tài. Jetpack Compose xây dựng UI bằng các hàm Composable, dựa trên trạng thái để cập nhật giao diện [8]. Màn hình bài học, Terminal, Sổ lỗi và tiến độ cần thể hiện trạng thái tải, dữ liệu, rỗng và lỗi rõ ràng.')
    b.p('Hướng dẫn kiến trúc Android tách trách nhiệm giữa lớp UI và lớp dữ liệu; ViewModel quản lý trạng thái liên quan đến giao diện [7]. CodeLingo áp dụng MVVM với Repository làm điểm truy cập dữ liệu, giúp UI không trực tiếp xử lý chi tiết REST API hoặc DAO.')
    b.bullets(['View: hiển thị dữ liệu và phát sự kiện thao tác.','ViewModel: giữ trạng thái màn hình, xử lý sự kiện và gọi Repository.','Repository: phối hợp nguồn dữ liệu cục bộ với nguồn máy chủ.','Model: biểu diễn tài khoản, chương, bài, câu hỏi, tiến độ và câu sai.'])
    b.picture(FIG/'kien-truc-mvvm.png','Hình 2.1 Quan hệ các thành phần MVVM trong CodeLingo',14.5)
    b.p('Sơ đồ mô tả hướng gọi nghiệp vụ chính. Trạng thái và dữ liệu trả về được quan sát để cập nhật UI; chi tiết triển khai của từng luồng được trình bày ở Chương 3.')
    b.page('2.3. Lưu trữ dữ liệu và REST API')
    b.h('2.3.1. Room và dữ liệu cục bộ',3)
    b.p('Room cung cấp lớp truy cập cơ sở dữ liệu SQLite thông qua Entity, DAO và Database [9]. Trong dự án, Room lưu tiến độ, câu sai, ghi chú AI và hàng đợi đồng bộ. Giáo trình được quản lý bằng cache JSON và assets; không đồng nhất toàn bộ cơ chế cache với Room.')
    b.h('2.3.2. Backend và PostgreSQL',3)
    b.p('Express là framework xây dựng ứng dụng web và API trên Node.js [10]. Backend CodeLingo tổ chức route cho xác thực, giáo trình, tiến độ, xếp hạng, AI, thực thi mã và quản trị. Android trao đổi JSON qua HTTP bằng Retrofit/OkHttp.')
    b.p('PostgreSQL lưu dữ liệu quan hệ như tài khoản, khóa học, bài học, câu hỏi và tiến độ. Supabase cung cấp PostgreSQL được quản lý [11]; trong phạm vi đề cương, nền tảng này được chọn để triển khai cơ sở dữ liệu. Việc tạo và xác nhận kết nối thuộc giai đoạn thiết kế, triển khai tiếp theo.')
    b.p('Bảng 2.2 Vai trò các công nghệ trong hệ thống',center=True)
    b.table(['Thành phần','Công nghệ','Vai trò'],[('Android UI','Kotlin, Jetpack Compose','Hiển thị bài học và nhận thao tác.'),('Trạng thái UI','ViewModel, Coroutines','Điều phối tác vụ và cập nhật trạng thái.'),('Cục bộ','Room, cache JSON, assets','Lưu dữ liệu học và giáo trình dự phòng.'),('Kết nối','Retrofit, OkHttp, JSON','Gửi yêu cầu và nhận dữ liệu từ API.'),('Backend','Node.js, Express','Xử lý nghiệp vụ, xác thực và dịch vụ ngoài.'),('Máy chủ dữ liệu','PostgreSQL; Supabase theo đề cương','Lưu dữ liệu quan hệ của hệ thống.')],[3.5,5.5,7])
    b.h('2.3.3. Xác thực và phân quyền',3)
    b.p('Backend có luồng đăng ký, băm mật khẩu bằng bcrypt và cấp JWT khi đăng nhập. Route quản trị kiểm tra token và vai trò ADMIN. Gemini key được giữ ở backend. Các yêu cầu này cần được kiểm tra bằng ca không có token, token sai và tài khoản không đủ quyền.')
    b.page('2.4. AI Tutor và dịch vụ thực thi mã')
    b.h('2.4.1. AI Tutor theo ngữ cảnh',3)
    b.p('Gemini API nhận nội dung đầu vào và tạo văn bản phản hồi [12]. AI Tutor trong CodeLingo gửi ngữ cảnh bài tập qua backend, gồm câu hỏi, đoạn mã, câu trả lời và yêu cầu hỏi tiếp. Prompt hướng dẫn AI giải thích ngắn bằng tiếng Việt và đưa ví dụ phù hợp ngôn ngữ đang học.')
    b.p('Phản hồi AI cần được trình bày là hỗ trợ tham khảo. Việc sinh câu hỏi ở trang quản trị cần bước kiểm tra câu hỏi, đáp án và ví dụ trước xuất bản. Chưa có cơ sở kết luận phản hồi luôn đúng hoặc giúp tăng kết quả học tập khi chưa có bộ đánh giá.')
    b.h('2.4.2. Terminal chạy mã từ xa',3)
    b.p('Luồng thực thi gồm Android gửi ngôn ngữ, code và stdin; backend kiểm tra dữ liệu rồi gọi dịch vụ ngoài. compilerService.js hiện có tích hợp Wandbox cho Python và C. Kết quả được chuẩn hóa thành stdout, stderr, exitCode và status.')
    b.bullets(['COMPLETED: tiến trình kết thúc với mã thành công; vẫn cần đối chiếu đầu ra của bài tập.','COMPILE_ERROR hoặc RUNTIME_ERROR: có lỗi biên dịch hoặc lỗi thực thi.','TIMEOUT hoặc UNAVAILABLE: dịch vụ quá thời gian chờ hoặc không trả dữ liệu hợp lệ.'])
    b.h('2.4.3. Giới hạn cần xét',3)
    b.p('Chạy mã và AI Tutor phụ thuộc mạng, cấu hình backend và dịch vụ bên ngoài. UI cần báo trạng thái chờ và lỗi; không biến lỗi dịch vụ thành đáp án sai của người học. Việc chạy code thử trên Terminal và việc chấm tự động bài CODE_RUN là hai luồng cần được kiểm thử riêng khi tích hợp.')
    b.page('2.5. Gamification và theo dõi tiến độ')
    b.p('Gamification trong phạm vi đồ án là sử dụng điểm, phần thưởng và thử thách để ghi nhận hoạt động học. Bảng dưới mô tả các thành phần có trong mã nguồn; chưa khẳng định tác động đến động lực hoặc kết quả học tập.')
    b.p('Bảng 2.3 Các cơ chế Gamification',center=True)
    b.table(['Cơ chế','Vai trò trong ứng dụng'],[('XP và tiến độ','Ghi nhận kết quả học; mở bài và hiển thị quá trình học.'),('Lượt thử','Giới hạn số lần sai theo quy tắc; liên quan việc bắt đầu bài học.'),('Streak','Ghi nhận chuỗi ngày có hoạt động học.'),('Nhiệm vụ và Shop','Theo dõi mục tiêu hoạt động, nhận và sử dụng phần thưởng.'),('Bảng xếp hạng','Hiển thị thứ tự người học theo dữ liệu máy chủ.'),('Boss battle','Tạo thử thách câu hỏi theo chặng; có điều kiện thắng/thua.')],[4,12])
    b.h('2.5.1. Sổ lỗi và radar kỹ năng',3)
    b.p('Sổ lỗi lưu câu hỏi đã trả lời sai để người học chủ động làm lại. Radar tổng hợp các nhóm như cú pháp, rẽ nhánh, vòng lặp, cấu trúc dữ liệu và hàm theo quy tắc trong AppViewModel. Đây là chỉ báo tham khảo; cần rà lại cách ánh xạ bài học và đánh giá trước khi xem là thang đo năng lực.')
    b.h('2.5.2. Đồng bộ và OTA',3)
    b.p('Tiến độ tài khoản được ghi thành sự kiện trong hàng đợi cục bộ và gửi lên máy chủ khi có kết nối. Máy chủ xác nhận giao dịch để hạn chế cộng thưởng lặp. Dữ liệu khách lưu riêng trên máy.')
    b.p('OTA trong đề tài là cập nhật giáo trình JSON theo revision, không phải tự động thay APK. Khi tải bản mới thất bại, ứng dụng có thể dùng cache hoặc assets. Xuất bản cần kiểm tra cấu trúc và phiên bản để hạn chế ghi đè thay đổi.')
    b.page('2.6. UML và phương pháp kiểm chứng')
    b.p('UML cung cấp các loại sơ đồ để mô hình hóa cấu trúc và hành vi hệ thống [13]. Ở tuần 1, sơ đồ use case xác định tác nhân và mục tiêu sử dụng; sơ đồ hoạt động mô tả thứ tự xử lý và các nhánh điều kiện.')
    b.bullets(['Use case: tên bắt đầu bằng hành động; đặt trong ranh giới hệ thống; nối tác nhân với chức năng tham gia.','Hoạt động: có điểm bắt đầu, hành động, nhánh điều kiện, điểm gộp và kết thúc.','ERD: được bổ sung ở đợt tiếp theo để thể hiện bảng, thuộc tính, khóa và quan hệ dữ liệu.'])
    b.h('2.6.1. Kiểm thử chức năng',3)
    b.p('Ca kiểm thử gồm tiền điều kiện, đầu vào, bước thực hiện, kết quả mong đợi và kết quả thực tế. Nhóm cần kiểm tra gồm xác thực, học bài, Sổ lỗi, Terminal, AI, đồng bộ, xuất bản và phân quyền. Ưu tiên cả luồng đúng và ngoại lệ như mất mạng, token hết hạn, dữ liệu sai và gửi lặp.')
    b.h('2.6.2. Đánh giá kết quả',3)
    b.p('Chỉ báo cáo số liệu sau khi ghi rõ môi trường, bộ ca kiểm thử và cách đo. Đánh giá giao diện cần dựa trên quan sát hoặc phản hồi thu thập được. Chưa dùng các kết luận như hoạt động ổn định, chính xác cao hoặc tăng hiệu quả học tập khi chưa có bằng chứng.')
    b.h('2.7. Tổng kết chương')
    b.p('Các cơ sở trên xác định cách tổ chức học liệu, kiến trúc Android, lưu trữ và kết nối API, cùng luồng AI và thực thi mã. Chương tiếp theo sử dụng các lựa chọn này để đặc tả yêu cầu, thiết kế dữ liệu, giao diện và cách cài đặt từng thành phần.')
    b.page('CHƯƠNG 3 HIỆN THỰC HÓA NGHIÊN CỨU')
    b.p('Các mục dưới đây là khung triển khai cho giai đoạn phân tích, thiết kế và cài đặt. Hồ sơ tuần 1 được dùng làm đầu vào; thiết kế dữ liệu và chi tiết cài đặt được cập nhật ở các đợt tiếp theo.')
    for t,items in [
      ('3.1. Đặc tả nhu cầu',['3.1.1. Tác nhân và phạm vi: khách, học viên, quản trị viên và dịch vụ ngoài.','3.1.2. Yêu cầu chức năng: dùng FR01–FR14 của sản phẩm tuần 1.','3.1.3. Yêu cầu phi chức năng và quy tắc: dùng NFR01–NFR08; cập nhật khi thống nhất phạm vi.']),
      ('3.2. Phân tích hệ thống',['3.2.1. Use case tổng quát và use case quản trị.','3.2.2. Đặc tả use case học bài, Terminal, AI Tutor và xuất bản.','3.2.3. Sơ đồ hoạt động, sơ đồ tuần tự cho các luồng trọng tâm.']),
      ('3.3. Thiết kế hệ thống',['3.3.1. Kiến trúc Android, backend và dịch vụ ngoài.','3.3.2. ERD, từ điển dữ liệu, khóa và các ràng buộc.','3.3.3. Room, dữ liệu theo tài khoản, cache và hàng đợi đồng bộ.','3.3.4. Giao diện và điều hướng; đặc tả REST API.']),
      ('3.4. Cài đặt và tích hợp',['3.4.1. Môi trường, cấu hình và cấu trúc mã nguồn.','3.4.2. Android theo MVVM; backend và Web Admin CMS.','3.4.3. Tích hợp AI, chạy mã, đồng bộ và OTA.','3.4.4. Cấu hình triển khai và quy trình đóng gói APK.'])]:
        b.h(t); b.bullets(items)
    b.page('CHƯƠNG 4 KẾT QUẢ NGHIÊN CỨU')
    b.p('Chương này được cập nhật khi có phiên bản tích hợp và biên bản kiểm thử. Ảnh giao diện phải lấy từ đúng phiên bản được mô tả; mỗi kết quả cần gắn với yêu cầu và điều kiện kiểm tra.')
    b.h('4.1. Môi trường và phiên bản đánh giá'); b.bullets(['Ghi mã phiên bản APK/backend, ngày kiểm tra và revision giáo trình.','Ghi cấu hình thiết bị hoặc emulator, Android, kết nối mạng và dữ liệu thử.'])
    b.h('4.2. Kết quả chức năng'); b.bullets(['Tài khoản, chế độ khách, học bài và cẩm nang.','Terminal, AI Tutor, Sổ lỗi và ghi chú.','Tiến độ, radar, Gamification và Boss battle.','CMS, đồng bộ và OTA giáo trình.'])
    b.h('4.3. Kết quả kiểm thử')
    b.table(['Mã ca','Yêu cầu','Đầu vào và bước','Mong đợi','Thực tế','Kết luận'],[('TC...','FR...','Điền khi kiểm thử','Điền theo đặc tả','Chưa ghi nhận','Chưa đánh giá')],[1.4,1.6,4,3.4,3.2,2.4])
    b.h('4.4. Đánh giá và hạn chế'); b.bullets(['Tổng hợp số ca đã chạy, đạt, lỗi và chưa chạy từ biên bản thực tế.','Nêu lỗi tồn đọng, điều kiện tái hiện và ảnh hưởng.','Chỉ trình bày hiệu năng hoặc trải nghiệm người dùng nếu có dữ liệu đo hoặc phản hồi.'])
    b.page('CHƯƠNG 5 KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN')
    b.h('5.1. Kết luận')
    b.p('Phần kết luận cuối kỳ sẽ đối chiếu các mục tiêu ở Chương 1 với kết quả đã được kiểm chứng ở Chương 4. Mỗi kết quả cần nêu sản phẩm hoặc chức năng cụ thể; tránh nhận định chung chưa có số liệu.')
    b.bullets(['Kết quả tuần 1: hồ sơ khảo sát, học liệu, yêu cầu, UML và bản thảo Chương 1–2.','Kết quả ứng dụng, APK và kiểm thử: cập nhật sau khi hoàn thành các đợt triển khai.'])
    b.h('5.2. Hạn chế')
    b.bullets(['Phạm vi học liệu cơ bản của hai ngôn ngữ Python và C.','AI và chạy mã phụ thuộc dịch vụ bên ngoài.','Chưa có số liệu đánh giá hiệu quả học tập ở giai đoạn tuần 1.'])
    b.h('5.3. Hướng phát triển')
    b.bullets(['Rà soát và mở rộng chất lượng bài tập sau khi hoàn thiện nội dung cốt lõi.','Hoàn thiện tích hợp CODE_RUN khi thống nhất model Android và hợp đồng backend.','Rà lại cách tính radar; xây dựng cách đánh giá dựa trên dữ liệu học có kiểm chứng.','Đánh giá phản hồi AI bằng bộ câu hỏi và tiêu chí rõ ràng.','Cải thiện trạng thái lỗi, đồng bộ và trải nghiệm nhập code theo kết quả kiểm thử.'])
    b.page('DANH MỤC TÀI LIỆU THAM KHẢO'); b.refs(list(range(1,8)))
    b.page('DANH MỤC TÀI LIỆU THAM KHẢO TIẾP THEO'); b.refs(list(range(8,14)))
    b.p('[14] Trần Nhật Duy. Đề cương chi tiết thực tập đồ án chuyên ngành. Ngày 08/10/2026. Tài liệu do sinh viên cung cấp.')
    b.p('[15] Mã nguồn CodeLingo. README.md; app/build.gradle.kts; Models.kt; ChapterTheoryData.kt; các ViewModel và Repository; server/routes; server/services. Đối chiếu ngày 27/10/2026.')
    b.page('PHỤ LỤC')
    b.h('Phụ lục A Hồ sơ tuần 1')
    b.table(['Mục','Tài liệu đi kèm'],[('A.1','Báo cáo tiến độ tuần 1.'),('A.2','Bảng khảo sát và bộ học liệu Python/C.'),('A.3','Đặc tả FR01–FR14 và NFR01–NFR08.'),('A.4','Hai sơ đồ use case và bốn sơ đồ hoạt động; ảnh PNG và nguồn PlantUML.')],[2,14])
    b.h('Phụ lục B Hồ sơ thiết kế cần bổ sung')
    b.bullets(['ERD, từ điển dữ liệu và cấu trúc Room.','Sơ đồ tuần tự, đặc tả API và giao diện.','Mẫu prompt và quy tắc kiểm tra nội dung AI.'])
    b.h('Phụ lục C Hồ sơ triển khai cần bổ sung')
    b.bullets(['Hướng dẫn cấu hình và cài đặt APK/backend/CMS.','Bộ ca kiểm thử và biên bản kết quả.','Danh sách lỗi, phiên bản sửa và hình giao diện.','Slide và poster của đề tài.'])
    b.save()

if __name__=='__main__':
    diagrams(); weekly(); products(); manuscript()
    print('Created 3 DOCX documents, Markdown sources and UML diagrams.')
