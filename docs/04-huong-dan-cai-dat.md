# Hướng Dẫn Cài Đặt - Task Manager Java Desktop

## Yêu Cầu Tiên Quyết

| Phần mềm | Phiên bản tối thiểu | Kiểm tra |
|----------|---------------------|----------|
| Java JDK | 17+ | `java -version` |
| Apache Maven | 3.6+ | `mvn -version` |
| Git | 2.x | `git --version` |

### Cài đặt Java 17
```bash
# Windows - tải từ adoptium.net hoặc dùng winget
winget install EclipseAdoptium.Temurin.17.JDK

# Kiểm tra
java -version
# openjdk 17.x.x
```

### Cài đặt Maven
```bash
# Windows - dùng winget hoặc chocolatey
winget install Apache.Maven

# Hoặc tải từ https://maven.apache.org/download.cgi
# Giải nén và thêm bin/ vào PATH

# Kiểm tra
mvn -version
```

---

## Các Bước Cài Đặt

### 1. Clone dự án
```bash
git clone <repository-url>
cd task-management-system-with-priority-java
```

### 2. Build dự án
```bash
# Compile
mvn clean compile

# Tạo fat JAR (bao gồm tất cả dependencies)
mvn package
```

### 3. Chạy ứng dụng

**Cách 1: Chạy từ JAR** (khuyến nghị)
```bash
java -jar target/task-manager.jar
```

**Cách 2: Chạy qua Maven**
```bash
mvn exec:java -Dexec.mainClass="com.taskmanager.App"
```

---

## Cấu Trúc Dự Án

```
task-management-system-with-priority-java/
├── pom.xml                          # Maven configuration
├── database.sqlite                  # SQLite database (tự tạo khi chạy)
├── docs/                            # Tài liệu tiếng Việt
│   ├── 01-nhat-ky-xay-dung.md
│   ├── 02-kien-truc-adr.md
│   ├── ...
│   └── 10-tong-quan-du-an.md
└── src/main/java/com/taskmanager/
    ├── App.java                     # Entry point
    ├── model/
    │   └── Task.java                # Task model
    ├── database/
    │   ├── DatabaseManager.java     # SQLite connection (singleton)
    │   └── TaskDAO.java             # CRUD operations
    └── ui/
        ├── MainFrame.java           # Main window
        ├── TaskFormDialog.java      # Create/Edit dialog
        ├── TaskListPanel.java       # Task list container
        ├── TaskItemPanel.java       # Individual task card
        └── FilterSortPanel.java     # Filter/Sort controls
```

---

## Biến Môi Trường

| Biến | Mô tả | Giá trị mặc định |
|------|--------|------------------|
| `JAVA_HOME` | Đường dẫn Java JDK | (theo hệ thống) |
| `user.dir` | Thư mục chạy app (nơi tạo database.sqlite) | Current directory |

> **Lưu ý**: File `database.sqlite` được tạo tự động trong thư mục hiện tại khi chạy ứng dụng lần đầu.

---

## Xử Lý Lỗi Thường Gặp

### 1. "java is not recognized"
```bash
# Kiểm tra JAVA_HOME
echo %JAVA_HOME%
# Thêm Java vào PATH nếu chưa có
```

### 2. "mvn is not recognized"
```bash
# Cài Maven và thêm vào PATH
# Hoặc dùng Maven Wrapper (nếu có)
./mvnw package
```

### 3. SLF4J warning khi chạy
```
SLF4J: Failed to load class "org.slf4j.impl.StaticLoggerBinder"
```
> Đây là cảnh báo không ảnh hưởng chức năng. SQLite JDBC sử dụng SLF4J nhưng không cần thiết cho ứng dụng này.

### 4. Database errors
```bash
# Xóa database cũ để tạo lại
del database.sqlite
java -jar target/task-manager.jar
```
