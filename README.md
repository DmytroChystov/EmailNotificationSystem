# 🚀 Lecture Starter Template

**Готовый базовый проект для Лекций 18-20**

Этот стартер экономит **30-40 минут** на каждой лекции! ⚡

---

## 📦 Что уже готово:

✅ **Spring Boot 3.2.2** с Java 21  
✅ **User Entity** (готовая модель)  
✅ **UserRepository** (JPA)  
✅ **H2 Database** (in-memory)  
✅ **Lombok** (для чистого кода)  
✅ **Validation** (для проверок)  
✅ **application.properties** (базовая конфигурация)  

---

## 🎯 Для каких лекций:

- **Лекция 18**: Email Sending
- **Лекция 19**: File Uploading
- **Лекция 20**: External API Integration

---

## 🚀 Как использовать:

### Шаг 1: Import проекта

**IntelliJ IDEA**:
```
1. File → Open
2. Выбрать папку lecture-starter-template
3. Подождать пока Maven загрузит зависимости (1-2 мин)
4. Готово! ✅
```

**Eclipse**:
```
1. File → Import → Maven → Existing Maven Projects
2. Выбрать папку lecture-starter-template
3. Finish
4. Готово! ✅
```

**VS Code**:
```
1. File → Open Folder
2. Выбрать lecture-starter-template
3. Java Extension Pack установит зависимости
4. Готово! ✅
```

---

### Шаг 2: Проверить что всё работает

**Запустить приложение**:
```bash
mvn spring-boot:run
```

Или через IDE: `Run LectureApplication.java`

**Должно появиться**:
```
✅ Lecture Starter Template is running!
📚 Ready for Lectures 18-20
🌐 H2 Console: http://localhost:8080/h2-console
```

**Проверить H2 Console**:
```
1. Открыть: http://localhost:8080/h2-console
2. JDBC URL: jdbc:h2:mem:lecturedb
3. Username: sa
4. Password: (оставить пустым)
5. Connect
6. Увидеть таблицу USERS ✅
```

---

## 📚 Что добавить на каждой лекции:

### Лекция 18: Email Sending

**Добавить в pom.xml**:
```xml
<!-- Email -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>

<!-- Thymeleaf (для email templates) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

**Добавить в application.properties**:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_APP_PASSWORD}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

app.mail.from=${MAIL_USERNAME}
app.mail.from-name=Lecture App
```

**Время**: 3 минуты ⚡

---

### Лекция 19: File Uploading

**Добавить в pom.xml**:
```xml
<!-- Image Processing -->
<dependency>
    <groupId>net.coobird</groupId>
    <artifactId>thumbnailator</artifactId>
    <version>0.4.19</version>
</dependency>

<!-- File Utilities -->
<dependency>
    <groupId>commons-io</groupId>
    <artifactId>commons-io</artifactId>
    <version>2.11.0</version>
</dependency>
```

**Добавить в application.properties**:
```properties
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=50MB

app.upload.directory=./uploads
app.upload.avatars=${app.upload.directory}/avatars
app.upload.documents=${app.upload.directory}/documents
app.upload.images=${app.upload.directory}/images
```

**Время**: 3 минуты ⚡

---

### Лекция 20: External API Integration

**Добавить в pom.xml**:
```xml
<!-- WebClient (Reactive) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>

<!-- Cache -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>

<!-- Resilience4j (Retry) -->
<dependency>
    <groupId>io.github.resilience4j</groupId>
    <artifactId>resilience4j-spring-boot2</artifactId>
    <version>2.0.2</version>
</dependency>
```

**Добавить в application.properties**:
```properties
openweather.api.url=https://api.openweathermap.org/data/2.5
openweather.api.key=${OPENWEATHER_API_KEY}

spring.cache.cache-names=weather,currency,github
spring.cache.caffeine.spec=maximumSize=1000,expireAfterWrite=600s
```

**Время**: 3 минуты ⚡

---

## 📁 Структура проекта:

```
lecture-starter-template/
├── pom.xml                          ← Maven конфигурация
├── .gitignore                       ← Git ignore file
├── README.md                        ← Эта инструкция
│
└── src/main/
    ├── java/com/example/lectureapp/
    │   ├── LectureApplication.java  ← Главный класс
    │   ├── entity/
    │   │   └── User.java            ← Готовая User entity
    │   ├── repository/
    │   │   └── UserRepository.java  ← Готовый repository
    │   └── config/                  ← Папка для конфигураций
    │
    └── resources/
        └── application.properties   ← Базовая конфигурация
```

---

## 🎯 Преимущества стартера:

| Без стартера | Со стартером |
|--------------|--------------|
| 40-45 минут setup | 5-6 минут setup |
| Возможны ошибки | Всё уже готово |
| Разная база у студентов | Единообразие |
| Фокус на рутине | Фокус на теме лекции |

**Экономия времени: 35 минут на лекцию!** ⚡

---

## 🔧 Troubleshooting:

### Maven не загружает зависимости
```bash
# Выполнить в корне проекта:
mvn clean install
```

### H2 Console не открывается
```
Проверить что приложение запущено:
http://localhost:8080/h2-console
```

### Ошибка компиляции
```
1. File → Invalidate Caches / Restart (IntelliJ)
2. Или: mvn clean compile
```

---

## 💡 Советы:

1. **Импортируй проект** перед лекцией (1-2 мин на загрузку)
2. **Запусти один раз** чтобы убедиться что всё работает
3. **Открой H2 Console** чтобы видеть таблицу USERS
4. **Добавляй dependencies** только когда преподаватель скажет

---

## ✅ Checklist перед лекцией:

- [ ] Проект импортирован в IDE
- [ ] Maven загрузил все зависимости
- [ ] Приложение запускается
- [ ] H2 Console открывается
- [ ] Таблица USERS видна в БД

**Готово! Можно начинать лекцию!** 🚀

---

## 📞 Поддержка:

Если что-то не работает - спроси преподавателя! 

---

**Lecture Starter Template v1.0**  
Создано для экономии времени студентов 💙
