📝 ToDo REST API (Spring Boot + JWT + RBAC)

A secure and scalable ToDo REST API built using Spring Boot and Spring Security.  
This project demonstrates authentication, authorization, and clean backend architecture practices.

---

🚀 Features

- 🔐 JWT Authentication (Access + Refresh Tokens)
- 👤 Role-Based Access Control (RBAC)
- 📌 Create, Update, Delete, and Manage Tasks
- 🔄 Token Refresh Mechanism
- 🛡️ Secure API Endpoints with Spring Security
- 🧱 Clean Layered Architecture (Controller → Service → Repository)

---

🛠️ Tech Stack

- **Backend:** Spring Boot
- **Security:** Spring Security + JWT
- **Database:** MySQL / PostgreSQL
- **ORM:** Spring Data JPA (Hibernate)
- **Build Tool:** Maven
- **Tools:** Postman, Git

---

⚙️ API Endpoints

| Method | Endpoint | Description |
|--------|--------|-------------|
| POST | `/auth/login` | Authenticate user |
| POST | `/auth/refresh` | Refresh access token |
| GET | `/todos` | Get all todos |
| POST | `/todos` | Create new todo |
| PUT | `/todos/{id}` | Update todo |
| DELETE | `/todos/{id}` | Delete todo |

---

▶️ Run Locally

 1. Clone the repo
```bash
git clone https://github.com/p-a-n-k-a-j/todo-app.git
cd todo-app

````
2. Configure database
```bash
spring.datasource.url=jdbc:mysql://localhost:3306/todo_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. Run the application
```bash
./mvnw spring-boot:run
```
🔐 Authentication Flow
1. User logs in → gets Access Token + Refresh Token
2. Access Token used for API calls
3. When expired → use Refresh Token to get new Access Token

📁 Project Structure
```bash
src/
 ├── controller/
 ├── service/
 ├── repository/
 ├── entity/
 ├── security/
```
📌 Future Improvements
. Dockerization
. Unit & Integration Testing
. API Documentation (Swagger)
. Pagination & Filtering

👨‍💻 Author
-----------
Pankaj Tirdiya
GitHub: https://github.com/p-a-n-k-a-j
LinkedIn: https://linkedin.com/in/pankaj-tirdiya-787543227
