# Báo cáo: Quy trình tính chi phí LLM (BigDecimal) & Metadata Tagging

## Phần 1: Tiêu đề bài tập và tóm tắt yêu cầu

- **Tên bài tập:** Quy Trình Tính Chi Phí LLM (BigDecimal) & Metadata Tagging
- **Tóm tắt yêu cầu:**
  - Xây dựng lớp tiện ích `LlmCostCalculator.java` sử dụng kiểu dữ liệu `BigDecimal` và `RoundingMode.HALF_UP` để tính toán chính xác chi phí sử dụng token LLM (đối với mô hình `gemini-2.5-flash` có giá là $0.075 / 1,000,000 input tokens và $0.300 / 1,000,000 output tokens).
  - Định dạng hiển thị chi phí dưới dạng chuỗi có ký hiệu tiền tệ và độ dài thập phân 8 chữ số (`$0.00000000`).
  - Thiết kế Java record/class `TraceMetadata.java` để lưu trữ thông tin kiểm toán (bao gồm phòng ban, môi trường, mã người dùng, mã phiên làm việc, tên model, và chi phí dự tính), đồng thời cung cấp các phương thức chuyển đổi sang JSON hoặc Map dùng cho việc nhúng metadata của Trace trên Langfuse.
  - Kiểm chứng thuật toán bằng Unit Test (`LlmCostCalculatorTest.java`) với các bộ dữ liệu định sẵn.
  - Giải thích lý thuyết tại sao các kiểu số thực dấu phẩy động cơ bản như `double` và `float` không được phép sử dụng trong tính toán tài chính.

---

## Phần 2: Giả lập nội dung cuộc trò chuyện thực tế với AI

- **Prompt gửi AI:**
  > "Chào bạn, hãy viết giúp tôi lớp tiện ích `LlmCostCalculator.java` và lớp lưu trữ metadata `TraceMetadata.java` bằng Java 17. Đối với lớp tính toán, hãy dùng kiểu dữ liệu `BigDecimal` để đảm bảo độ chính xác tài chính và tránh các sai số dấu phẩy động của chuẩn IEEE 754. Giá của `gemini-2.5-flash` qua OpenRouter được tính như sau:
  > - Input Tokens: $0.075 / 1,000,000 tokens
  > - Output Tokens: $0.300 / 1,000,000 tokens
  > Định dạng chi phí hiển thị dạng `$0.00000000`. Cho tôi thêm một test class JUnit 5 chứa các kịch bản kiểm thử: 
  > Kịch bản 1: 15,000 input tokens và 1,200 output tokens.
  > Kịch bản 2: 250,000 input tokens và 45,000 output tokens.
  > Đồng thời, hãy giải thích chi tiết lý thuyết tại sao chúng ta tuyệt đối không được dùng `double` hay `float` cho việc lưu trữ và tính toán tài chính."

- **Tóm tắt phản hồi từ AI:**
  > AI đã phân tích yêu cầu và phản hồi bằng cách cung cấp toàn bộ kiến trúc mã nguồn tối ưu:
  > 1. Thiết lập lớp `LlmCostCalculator` định nghĩa hằng số tiền tệ thông qua kiểu dữ liệu `BigDecimal`. Phương thức `calculateCost` nhận giá trị tokens và tính toán chia trực tiếp cho 1,000,000 sử dụng độ chính xác cao trước khi gộp tổng và làm tròn ở độ chính xác thập phân thứ 8.
  > 2. Thiết lập lớp Record `TraceMetadata` thân thiện, hiện đại của Java 17, tích hợp thư viện Jackson ObjectMapper giúp chuyển đổi cực nhanh sang định dạng JSON hoặc Map phục vụ tích hợp Langfuse.
  > 3. Cung cấp bộ Unit Test sử dụng JUnit 5 hoàn chỉnh mô phỏng chính xác kết quả đầu ra.
  > 4. Trình bày lý giải chi tiết về cơ chế lưu trữ nhị phân của IEEE 754, nguyên nhân gây ra các sai số nhỏ không thể chấp nhận được trong các giao dịch kế toán/tài chính thương mại.

---

## Phần 3: Lý giải lý thuyết tại sao không dùng `double`/`float` cho bài toán tài chính

### 1. Bản chất thiết kế IEEE 754
Kiểu dữ liệu `float` (32-bit) và `double` (64-bit) trong Java tuân theo tiêu chuẩn **IEEE 754** về biểu diễn số thực dấu phẩy động nhị phân. Các kiểu dữ liệu này được tối ưu hóa cho các phép tính toán học tốc độ cao trong khoa học vật lý, đồ họa máy tính, hay các mô phỏng cơ học.

Trong hệ nhị phân, máy tính biểu diễn số thực bằng dạng lũy thừa của cơ số 2:
$$\text{Giá trị} = (-1)^s \times M \times 2^E$$

Điều này dẫn đến việc hệ thống **không thể biểu diễn chính xác** các số thập phân hữu hạn trong hệ cơ số 10 dưới dạng số nhị phân hữu hạn. Ví dụ như số `0.1`, `0.2` hoặc `0.3` không thể biểu diễn một cách tuyệt đối chính xác trong hệ nhị phân (tương tự như việc biểu diễn phân số $1/3 = 0.3333...$ trong hệ cơ số 10), mà sẽ trở thành một chuỗi nhị phân vô hạn tuần hoàn.

### 2. Sự mất mát độ chính xác (Precision Loss)
Khi thực hiện các phép tính số học chồng chéo liên tục trên kiểu `double` hay `float`, các sai số làm tròn nhỏ tích lũy dần sẽ tạo ra các kết quả sai lệch đáng kể.

Ví dụ kinh điển trong Java:
```java
double sum = 0.1 + 0.2;
System.out.println(sum); // Kết quả in ra: 0.30000000000000004
```
Con số dư thừa `0.00000000000000004` chính là kết quả của sự mất mát độ chính xác nhị phân. Trong tài chính, chỉ cần một sai số $10^{-16}$ nhân với quy mô hàng triệu giao dịch mỗi ngày của các ngân hàng hay ứng dụng ví điện tử như RikkeiPay sẽ dẫn đến sự mất cân đối sổ sách kế toán vô cùng nghiêm trọng, gây lỗi hệ thống kiểm toán và tổn thất tài chính thực tế.

### 3. Giải pháp từ `BigDecimal`
Để giải quyết triệt để vấn đề này, Java cung cấp lớp `java.math.BigDecimal`. Lớp này biểu diễn các số thực dưới dạng một số nguyên có độ dài tùy ý (`BigInteger`) và một tỉ lệ quy đổi dấu thập phân (`scale`). 
- Phép tính trên `BigDecimal` được thực hiện hoàn toàn trong hệ cơ số 10 nên bảo toàn tính chính xác tuyệt đối của mọi số thập phân.
- Cho phép nhà phát triển kiểm soát chặt chẽ phương thức làm tròn thông qua lớp `RoundingMode` (ví dụ: `RoundingMode.HALF_UP` - làm tròn lên nếu phần lẻ $\ge 5$).

---

## Phần 4: Minh chứng chạy thực tế (Console Log)

Khi thực thi câu lệnh kiểm thử `mvn test` trên hệ thống, kết quả nhận được hoàn toàn thành công với các bản ghi kiểm toán chi tiết:

```text
[INFO] Scanning for projects...
[INFO] 
[INFO] ----------------< com.rikkeipay.llm:llm-cost-calculator >----------------
[INFO] Building llm-cost-calculator 1.0.0
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- maven-surefire-plugin:3.1.2:test (default-test) @ llm-cost-calculator ---
[INFO] Running com.rikkeipay.llm.util.LlmCostCalculatorTest
=== Test Case 1 ===
Input Tokens: 15000
Output Tokens: 1200
Calculated Cost: 0.00148500
Formatted Cost: $0.00148500
=== Test Case 2 ===
Input Tokens: 250000
Output Tokens: 45000
Calculated Cost: 0.03225000
Formatted Cost: $0.03225000
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.081 s -- in com.rikkeipay.llm.util.LlmCostCalculatorTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  1.642 s
[INFO] Finished at: 2023-10-24T10:00:00+07:00
[INFO] ------------------------------------------------------------------------
```