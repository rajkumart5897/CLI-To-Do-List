<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI To-Do List</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## เกี่ยวกับโปรแกรมนี้

โปรแกรมจัดการรายการสิ่งที่ต้องทำที่เขียนด้วย Java ครบฟีเจอร์และไม่มีการพึ่งพาไลบรารีภายนอก ใช้งานได้ทั้งผ่านเทอร์มินัลหรือผ่าน GUI บนเดสก์ท็อป เพิ่ม แสดงรายการ กำหนดลำดับความสำคัญ กำหนดวันครบกำหนด แก้ไข ทำเครื่องหมายว่าเสร็จ และลบงานได้ โดยข้อมูลจะถูกบันทึกโดยอัตโนมัติ (แบบอะตอมมิก) ทุกครั้งที่ใช้งาน — ทั้ง CLI และ GUI ใช้ไฟล์งานเดียวกัน

<details>
<summary><b>ภาพหน้าจอ</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="หน้าหลัก (โหมดสว่าง)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="หน้าหลัก (โหมดมืด)"></td>
  </tr>
  <tr>
    <td align="center"><sub>หน้าหลัก (โหมดสว่าง)</sub></td>
    <td align="center"><sub>หน้าหลัก (โหมดมืด)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="เพิ่มงาน"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="แก้ไขงาน"></td>
  </tr>
  <tr>
    <td align="center"><sub>เพิ่มงาน</sub></td>
    <td align="center"><sub>แก้ไขงาน</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="งานเสร็จสมบูรณ์" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>งานเสร็จสมบูรณ์</sub></td>
  </tr>
</table>

</details>

## คุณสมบัติ

- จัดเก็บข้อมูลแบบถาวรและเขียนแบบอะตอมมิก (`~/.todo-cli/tasks.csv`)
- ลำดับความสำคัญ วันครบกำหนด การกรอง และการจัดเรียง
- แก้ไขได้ครบถ้วน: เปลี่ยนชื่อ เปลี่ยนลำดับความสำคัญ เลื่อนกำหนดการ ล้างวันครบกำหนด
- เอาต์พุตที่รู้จัก TTY (ตารางสีเมื่อใช้งานแบบโต้ตอบ ข้อความธรรมดาเมื่อส่งผ่านไปป์/เปลี่ยนทิศทาง) พร้อมแฟล็ก `--json` สำหรับการเขียนสคริปต์
- รองรับ stdin สำหรับเพิ่มงานจำนวนมากพร้อมกัน
- GUI บนเดสก์ท็อป (`todo gui`) ตามแนวทาง Material Design 2 สร้างด้วย Swing มีธีมสว่าง มืด และตามระบบ พร้อมโครงสร้าง `src/gui/` แบบโมดูล — ดูรายละเอียดที่ [docs/gui.md](../gui.md)
- เริ่มทำงานได้รวดเร็วและไม่มีการพึ่งพาไลบรารีภายนอก (ใช้เฉพาะไลบรารีมาตรฐานของ Java)

## ความต้องการของระบบ

- JDK 16 ขึ้นไป

## เริ่มต้นใช้งานอย่างรวดเร็ว

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

หากไม่ใช้ `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

หลังจากติดตั้งแล้ว (หรือผ่าน `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## การติดตั้งรุ่นที่เผยแพร่

อีกทางเลือกหนึ่งนอกจากการคอมไพล์จากซอร์สโค้ด คือการดาวน์โหลดชุดรุ่นที่เผยแพร่จาก [หน้า Releases](../../releases) ซึ่งต้องการเพียง Java 16+ runtime บน `PATH` เท่านั้น (ไม่ได้รวม JVM มาด้วย):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

สำหรับการติดตั้งที่ไม่ต้องตั้งค่า Java เลย ทุกรุ่นที่เผยแพร่ยังมีตัวติดตั้งแบบเนทีฟพร้อม runtime ในตัวมาให้ด้วย — `.exe` (Windows), `.pkg` (macOS) หรือ `.deb` (Linux) — แต่ละตัวเป็นการติดตั้งแบบมีขั้นตอนแนะนำพร้อมขั้นตอนยอมรับสัญญาอนุญาต

ดู [docs/releasing.md](../releasing.md) สำหรับคำอธิบายแบบละเอียดของทั้งสองวิธี (รวมถึงข้อสังเกตเฉพาะแต่ละระบบปฏิบัติการสำหรับตัวติดตั้งแบบเนทีฟ) และวิธีที่ผู้ดูแลโปรเจกต์ออกรุ่นใหม่

## เอกสารประกอบ

ดู [`docs/readme.md`](../readme.md) สำหรับข้อมูลอ้างอิงคำสั่งทั้งหมด แฟล็ก โหมดเอาต์พุต (รวมถึง `--json`) รูปแบบไฟล์บนดิสก์ รหัสการออก และโครงสร้างโปรเจกต์

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | **ไทย** | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

จัดทำโดย Rajkumar A

</div>
