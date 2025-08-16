# Email Service

This is a simple **Email Service** built with **Spring Boot**.  
It provides REST API endpoints to send emails and is protected using an API key.

---

## 🚀 Features
- Send emails (notifications, alerts, etc.).
- Protect endpoints with API Key authentication.
- Swagger UI for testing APIs.
- Dockerized for deployment.

---

## 🛠️ Tech Stack
- **Java 21**
- **Spring Boot 3**
- **Swagger / OpenAPI**
- **Docker**
- **Maven**

---

## 📂 Project Structure
```
src/main/java/com/urutare/emailservice/
├── controller/       # REST controllers
├── dto/              # Data Transfer Objects
├── security/         # API Key filter and security config
├── service/          # Business logic for sending emails
└── EmailServiceApp   # Main Spring Boot application
```

---

## ⚙️ Configuration

### 1. Environment Variables
Set the following in your `application.properties` or environment:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

app.api.key=your-secret-api-key
```

> ⚠️ If using Gmail, enable **App Passwords** or use another SMTP provider.

---

### 2. API Key Authentication
All requests to `/api/v1/email-service/**` require an API Key.  
Pass it in the header:

```
X-API-KEY: your-secret-api-key
```

---

## 📖 API Documentation

Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

### Example Endpoints

#### ✅ Send Email
```
POST /api/v1/email-service/send
```

Request Body:
```json
{
  "to": "recipient@example.com",
  "subject": "Hello",
  "body": "This is a test email."
}
```

Response:
```json
{
  "status": "success",
  "message": "Email sent successfully"
}
```

---

## 🐳 Docker Setup

### 1. Build Image
```bash
docker build -t urutare/email-service .
```

### 2. Run Container
```bash
docker run -d -p 8080:8080   -e SPRING_MAIL_USERNAME=your-email@gmail.com   -e SPRING_MAIL_PASSWORD=your-app-password   -e APP_API_KEY=your-secret-api-key   urutare/email-service
```

---

## 🧪 Testing with Swagger

When Swagger is open, you will see a field to enter your API Key.  
Enter it as:

```
X-API-KEY: your-secret-api-key
```

Then you can call all secured endpoints directly from Swagger.

---

## 👨‍💻 Development

Run locally with:
```bash
./mvnw spring-boot:run
```

Or run tests:
```bash
./mvnw test
```

---

## 📜 License
This project is licensed under the MIT License.
