<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Danh Sách Việc Cần Làm CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Giới thiệu

Một trình quản lý danh sách việc cần làm bằng Java đầy đủ tính năng, không phụ thuộc, có thể dùng từ terminal hoặc qua giao diện GUI trên máy tính. Thêm, liệt kê, đặt mức ưu tiên, lên lịch, chỉnh sửa, hoàn thành và xoá công việc, với dữ liệu được tự động lưu (một cách nguyên tử) giữa các lần chạy — CLI và GUI dùng chung một tệp công việc.

<details>
<summary><b>Ảnh Chụp Màn Hình</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Trang chủ (Sáng)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Trang chủ (Tối)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Trang chủ (Sáng)</sub></td>
    <td align="center"><sub>Trang chủ (Tối)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Thêm Công Việc"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Chỉnh Sửa Công Việc"></td>
  </tr>
  <tr>
    <td align="center"><sub>Thêm Công Việc</sub></td>
    <td align="center"><sub>Chỉnh Sửa Công Việc</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Công Việc Hoàn Thành" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Công Việc Hoàn Thành</sub></td>
  </tr>
</table>

</details>

## Tính Năng

- Lưu trữ bền vững, ghi nguyên tử (`~/.todo-cli/tasks.csv`)
- Mức ưu tiên, ngày đến hạn, lọc và sắp xếp
- Chỉnh sửa đầy đủ: đổi tên, đổi mức ưu tiên, dời lịch, xoá ngày đến hạn
- Đầu ra nhận biết TTY (bảng có màu khi tương tác, văn bản thuần khi chuyển hướng/pipe) cùng cờ `--json` để viết script
- Hỗ trợ stdin để thêm công việc hàng loạt
- Giao diện GUI trên máy tính (`todo gui`) theo Material Design 2, xây dựng trên Swing với giao diện sáng, tối và theo hệ thống, cấu trúc `src/gui/` dạng mô-đun — xem [docs/gui.md](../gui.md)
- Khởi động nhanh, không phụ thuộc (chỉ dùng thư viện chuẩn của Java)

## Yêu Cầu

- JDK 16 trở lên.

## Bắt Đầu Nhanh

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Không dùng `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Sau khi cài đặt (hoặc qua `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Cài Đặt Một Bản Phát Hành

Thay vì build từ mã nguồn, bạn có thể tải một gói phát hành từ [trang Releases](../../releases). Việc này chỉ cần môi trường chạy Java 16+ trong `PATH` (không kèm theo JVM):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Đối với cách cài đặt hoàn toàn không cần thiết lập Java, mỗi bản phát hành còn kèm theo một trình cài đặt gốc (native) có môi trường chạy riêng — `.exe` (Windows), `.pkg` (macOS) hoặc `.deb` (Linux) — mỗi trình cài đặt đều có hướng dẫn từng bước kèm bước chấp nhận giấy phép.

Xem [docs/releasing.md](../releasing.md) để biết hướng dẫn đầy đủ cho cả hai lựa chọn (bao gồm các lưu ý riêng cho từng hệ điều hành về trình cài đặt gốc) và cách những người bảo trì phát hành một phiên bản.

## Tài Liệu

Xem [`docs/readme.md`](../readme.md) để biết đầy đủ tham chiếu lệnh, cờ, chế độ xuất (bao gồm `--json`), định dạng tệp trên đĩa, mã thoát và cấu trúc dự án.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | **Tiếng Việt** | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Thực hiện bởi Rajkumar A

</div>
