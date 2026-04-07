# Thread Practice Course

Tài liệu này đi cùng với các class trong `src/main/java/com/example/threadpractice/lesson`.
Mục tiêu là học Thread theo kiểu thực hành: đọc lý thuyết ngắn, dự đoán output, chạy code, rồi so sánh kết quả.

## Cách học để hiểu nhanh

1. Mở class bài học tương ứng.
2. Đọc comment trong code trước khi chạy.
3. Dự đoán log sẽ in theo thứ tự nào.
4. Chạy class và đối chiếu với dự đoán.
5. Sửa một vài dòng nhỏ rồi chạy lại để thấy hành vi thay đổi.

Nếu bạn học thread mà chỉ đọc lý thuyết, bạn sẽ nhớ rất kém.
Nếu bạn tự dự đoán, tự chạy, tự sai, bạn sẽ nhớ rất lâu.

## Cách chạy từng bài

Bạn có thể chạy từng `main` trong IDE, hoặc dùng Maven để compile trước:

```powershell
./mvnw.cmd -q -DskipTests compile
```

Class tổng hợp:
- `com.example.threadpractice.lesson.ThreadCourseGuide`

Thư mục bài học:
- `src/main/java/com/example/threadpractice/lesson`

## Lộ trình học

1. Lesson 01: `run()` và `start()`
2. Lesson 02: `join()`, `sleep()`, và lock
3. Lesson 03: race condition
4. Lesson 04: `volatile`
5. Lesson 05: `wait()` / `notifyAll()`
6. Lesson 06: deadlock
7. Lesson 07: `ExecutorService`
8. Lesson 08: `CountDownLatch` và `Semaphore`
9. Lesson 09: `park()`, `wait()`, va `yield()`

---

## Lesson 01: `run()` và `start()`

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson01RunVsStart.java`

### Mục tiêu

Hiểu sự khác nhau giữa:
- Gọi `thread.run()`
- Gọi `thread.start()`

Đây là bài học quan trọng nhất cho người mới học thread.
Rất nhiều bạn tạo `new Thread(...)` rồi tưởng rằng đã có đa luồng.
Thực tế không phải.

### Lý thuyết cần nhớ

`run()` là một method bình thường.
Nếu bạn gọi `run()` trực tiếp, code bên trong sẽ chạy trên thread hiện tại.

`start()` mới là lệnh báo cho JVM:
"Hãy tạo một luồng thực thi mới và chạy `run()` trong luồng đó."

Nói ngắn gọn:
- `run()` = gọi hàm bình thường
- `start()` = khởi động thread mới

### Bạn sẽ thấy gì khi chạy

Phần 1 trong bài học gọi `run()`.
Dù log có vẻ tên thread là `run-thread-A` hoặc `run-thread-B`, phần code bên trong vẫn chạy trên `main`.

Phần 2 gọi `start()`.
Lúc này JVM tạo thread mới, nên log sẽ được in bởi `start-thread-A` và `start-thread-B`.
Thứ tự output có thể thay đổi ở mỗi lần chạy.

### Điều cần quan sát

- Tên thread trong log có phải `main` hay không
- Hai công việc có chạy xen kẽ hay chạy tuần tự
- Tại sao `join()` cần thiết để `main` chờ thread con xong

### Câu hỏi tự kiểm tra

1. Vì sao `run()` không tạo thread mới?
2. Vì sao khi dùng `start()`, thứ tự log không ổn định?
3. Nếu bỏ `join()`, điều gì có thể xảy ra?

### Bài tập nhỏ

- Comment phần `start()`, chỉ chạy phần `run()`
- Ghi lại output
- Sau đó đổi lại, chỉ chạy phần `start()`
- So sánh 2 output

---

## Lesson 02: `join()`, `sleep()`, và lock

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson02JoinAndSleep.java`

### Mục tiêu

Hiểu 3 ý quan trọng:
- `join()` để chờ thread khác hoàn thành
- `sleep()` chỉ tạm dừng thread hiện tại
- `sleep()` không nhả lock

### Lý thuyết cần nhớ

`join()` làm cho thread gọi nó bị chờ đến khi thread kia kết thúc.

`Thread.sleep(3000)` chỉ có nghĩa:
"Thread hiện tại tạm dừng 3 giây."

Nhiệm vụ của `sleep()` không phải là đồng bộ thread.
Nó không tự động nhả monitor lock trong `synchronized`.

### Tình huống trong bài

`thread1` vào `synchronized(lock)` trước.
Sau đó nó `sleep(3000)`.
Trong lúc đó, `thread2` cũng muốn vào cùng block synchronized.

Kết quả:
- `thread2` bị chặn
- Lý do: `thread1` vẫn đang giữ lock dù đang ngủ

### Điều cần quan sát

- Log nào xuất hiện trước
- Log "Thread 2 đang cố gắng vào synchronized block..." xuất hiện nhưng chưa vào được ngay
- `main` bị dừng ở `join()` cho đến khi hai thread xong

### Hiểu đúng vấn đề

Người mới học hay nghĩ:
"Thread 1 ngủ rồi, vậy chắc nó đã nhả lock."

Điều đó sai.
`sleep()` và cơ chế lock là hai vấn đề khác nhau.

### Câu hỏi tự kiểm tra

1. Vì sao `thread2` không vào được synchronized block ngay?
2. `sleep()` có giải phóng monitor lock không?
3. `join()` khác gì với `sleep()`?

---

## Lesson 03: Race condition

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson03RaceCondition.java`

### Mục tiêu

Hiểu race condition là gì, và tại sao shared state nguy hiểm.

### Race condition là gì

Race condition xảy ra khi:
- Nhiều thread cùng truy cập và sửa cùng một dữ liệu
- Thứ tự chạy của chúng không dự đoán được
- Kết quả cuối cùng phụ thuộc vào timing

Đây là lý do bug về thread rất khó debug:
Nó có thể đúng 10 lần, sai lần thứ 11.

### Vì sao `counter++` không an toàn

`counter++` trong Java không phải một bước duy nhất.
Nó gồm:
1. Đọc giá trị hiện tại
2. Cộng thêm 1
3. Ghi giá trị mới

Nếu hai thread cùng đọc cùng một giá trị trước khi ghi lại, một lần tăng sẽ bị mất.

### Bài học này có 3 phần

#### Phần 1: `unsafeCounter`

Hai thread cùng tăng biến thường.
Kết quả thực tế thường nhỏ hơn `200000`.

#### Phần 2: `synchronizedCounter`

Mỗi lần tăng được đưa vào block `synchronized`.
Lúc này chỉ có một thread được tăng tại một thời điểm.
Kết quả đúng.

#### Phần 3: `AtomicInteger`

Dùng `AtomicInteger.incrementAndGet()`.
Đây là cách thread-safe gọn và phổ biến cho các thao tác atomic đơn giản.

### Điều cần quan sát

- Chạy lại bài này nhiều lần
- Xem `unsafeCounter` có thể sai khác nhau ở mỗi lần
- So sánh tính dễ đọc giữa `synchronized` và `AtomicInteger`

### Câu hỏi tự kiểm tra

1. Vì sao `counter++` không atomic?
2. Khi nào nên dùng `synchronized`?
3. Khi nào nên dùng `AtomicInteger`?

### Bài tập nhỏ

- Đổi `100_000` thành `1_000_000`
- Chạy lại nhiều lần
- Xem sai lệch có tăng lên không

---

## Lesson 04: `volatile`

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson04VolatileStop.java`

### Mục tiêu

Hiểu `volatile` giải quyết bài toán visibility, không giải quyết atomicity.

### Visibility là gì

Mỗi thread có thể giữ một cách nhìn riêng về dữ liệu trong bộ nhớ.
Nếu một thread sửa biến, thread khác có thể chưa thấy ngay giá trị mới.

`volatile` nói với JVM rằng:
- Đọc trực tiếp giá trị mới hơn
- Ghi ra theo cách để thread khác nhìn thấy

### Tình huống trong bài

Worker chạy vòng lặp:

```java
while (running) {
    ...
}
```

Main đợi một lúc rồi đặt:

```java
running = false;
```

Nếu `running` là `volatile`, worker có thể thấy đổi tương đối ổn định và dừng lại.

### Điều quan trọng

`volatile` không biến:

```java
counter++
```

thành atomic.

Nó chỉ phù hợp cho:
- flag bật/tắt
- trạng thái đơn giản
- đọc/ghi độc lập

### Câu hỏi tự kiểm tra

1. `volatile` xử lý vấn đề gì?
2. Tại sao `volatile int counter` vẫn có thể bị race condition?
3. Khi nào dùng `volatile boolean running` là hợp lý?

---

## Lesson 05: `wait()` / `notifyAll()`

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson05WaitNotify.java`

### Mục tiêu

Học cách các thread phối hợp với nhau thay vì chỉ tranh chấp CPU.

### Bài toán

Ta có `SingleItemBuffer`, chỉ chứa được 1 giá trị.

- Producer thêm dữ liệu vào buffer
- Consumer lấy dữ liệu ra

Nếu:
- Buffer đầy, producer phải đợi
- Buffer rỗng, consumer phải đợi

### Lý thuyết cần nhớ

`wait()`:
- Gọi trong synchronized context
- Thread tạm dừng và nhả monitor lock
- Chờ tới khi có thread khác `notify()` hoặc `notifyAll()`

`notifyAll()`:
- Đánh thức các thread đang đợi trên cùng monitor
- Không có nghĩa là thread được chạy ngay lập tức
- Chúng còn phải tranh lại lock

### Vì sao dùng `while` thay vì `if`

Đây là kỷ luật rất quan trọng.

Sau khi `wait()` trở lại, thread cần kiểm tra điều kiện một lần nữa.
Lý do:
- Có thể bị đánh thức nhầm
- Có thể thread khác đã thay đổi trạng thái trước nó

Vì vậy mẫu đúng là:

```java
while (điềuKiệnChưaĐúng) {
    wait();
}
```

Không dùng:

```java
if (điềuKiệnChưaĐúng) {
    wait();
}
```

### Điều cần quan sát

- Lúc nào producer đợi
- Lúc nào consumer đợi
- Sau `notifyAll()`, thread nào vào được tiếp còn tùy timing

### Câu hỏi tự kiểm tra

1. Tại sao `wait()` phải nằm trong synchronized block hoặc synchronized method?
2. Tại sao nên dùng `notifyAll()` thay vì `notify()` khi mới học?
3. Vì sao phải dùng `while`?

---

## Lesson 06: Deadlock

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson06DeadlockDemo.java`

### Mục tiêu

Hiểu deadlock là gì, và cách tránh nó.

### Deadlock là gì

Deadlock xảy ra khi:
- Thread A giữ resource 1 và chờ resource 2
- Thread B giữ resource 2 và chờ resource 1
- Cả hai chờ nhau vô hạn

Chương trình không crash, nhưng không tiến thêm được.

### Bài học này có 2 phần

#### Phần an toàn: `safeLockOrdering()`

Cả hai thread đều lấy lock theo cùng thứ tự:
1. lockA
2. lockB

Vậy nên không bị deadlock.

#### Phần nguy hiểm: `deadlockThatHangs()`

`t1` lấy `lockA` rồi đợi `lockB`.
`t2` lấy `lockB` rồi đợi `lockA`.

Nếu timing phù hợp, chương trình treo.

### Quy tắc nhớ nhanh để tránh deadlock

Nếu cần lấy nhiều lock:
- Luôn lấy theo cùng một thứ tự ở mọi nơi trong hệ thống

Ví dụ:
- Lúc nào cũng lock `accountLowId` trước
- Rồi mới lock `accountHighId`

### Câu hỏi tự kiểm tra

1. Deadlock khác race condition ở điểm nào?
2. Tại sao lock ordering giải quyết được deadlock?
3. Vì sao bài deadlock thường khó tái hiện ổn định?

### Chú ý

Không nên vô tình bỏ comment phần deadlock rồi quên tắt chương trình.
Nếu mở nó, hãy sẵn sàng dừng process bằng IDE hoặc terminal.

---

## Lesson 07: `ExecutorService`

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson07ExecutorServiceDemo.java`

### Mục tiêu

Hiểu tại sao trong ứng dụng thực tế, ta ít khi tạo `new Thread(...)` hàng loạt.

### Vấn đề của việc tạo thread thủ công

Nếu mỗi task tạo một `Thread` mới:
- Tốn chi phí tạo thread
- Khó quản lý số lượng thread
- Dễ tạo quá nhiều thread làm lãng phí tài nguyên

### `ExecutorService` giải quyết gì

Nó cung cấp thread pool:
- Tạo sẵn một nhóm thread
- Tái sử dụng chúng cho nhiều task
- Quản lý vòng đời tập trung

### Bài học này minh họa

- Tạo fixed thread pool có 3 thread
- Gửi 5 task vào pool
- Mỗi task sleep 1 giây rồi trả kết quả
- Dùng `Future` để lấy kết quả

### Điều cần quan sát

- Chỉ có tối đa 3 task chạy cùng lúc
- 2 task còn lại phải đợi thread rảnh
- `future.get()` sẽ chờ đến khi task có kết quả

### `shutdown()` và `awaitTermination()`

`shutdown()`:
- Không nhận task mới nữa
- Các task đang chạy vẫn tiếp tục

`awaitTermination()`:
- Chờ một khoảng thời gian để pool tắt gọn gàng

Nếu vẫn chưa dừng, có thể cần `shutdownNow()`.

### Câu hỏi tự kiểm tra

1. Tại sao thread pool tốt hơn tạo thread thủ công?
2. `submit()` hay `invokeAll()` dùng trong tình huống nào?
3. `Future.get()` có tính chất gì?

---

## Lesson 08: `CountDownLatch` và `Semaphore`

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson08Synchronizers.java`

### Mục tiêu

Làm quen với 2 công cụ đồng bộ rất phổ biến.

### Phần 1: `CountDownLatch`

Dùng khi:
- Một thread cần chờ nhiều thread khác xong việc

Trong bài học:
- `main` chờ 3 worker
- Mỗi worker xong việc sẽ `countDown()`
- Khi count về 0, `main` mới đi tiếp

Nhớ nhanh:
- Một lần đếm từ N về 0
- Thường dùng cho "chờ khởi tạo xong", "chờ batch xong"

### Phần 2: `Semaphore`

Dùng khi:
- Bạn muốn giới hạn số lượng thread được vào cùng một khu vực tại một thời điểm

Trong bài học:
- Semaphore có 2 permit
- Có 5 worker cùng muốn vào critical section
- Chỉ tối đa 2 worker được vào cùng lúc

Nhớ nhanh:
- `acquire()` = xin quyền vào
- `release()` = trả quyền ra

### Câu hỏi tự kiểm tra

1. `CountDownLatch` khác `join()` ở điểm nào?
2. `Semaphore(1)` gần với khái niệm nào?
3. Vì sao cần `release()` trong `finally`?

---

## Lesson 09: `park()`, `wait()`, va `yield()`

File:
- `src/main/java/com/example/threadpractice/lesson/Lesson09ParkWaitYield.java`

### Muc tieu

Phan biet 3 cong cu de bi nham lan:
- `Object.wait()`
- `LockSupport.park()`
- `Thread.yield()`

Ca 3 deu lien quan den viec "doi" hoac "nhuong CPU", nhung ban chat rat khac nhau.

### Y chinh can nho

`wait()`:
- phai goi khi dang giu monitor cua object
- se nha monitor lock khi cho
- thuong di cung `notify()` hoac `notifyAll()`

`park()`:
- khong can `synchronized`
- dua tren co che permit noi bo cua thread
- khong tu dong nha monitor lock dang giu

`yield()`:
- chi la mot goi y cho scheduler
- khong dam bao thread khac se chay
- khong co y nghia dong bo du lieu

### Phan 1: `wait()` nha monitor lock

Trong phan nay:
- `wait-thread` vao `synchronized(monitor)`
- sau do goi `monitor.wait(...)`

Diem quan trong:
- ngay khi `wait()` bat dau cho, no nha monitor lock
- vi vay thread khac co the vao cung `synchronized(monitor)`

Day la diem khac nhau cot loi giua `wait()` va `sleep()`.
`sleep()` khong nha lock, con `wait()` thi co.

### Phan 2: `park()` khong nha monitor lock

Trong phan nay:
- `park-thread` vao `synchronized(monitor)`
- sau do goi `LockSupport.parkNanos(...)`

Diem quan trong:
- thread bi park, nhung van giu monitor lock
- thread khac muon vao cung monitor se bi chan

Rat nhieu nguoi nham o day:
"Thread da dung cho roi thi chac lock cung duoc nha."

Sai. Viec thread dang cho va viec lock co duoc nha hay khong la hai chuyen khac nhau.

### Phan 3: `yield()` chi la goi y

`Thread.yield()` khong phai cong cu dong bo.
No khong giong:
- `wait()`
- `park()`
- `sleep()`

No chi noi voi scheduler:
"Neu hop ly thi cho thread khac chay truoc mot chut."

Nhung scheduler co the:
- chap nhan goi y
- hoac bo qua hoan toan

Vi vay:
- khong dung `yield()` de sua race condition
- khong dung `yield()` de cho trang thai
- khong dung `yield()` nhu co che dieu phoi dang tin cay

### Khi nao dung tung cai

`wait()` phu hop khi:
- ban dang dung monitor-based coordination
- co dieu kien cho ro rang
- co thread khac `notify()` hoac `notifyAll()`

`park()` phu hop khi:
- ban viet co che dong bo muc thap hon
- ban lam viec voi lock/framework/concurrency utility
- ban can block/unblock thread theo kieu permit

`yield()` hiem khi can trong code ung dung binh thuong.
Neu ban dinh dung `yield()` de "fix timing", gan nhu chac chan thiet ke dang co van de.

### So sanh nhanh

`wait()`:
- can monitor
- nha monitor lock
- can kiem tra dieu kien bang `while`

`park()`:
- khong can monitor
- khong nha lock dang giu
- thuong di cung `unpark()`

`yield()`:
- khong block chat che
- khong nha lock
- khong co dam bao hanh vi

### Cau hoi tu kiem tra

1. Vi sao `wait()` cho phep thread khac vao cung monitor, con `park()` thi khong?
2. Vi sao `yield()` khong dang tin de dieu phoi thu tu chay?
3. Khi nao nen nghi toi `park()` thay vi `wait()`?
4. Neu mot thread dang o trong `synchronized` roi goi `park()`, chuyen gi xay ra voi monitor lock?

### Bai tap nho

1. Doi `parkNanos` thanh `park()` roi dung `LockSupport.unpark(thread)` de danh thuc.
2. Bo `notifyAll()` trong phan `wait()` va quan sat thread se cho the nao.
3. Chay phan `yield()` nhieu lan de thay output khong on dinh.

---

## Tổng kết kiến thức

Sau 9 bai nay, ban can nho chac:

- `run()` không tạo thread mới, `start()` mới tạo
- `sleep()` không nhả lock
- Shared mutable state dễ gây race condition
- `volatile` giải quyết visibility, không giải quyết atomicity
- `wait()` / `notifyAll()` là cơ chế phối hợp cơ bản
- `park()` va `wait()` deu co the lam thread cho, nhung khac nhau o lock va co che danh thuc
- `yield()` chi la mot goi y scheduler, khong phai cong cu dong bo
- Deadlock xảy ra khi lock theo thứ tự không nhất quán
- `ExecutorService` là cách thực tế hơn để chạy nhiều task
- `CountDownLatch` và `Semaphore` là công cụ đồng bộ rất hữu ích

## Cách tự luyện tiếp

1. Chạy lại từng bài và viết ra dự đoán output trước.
2. Tự sửa code để tạo bug, rồi tự giải thích bug đó.
3. Thử viết lại mỗi bài mà không nhìn code mẫu.
4. Sau khi quen, học tiếp:
- `ReentrantLock`
- `Condition`
- `BlockingQueue`
- `CompletableFuture`
- Structured concurrency

## Gợi ý bài tập mở rộng

1. Viết bài producer-consumer bằng `BlockingQueue` để so sánh với `wait()` / `notifyAll()`.
2. Viết demo `interrupt()` để học cách dừng thread đúng cách.
3. Viết bài transfer tiền giữa 2 account để luyện deadlock.
4. Viết benchmark nhỏ so sánh `AtomicInteger` và `synchronized`.
