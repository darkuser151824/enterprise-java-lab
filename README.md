# Student Management API (Enterprise Java Lab)

This is my Enterprise Java Lab project. It is a REST API for managing students and the courses they take, built with Spring Boot and MySQL. I built it step by step over Experiments 1 to 9, and each experiment added one feature on top of the previous one, starting from a single `/hello` endpoint and ending with a database-backed API that validates input, has automated tests and requires a login.

**Name:** Vedansh Vashist
**Roll No:** 12411015
**Branch:** CSE-A

## Tech used

- Java 21
- Spring Boot 4.0.10 (Spring Web MVC, Spring Data JPA, Validation, Security)
- MySQL 8
- JUnit 5 and MockMvc for testing
- Maven
- IntelliJ IDEA, Postman and cURL

## Project structure

```
src/main/java/com/vedansh/ejlab
├── EjlabApplication.java
├── controller
│   └── StudentController.java
├── entity
│   ├── Student.java
│   └── Course.java
├── repository
│   ├── StudentRepository.java
│   └── CourseRepository.java
├── exception
│   ├── GlobalExceptionHandler.java
│   └── StudentNotFoundException.java
└── config
    └── SecurityConfig.java

src/main/resources
├── application.properties
└── application-local.properties.example

src/test/java/com/vedansh/ejlab
└── EjlabApplicationTests.java
```

## How to run

**You need:** JDK 21, MySQL running on port 3306, and IntelliJ (or just Maven).

1. Clone the repo and open it in IntelliJ as a Maven project.
2. Create `src/main/resources/application-local.properties` by copying `application-local.properties.example`, and put your MySQL root password in it:
   ```
   spring.datasource.password=your_mysql_password
   ```
   This file is in `.gitignore`, so my own password is not in the repo.
3. Run `EjlabApplication`. The database `ejlabdb` is created automatically on the first run, and Hibernate creates the `students` and `course` tables.
4. The app runs on **http://localhost:8000**.

**Login:** every endpoint except `GET /hello` needs Basic Auth.
Username: `admin`, Password: `admin123`
(In Postman: Authorization tab → Basic Auth. With cURL: `-u admin:admin123`.)

**To run the tests:** right-click `EjlabApplicationTests` → Run, or `mvnw test`. MySQL has to be running because the tests start the whole application.

## Implementation steps (experiment-wise)

### Experiments 1 and 2: Setup
- Installed JDK 21, IntelliJ IDEA and MySQL
- Generated the project from start.spring.io with Spring Web and DevTools
- Set the server port to 8000 in `application.properties`
- Added a `GET /hello` endpoint to check that the app runs

### Experiment 3: CRUD APIs
- Created the `Student` class with `id`, `name` and `email`
- Added endpoints to get all students, get one by id, add, update and delete
- Used `@PathVariable` for the id in the URL and `@RequestBody` for the JSON body
- Returned 404 with `ResponseEntity` when a student was not found
- Data was kept in an `ArrayList`, so it was lost on every restart

### Experiment 4: MySQL with Spring Data JPA
- Added the `spring-boot-starter-data-jpa` and `mysql-connector-j` dependencies
- Added the datasource URL, username, password and `ddl-auto=update`
- Marked `Student` with `@Entity`, `@Table(name = "students")` and `@Id`
- Created `StudentRepository` by extending `JpaRepository<Student, Integer>`
- Replaced the list with `findAll()`, `findById()`, `save()` and `deleteById()`
- Checked that data stays after restarting the app and that it shows up in MySQL

### Experiment 5: Searching, pagination and sorting
- Added `findByName`, `findByNameContaining` and `findByEmail` to the repository
- Spring builds the SQL from the method name, so no query was written by hand
- Added search endpoints for exact name, name containing a keyword, and email
- Added `/students/page`, which reads `page` and `size` from the URL through `Pageable`
- Added `/students/sort/name` using `Sort.by("name")`

### Experiment 6: One-to-many relationship
- Created the `Course` entity with `courseName`, `credits` and an auto-generated id
- Added `@ManyToOne` on `Course`, which puts the foreign key `student_id` in the course table
- Added `@OneToMany(mappedBy = "student")` with a `List<Course>` on `Student`
- Used `@JsonManagedReference` and `@JsonBackReference` to stop the JSON from looping
- Created `CourseRepository`, `GET /courses` and `POST /students/{studentId}/courses`

### Experiment 7: Validation and exception handling
- Added the `spring-boot-starter-validation` dependency
- Put `@NotBlank` on name and email and `@Email` on email, with my own messages
- Added `@Valid` to the POST and PUT request bodies
- Created `GlobalExceptionHandler` with `@RestControllerAdvice`
- Invalid data now returns 400 with a message for each field instead of a stack trace

### Experiment 8: Auto-generated ids and testing
- Changed the student id to `Integer` with `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- Removed the id from the constructor, since MySQL now generates it
- Tested the full create, read, update and delete cycle with cURL
- Wrote JUnit tests with MockMvc in `EjlabApplicationTests`:
  - the application context loads
  - `/hello` returns the right message
  - invalid student data returns 400 with the validation messages

### Experiment 9: Spring Security
- Added the `spring-boot-starter-security` dependency
- Saw that Spring locks every endpoint and prints a random password by default
- Set a fixed username and password in `application.properties`
- Wrote `SecurityConfig` with a `SecurityFilterChain` bean:
  - `GET /hello` is public
  - every other request needs a login
  - HTTP Basic is used for authentication
  - CSRF is disabled because the API is used from Postman and cURL, not a browser session
- Tested with correct, wrong and missing credentials (200, 401, 401)

## Things I did a bit differently from the lab sheet

- Renamed `HelloController` to `StudentController`, since it handles students.
- `POST` returns **201 Created** instead of 200.
- If a student id does not exist, the API returns 404 with a message like `{"error": "Student with id 5 not found"}` instead of an empty response. This is done with a `StudentNotFoundException` that is handled in `GlobalExceptionHandler`.
- `POST /students` ignores any id sent in the body, so it can only create a new student and never overwrite an existing one.
- A course must have positive credits (`@Positive`).
- The MySQL password is kept in a separate file that is not committed.

## API endpoints

| Method | Endpoint | What it does |
|--------|----------|--------------|
| GET | `/hello` | Test endpoint (no login needed) |
| GET | `/student` | Returns a sample student object |
| GET | `/students` | All students with their courses |
| GET | `/students/{id}` | One student (404 if not found) |
| POST | `/students` | Add a student (201) |
| PUT | `/students/{id}` | Update name and email |
| DELETE | `/students/{id}` | Delete a student and their courses |
| GET | `/students/search/name/{name}` | Students with this exact name |
| GET | `/students/search/name/contains/{keyword}` | Students whose name contains the keyword |
| GET | `/students/search/email/{email}` | Search by email |
| GET | `/students/page?page=0&size=5` | Paginated list |
| GET | `/students/sort/name` | Sorted by name |
| GET | `/students/sort/email` | Sorted by email |
| GET | `/courses` | All courses |
| POST | `/students/{studentId}/courses` | Add a course to a student (201) |

### Some cURL commands I used (Windows CMD)

```
curl -i http://localhost:8000/hello

curl -i -u admin:admin123 -X POST http://localhost:8000/students -H "Content-Type: application/json" -d "{\"name\":\"Karan\",\"email\":\"karan@example.com\"}"

curl -i -u admin:admin123 http://localhost:8000/students/1

curl -i -u admin:admin123 -X PUT http://localhost:8000/students/1 -H "Content-Type: application/json" -d "{\"name\":\"Karan Sharma\",\"email\":\"karan.sharma@example.com\"}"

curl -i -u admin:admin123 -X POST http://localhost:8000/students/1/courses -H "Content-Type: application/json" -d "{\"courseName\":\"Enterprise Java\",\"credits\":4}"

curl -i -u admin:admin123 -X DELETE http://localhost:8000/students/1

curl -i http://localhost:8000/students
```
The last one returns 401 because no username and password are sent.

## Key concepts and learning outcomes

- **REST API design:** mapping HTTP methods to operations (GET read, POST create, PUT update, DELETE delete) and returning the right status codes (200, 201, 400, 401, 404).
- **Spring Boot basics:** auto-configuration, starters, the embedded Tomcat server, and how `@RestController`, `@PathVariable`, `@RequestBody` and `ResponseEntity` work.
- **Dependency injection:** the repositories are passed into the controller through its constructor instead of being created with `new`.
- **ORM with JPA/Hibernate:** mapping classes to tables with `@Entity`, letting Hibernate create the tables (`ddl-auto=update`), and seeing the generated SQL with `show-sql=true`.
- **Spring Data JPA:** getting CRUD, paging and sorting from `JpaRepository`, and writing queries just by naming methods.
- **Relationships:** how one-to-many works, which side owns the foreign key, what `mappedBy`, cascade and orphanRemoval do, and how to stop infinite JSON recursion.
- **Validation:** keeping the rules on the entity, triggering them with `@Valid`, and handling errors in one place with `@RestControllerAdvice`.
- **Testing:** checking the API manually with cURL and Postman, and automatically with JUnit and MockMvc.
- **Security:** the difference between authentication and authorization, how HTTP Basic sends credentials, and why CSRF protection matters for browser sessions but not for this API.

One limitation I noticed: in this design each course row belongs to one student, so if many students take DBMS there are many DBMS rows. In a real system Student and Course would be many-to-many, with a separate enrollment table that could also store things like grade and semester.
