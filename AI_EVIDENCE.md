# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

---

## Phần 1: Test Plan Ngắn gọn (Y2)

### 1.1. Mục tiêu kiểm thử
- Kiểm chứng toàn diện hệ thống **Cinema Ticket Mini (SOF309)** dựa trên tài liệu đặc tả nghiệp vụ duy nhất `BUSINESS_RULES.md`.
- Đảm bảo không chỉnh sửa mã nguồn phần DEV (`src/main/`); phát hiện, tái hiện tự động và ghi nhận trung thực các lỗi phần mềm (Bug) ở cả 3 tầng: **Service (Unit)**, **Servlet (Mock/Controller)** và **UI (End-to-End)**.

### 1.2. Phạm vi kiểm thử
| Tầng kiểm thử | Đối tượng kiểm thử | Công cụ / Framework | Số lượng TC |
| :--- | :--- | :--- | :---: |
| **Unit Test (Service)** | `AuthService`, `ShowService`, `TicketPricingService` | JUnit 5.11.4 + Maven Surefire | 18 TC (63 lượt chạy) |
| **Servlet Test (Controller)** | `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet` | TestNG 7.10.2 + Mockito 5.14.2 + ExtentReports | 12 TC (5 `smoke`) |
| **E2E UI Test (POM)** | `register.jsp`, `login.jsp`, `shows.jsp` (`/register`, `/login`, `/logout`, `/shows`) | Selenium 4.27.0 + Page Object Model + ExtentReports + Screenshot | 10 TC |
| **Tổng cộng** | **Toàn bộ nghiệp vụ xác thực, CRUD/tìm kiếm suất chiếu, tính giá vé** | **JUnit 5 + TestNG + Selenium + GitHub Actions** | **40 TC (≥ 28 TC)** |

### 1.3. Môi trường & Công cụ
- **Ngôn ngữ & Build:** Java 17 (JDK 17.0.12), Maven 3.9+/3.10+, Embedded Tomcat 10.1.34.
- **Trình duyệt:** Google Chrome (chế độ `--headless=new` mặc định, hỗ trợ `-Dheadless=false` khi demo trực tiếp).
- **Báo cáo kiểm thử:**
  - Maven Surefire Reports (`target/surefire-reports/`)
  - TestNG HTML Reports (`target/surefire-reports/emailable-report.html`, `index.html`) + TestNG Extent Report (`target/reports/testng-extent-report.html`)
  - Selenium Extent Report (`target/reports/selenium-extent-report.html`) kèm ảnh chụp màn hình Pass/Fail (`target/reports/screenshots/*.png`)
- **CI/CD:** GitHub Actions (`.github/workflows/ci-tests.yml`) trên runner `ubuntu-latest`.

### 1.4. Chiến lược dữ liệu kiểm thử
- **JUnit 5:** Gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập tuyệt đối trạng thái dữ liệu mẫu CSV (`users.csv`, `shows.csv`) giữa các test case.
- **TestNG + Mockito:** Mock hoàn toàn `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`, `AuthService`, `ShowService`; gắn `@BeforeMethod(alwaysRun = true)` để luôn khởi tạo mock kể cả khi chạy lọc `-Dgroups=smoke`.
- **Selenium POM:** Sử dụng `TestDataUtil` sinh dữ liệu động theo timestamp + bộ đếm nguyên tử (`usr_<7 số>`, `MV-<7 số>` đúng regex `^[a-zA-Z0-9_]{3,20}$` và `^[A-Z0-9-]{3,15}$`) giúp chạy lặp lại nhiều lần liên tiếp trên cùng `AppServer` đang sống mà không bao giờ bị lỗi trùng dữ liệu.

### 1.5. Tiêu chí Pass / Fail
- **Pass:** Kết quả thực tế khớp hoàn toàn với đặc tả trong `BUSINESS_RULES.md`.
- **Fail (Bug):** Hành vi thực tế của ứng dụng trong `src/main/` sai khác so với `BUSINESS_RULES.md` (không sửa assertion để ép xanh; ghi nhận rõ ID test, expected/actual và dòng code gây lỗi).
- **Smoke Gate:** Toàn bộ 5/5 test case thuộc group `smoke` (`mvn test -Ptestng -Dgroups=smoke`) phải **Pass 100%** trên cả máy local và GitHub Actions.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  > *"Đọc kỹ `BUSINESS_RULES.md` làm nguồn chân lý duy nhất (Single Source of Truth) cho dự án Cinema Ticket Mini. Áp dụng kỹ thuật phân vùng tương đương (Equivalence Partitioning), phân tích giá trị biên (BVA) và kiểm thử phủ định (Negative Testing) để thiết kế tối thiểu 28 Test Cases chia rõ 3 tầng: JUnit 5 (≥ 12 TC cho `AuthService`, `ShowService`, `TicketPricingService`), TestNG + Mockito (≥ 8 TC cho 4 Servlet với ≥ 3 TC group `smoke`), và Selenium POM (≥ 8 TC cho luồng Đăng ký, Đăng nhập/Đăng xuất, CRUD + Tìm kiếm)."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Bóc tách đầy đủ toàn bộ mã quy tắc `BR-AUTH-01..05`, `BR-SHOW-01..08`, `BR-PRICE-01..04`; sinh đúng các giá trị biên quan trọng như độ dài mật khẩu `5 / 6 / 32 / 33`, số ghế `-1 / 0 / 500 / 501`, giá vé `0 / 1 / 5.000.000 / 5.000.001`, bậc giảm giá `3 / 4 / 7 / 8` và ngưỡng/trần khuyến mãi `POPCORN20` (`400k`, cap `150k`), `MEMBER10` (`200k`, cap `80k`).
  - **Hiệu chỉnh của sinh viên:** Tăng số lượng lên **40 Test Cases** (18 JUnit + 12 TestNG + 10 Selenium) và bổ sung rõ trường hợp biên vượt trần `MEMBER10` (`afterBulk = 1.020.000 > 800.000`) cùng trường hợp `GET /login` khi đã có session để đảm bảo bao phủ cả các luồng dễ sót lỗi.

### Giai đoạn 2: Sinh code Page Object & Test Script (JUnit 5, TestNG, Selenium POM)
- **Prompt đã dùng:**
  > *"Dựa trên bảng Test Case và các file JSP/Servlet/Service hiện có (không sửa `src/main/`), hãy sinh: (1) 3 lớp JUnit 5 dùng `@BeforeEach` reset `DataStore`, `@ParameterizedTest`, `Assertions`; (2) 4 lớp TestNG + Mockito có `@BeforeMethod(alwaysRun = true)` và `ExtentTestNGListener`; (3) Kiến trúc Selenium POM gồm `pages/` (`BasePage`, `LoginPage`, `RegisterPage`, `ShowsPage`), `utils/` (`DriverFactory`, `ServerManager`, `ExtentReportManager`, `ScreenshotUtil`, `TestDataUtil`) và `tests/` có tự khởi động `AppServer`, `--headless=new` và tự chụp screenshot khi Pass/Fail vào `target/reports/`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Tổ chức tách biệt rõ 3 package `junit`, `testng`, `selenium/{pages,utils,tests}`; dùng đúng các locator `#username`, `#password`, `#btn-login`, `#show-id`, `#btn-edit-{id}`, `#btn-delete-{id}`, `#search-input`, `#btn-search`; sinh dữ liệu động tuân thủ regex của `BUSINESS_RULES.md`.
  - **Hiệu chỉnh của sinh viên:**
    - Cấu hình thêm `<argLine>-XX:+IgnoreUnrecognizedVMOptions -XX:+EnableDynamicAgentLoading -Dnet.bytebuddy.experimental=true</argLine>` trong cả 4 profile Maven Surefire của `pom.xml` để Mockito hoạt động ổn định trên cả JDK 17 lẫn JDK 21+.
    - Dùng `AfterTestExecutionCallback` (thay vì chụp ảnh trong `@AfterEach` sau khi đóng driver) để đảm bảo ảnh màn hình được chụp ngay trên đúng màn hình Pass/Fail trước khi `driver.quit()`.

### Giai đoạn 3: Debug Stack Trace & Xử lý lỗi thực tế khi chạy Test
- **Prompt đã dùng:**
  > *"Khi chạy `mvn test -Pselenium`, test `ShowsCrudSeleniumTest.testUpdateShowSuccess` gặp lỗi `WebDriverException: Node with given id does not belong to the document` tại `ShowsPage.getSuccessMessage()` và trình biên dịch báo deprecation warning ở `RegisterPage.java`. Hãy phân tích nguyên nhân gốc rễ và đề xuất cách sửa ổn định."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Nguyên nhân gốc rễ (Root Cause):** Trong `TC_SE_08`, sau bước tạo mới suất chiếu, phần tử `#success-msg` đã tồn tại sẵn trong DOM cũ. Khi bấm `#btn-save` để cập nhật, trình duyệt đang tải lại trang mới nhưng `waitVisible(By.id("success-msg"))` lập tức bắt trúng phần tử `#success-msg` của DOM cũ đúng lúc DOM bị hủy, gây lỗi stale node (`Node with given id does not belong to the document`). Ngoài ra, `getAttribute("value")` bị đánh dấu `@Deprecated` trên Selenium 4.27.0.
  - **Giải pháp áp dụng:** Bổ sung hàm `clickAndWaitForReload(By locator)` trong `BasePage` (lưu `<html>` cũ -> click -> chờ `ExpectedConditions.stalenessOf(oldRoot)` và `document.readyState === 'complete'`), cấu hình `wait.ignoring(StaleElementReferenceException.class)`, và thay `getAttribute("value")` bằng `getDomProperty("value")`. Kết quả chạy lại: **0 compiler warnings, 0 errors**, `TC_SE_08` chuyển sang **Pass** ổn định!

### Giai đoạn 4: Sinh & Giải thích file YAML GitHub Actions CI/CD (`.github/workflows/ci-tests.yml`)
- **Prompt đã dùng:**
  > *"Tạo file `.github/workflows/ci-tests.yml` với `working-directory: .` (nơi đặt `pom.xml`), cài JDK 17 (cache Maven), chạy tuần tự TestNG smoke (`-Ptestng -Dgroups=smoke`), JUnit 5 (`-Pjunit`), TestNG full (`-Ptestng`), Selenium headless (`-Pselenium -Dheadless=true`), tách thư mục lưu báo cáo để không bị ghi đè nhau và upload toàn bộ Surefire/TestNG/ExtentReport + screenshot lên GitHub Actions Artifacts."*
- **Giải thích các thành phần chính trong YAML:**
  - `on: [push, pull_request, workflow_dispatch]`: Tự động kích hoạt khi đẩy code hoặc tạo PR, đồng thời cho phép chạy tay trên GitHub.
  - `defaults.run.working-directory: .`: Chỉ định chính xác thư mục chứa `pom.xml` tại gốc repository.
  - `actions/setup-java@v4` (`java-version: '17'`, `cache: maven`): Đảm bảo đúng phiên bản JDK 17 theo `maven.compiler.release` và rút ngắn thời gian tải dependency.
  - **Tách bước Smoke Gate nghiêm ngặt:** `mvn -B test -Ptestng -Dgroups=smoke` chạy không đặt `continue-on-error` để đảm bảo luồng cốt lõi luôn Pass 100%.
  - **Lưu trữ không ghi đè:** Sau mỗi profile Maven, sao chép `target/surefire-reports/*` vào `target/ci-reports/{testng-smoke,junit,testng-full,selenium}` trước khi `actions/upload-artifact@v4` (`if: always()`) tải toàn bộ báo cáo và thư mục `target/reports/` (ExtentReports + PNG screenshots) lên Artifacts.
  - **Xử lý Seeded Bugs trên CI:** Đặt `continue-on-error: true` cho 3 bước phát hiện bug (`junit`, `testng`, `selenium`) vì mã nguồn DEV trong `src/main/` là cố định theo đề bài và có 3 lỗi cố ý cần được ghi nhận trọn vẹn trong cùng một lần chạy CI.

### Giai đoạn 5: AI Code Review, Quyết định tiếp thu & Đối soát Bug thực tế
- **Nội dung AI Code Review & Quyết định tiếp thu của sinh viên:**
  1. *Tiếp thu:* Bổ sung `TestDataUtil` dùng timestamp + `AtomicInteger` để tránh đụng độ dữ liệu khi 2 test Selenium chạy sát nhau trong cùng 1ms.
  2. *Tiếp thu:* Đưa `TC_NG_02` (phát hiện Bug #2) vào group `regression` thay vì `smoke` để nhóm `smoke` (5 TC luồng cốt lõi) đạt 100% Pass phục vụ Smoke Gate trên CI.
  3. *Từ chối đề xuất sai quy định:* Không sửa mã nguồn `TicketPricingService.java`, `LoginServlet.java`, `shows.jsp` trong `src/main/` dù AI có thể đề xuất patch sửa bug — tuân thủ tuyệt đối nguyên tắc chỉ kiểm thử và báo cáo trung thực theo `BUSINESS_RULES.md`.
- **Các bug thực tế phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **BUG-01 — `TicketPricingService.java` (dòng 40–41) | Phát hiện bởi `TC_JU_17` (JUnit 5):**
     - *Vi phạm:* `BR-PRICE-03` — Mã `MEMBER10` giảm 10% trên `afterBulk` với mức giảm tối đa `MAX_CAP = 80.000 VNĐ`.
     - *Thực tế:* Code tính `promoDiscount = afterBulk * 0.10;` (quên `Math.min(..., PROMO_MEMBER_CAP)`). Với `ticketPrice = 150.000`, `quantity = 8` (`afterBulk = 1.020.000`), hệ thống trả về **`918.000`** thay vì **`940.000`**.
  2. **BUG-02 — `LoginServlet.java` (dòng 25–28) | Phát hiện bởi `TC_NG_02` (TestNG + Mockito):**
     - *Vi phạm:* `BR-AUTH-01` — Nếu người dùng đã đăng nhập (`session.getAttribute("currentUser") != null`) mà truy cập `GET /login`, hệ thống phải `sendRedirect("/shows")`.
     - *Thực tế:* `LoginServlet.doGet(...)` bỏ qua kiểm tra session và luôn forward thẳng về `/WEB-INF/views/login.jsp`.
  3. **BUG-03 — `shows.jsp` (dòng 84–85) | Phát hiện bởi `TC_SE_10` (Selenium POM):**
     - *Vi phạm:* `BR-SHOW-08` — Tìm kiếm trên giao diện phải lọc danh sách theo từ khóa `code`/`title`/`genre`.
     - *Thực tế:* Thẻ `<input id="search-input" name="q" .../>` đặt tên tham số là `q`, trong khi `ShowServlet.doGet(...)` đọc `req.getParameter("keyword")`. Khi tìm `"Dune"` trên UI, bảng vẫn hiển thị toàn bộ 5 suất chiếu thay vì 1 kết quả khớp.
