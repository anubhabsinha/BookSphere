# BookSphere 📚

A comprehensive Library Management System built with Spring Framework, designed for universities and educational institutions to manage books, students, authors, and borrowing records.

##  Quick Start

### Prerequisites
- **Java 21** or higher
- **MySQL 8.0+** database server
- **Maven 3.6+** for build management
- **Apache Tomcat 10.1+** for deployment

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd BookSphere
   ```

2. **Configure Database**
   - Create a MySQL database named `booksphere_db`
   - Update database credentials in `src/main/resources/application.properties`:
     ```properties
     db.username=your_mysql_username
     db.password=your_mysql_password
     ```

3. **Build the project**
   ```bash
   mvn clean compile
   ```

4. **Deploy to Tomcat (Manual)**
   - Copy the generated WAR file from `target/BookSphere.war` to Tomcat's `webapps/` directory
   - Start Tomcat server
   - Access the application at: `http://localhost:8080/BookSphere`

### Development Setup

1. **Run with Maven (Embedded Tomcat)**
   ```bash
   mvn clean install
   mvn tomcat7:run  # Requires tomcat7-maven-plugin configuration
   ```

2. **Database Initialization**
   - Set `seed.data.enabled=true` in `application.properties` to populate sample data
   - The application will automatically create tables and insert sample records on startup

## 🏗️ Architecture & Design Patterns

### Core Architecture
BookSphere follows a **Layered Architecture** with clear separation of concerns:

```
┌─────────────────┐
│   Controllers   │ ← Web Layer (Spring MVC)
├─────────────────┤
│   Services      │ ← Business Logic Layer
├─────────────────┤
│     DAOs        │ ← Data Access Layer
├─────────────────┤
│    Models       │ ← Domain Entities (JPA/Hibernate)
└─────────────────┘
```

### Design Patterns Implemented

#### 1. **MVC Pattern (Model-View-Controller)**
- **Model**: JPA entities (`Student`, `Book`, `Author`, etc.)
- **View**: FreeMarker templates with Template Layout Pattern
- **Controller**: Spring MVC controllers handling HTTP requests

#### 2. **Template Layout Pattern (Master Page)**
- Master template (`layout.ftlh`) defines common page structure
- Child templates inherit layout and inject specific content
- Eliminates code duplication across views

#### 3. **DAO Pattern (Data Access Object)**
- Abstract data access operations from business logic
- Hibernate-based implementations for CRUD operations
- Interface-based design for testability

#### 4. **Service Layer Pattern**
- Business logic encapsulation
- Transaction management via `@Transactional`
- Orchestrates multiple DAO operations

#### 5. **Repository Pattern**
- Consistent data access interface
- Pagination and search functionality
- Separation of data access concerns

#### 6. **Factory Pattern**
- `LocalSessionFactoryBean` for Hibernate SessionFactory creation
- Centralized configuration management

#### 7. **Dependency Injection**
- Spring IoC container manages object lifecycle
- Constructor and field injection patterns
- Loose coupling between components

#### 8. **AOP (Aspect-Oriented Programming)**
- Transaction management via `@Transactional`
- Declarative transaction boundaries
- Cross-cutting concerns separation

#### 9. **PRG Pattern (Post-Redirect-Get)**
- Prevents duplicate form submissions
- Clean URL patterns after POST operations
- Flash attributes for success/error messages

## 🛠️ Technology Stack

### Backend Framework
- **Spring Framework 6.2.7**
  - Spring MVC - Web framework and REST endpoints
  - Spring ORM - Hibernate integration
  - Spring Context - Dependency injection
  - Spring Transactions - Declarative transaction management

### Persistence Layer
- **Hibernate 6.6.4** - ORM framework
- **MySQL 8.3.0** - Relational database
- **HikariCP 5.1.0** - Connection pooling
- **Jakarta Persistence API 3.1.0** - JPA specification

### View Layer
- **FreeMarker 2.3.33** - Server-side templating
- **Bootstrap 5.3.3** - CSS framework
- **Bootstrap Icons 1.11.3** - Icon library

### Security & Utilities
- **BCrypt** - Password hashing
- **Jakarta Validation 3.0.2** - Bean validation
- **Log4j2 2.23.1** - Logging framework
- **SLF4J 2.0.13** - Logging facade

### Build & Deployment
- **Maven 3.8+** - Build automation
- **WAR Packaging** - Java EE web application
- **Apache Tomcat 10.1+** - Application server

### Development Tools
- **Java 21** - Programming language
- **Jakarta EE 10** - Enterprise specifications
- **JUnit 4.13.1** - Unit testing

## 📁 Project Structure

```
BookSphere/
├── src/main/java/com/booksphere/
│   ├── config/           # Spring configuration classes
│   │   ├── AppConfig.java        # Root application context
│   │   ├── WebConfig.java        # Web MVC configuration
│   │   └── WebAppInitializer.java # Servlet container setup
│   ├── controller/       # Spring MVC controllers
│   ├── service/          # Business logic services
│   ├── dao/             # Data access objects
│   ├── model/           # JPA entity classes
│   ├── dto/             # Data transfer objects
│   ├── exception/       # Custom exceptions
│   ├── interceptor/     # Request interceptors
│   └── init/            # Application initialization
├── src/main/resources/
│   ├── application.properties    # Configuration
│   ├── data.sql                  # Sample data
│   └── log4j2.xml               # Logging configuration
├── src/main/webapp/
│   ├── WEB-INF/
│   │   ├── web.xml              # Deployment descriptor
│   │   └── views/               # FreeMarker templates
│   └── index.jsp                # Landing page
├── src/test/            # Unit tests
├── target/             # Build output
├── pom.xml             # Maven configuration
└── README.md           # This file
```

## ⚙️ Configuration

### Database Configuration (`application.properties`)
```properties
# MySQL Database Connection
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/booksphere_db?useSSL=false&serverTimezone=UTC
db.username=root
db.password=your_password

# HikariCP Connection Pool
hikari.pool-name=BookSpherePool
hikari.maximum-pool-size=10
hikari.minimum-idle=3

# Hibernate Configuration
hibernate.dialect=org.hibernate.dialect.MySQLDialect
hibernate.show_sql=true
hibernate.format_sql=true
hibernate.hbm2ddl.auto=update
hibernate.physical_naming_strategy=org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy

# Application Settings
bcrypt.strength=12
seed.data.enabled=true
```

### Key Features

#### 🔐 Authentication & Authorization
- Session-based authentication
- Role-based access control
- Secure password hashing with BCrypt
- Login/logout functionality

####  CRUD Operations
- Complete CRUD for Students, Books, Authors, Categories
- Borrowing record management
- Search and pagination support

####  User Interface
- Responsive Bootstrap design
- Template Layout Pattern for consistency
- Interactive forms with validation
- Flash messages for user feedback

####  Advanced Features
- Full-text search across entities
- Pagination for large datasets
- Email uniqueness validation
- Cascade delete protection

####  Data Management
- Automatic schema generation
- Sample data seeding
- Transaction management
- Connection pooling

##  Deployment

### Production Deployment
1. **Build production WAR**
   ```bash
   mvn clean package -DskipTests
   ```

2. **Configure production properties**
   - Set `hibernate.show_sql=false`
   - Set `seed.data.enabled=false`
   - Configure production database credentials

3. **Deploy to Tomcat**
   - Copy `target/BookSphere.war` to Tomcat `webapps/`
   - Configure Tomcat with production settings

### Environment Variables
For production deployments, consider using environment variables:
```bash
export DB_USERNAME=prod_user
export DB_PASSWORD=prod_password
export DB_URL=jdbc:mysql://prod-host:3306/booksphere_db
```

##  Testing

### Running Tests
```bash
mvn test
```

### Test Structure
- Unit tests for service layer
- Integration tests for DAO layer
- Controller tests with MockMvc

##  API Endpoints

### Student Management
- `GET /students` - List all students (with search/pagination)
- `GET /students/new` - Show create student form
- `GET /students/edit/{id}` - Show edit student form
- `POST /students/save` - Create/update student
- `POST /students/delete/{id}` - Delete student

### Authentication
- `GET /login` - Login page
- `POST /login` - Process login
- `POST /logout` - Logout

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

##  License

This project is licensed under the MIT License - see the LICENSE file for details.

##  Acknowledgments

- **Spring Framework** - For the robust backend framework
- **Hibernate** - For excellent ORM capabilities
- **FreeMarker** - For powerful templating
- **Bootstrap** - For beautiful, responsive UI components
- **MySQL** - For reliable database storage

---

**BookSphere** - Empowering educational institutions with modern library management solutions.</content>
