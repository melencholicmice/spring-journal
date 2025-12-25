## I. Maven: The Build Engine

### 1. The Build Lifecycle & Internal Phases

Maven operates on a "Lifecycle" composed of sequential phases. Running any phase executes all preceding phases.

* **validate**: Checks the `pom.xml` for syntax and ensures the project structure is correct.
* **compile**: Converts `.java` into `.class` files.
* *Internal*: Uses the `maven-compiler-plugin` which interfaces with `javac`.


* **test**: Runs unit tests using the **Surefire Plugin**. It does not package the app if tests fail.
* **package**: Bundles compiled code into a JAR/WAR.
* **Spring Boot Repackaging**: The `spring-boot-maven-plugin` takes the standard JAR and transforms it into a **Fat JAR**. It moves your classes to `BOOT-INF/classes` and dependencies to `BOOT-INF/lib`, adding a `JarLauncher` so the JAR can run standalone.


* **install**: Copies the JAR to your local `~/.m2/repository`. This allows other local projects to use this project as a dependency.
* **deploy**: Uploads the JAR to a remote repository (like Nexus) for team sharing.

### 2. File Structure Insights

* **.idea**: XML files containing your IntelliJ workspace settings (not part of the code).
* **.mvn**: Contains the **Maven Wrapper**. It ensures that everyone on the team uses the exact same Maven version without needing a global installation.
* **src/main/resources**:
* `static`: For public assets (CSS/JS).
* `templates`: For server-side rendering (Thymeleaf).
* `application.properties`: The central config for DB URLs, ports, and logic toggles.



---

## II. Spring Boot: Inversion of Control (IoC)

### 1. The IoC Container & Bean Lifecycle

Instead of you managing object creation (`new Car()`), Spring’s **ApplicationContext** acts as the factory.

* **Bean**: An object managed by Spring.
* **How it works**: At startup, Spring scans your project for classes marked with `@Component`. It instantiates them, injects their dependencies, and keeps them in the "Context" (a Map-like structure).

### 2. The `@SpringBootApplication` Trinity

This single annotation is a "Meta-Annotation" that triggers:

1. **`@Configuration`**: Allows the class to define `@Bean` methods.
2. **`@EnableAutoConfiguration`**: Scans your classpath. If it finds `mongodb-driver`, it automatically configures a `MongoClient`.
3. **`@ComponentScan`**: Searches for components in the current package and below.
* *Critical Note*: If your controller is in a package *outside* the main application package, Spring won't find it unless you explicitly define the base package.



### 3. Dependency Injection Example

**Best Practice**: Use **Constructor Injection** instead of field injection. It makes the code immutable and easier to unit test.

```java
@Component
public class Car {
    private final Dog dog; // Use final for immutability

    // No @Autowired needed here in modern Spring if only one constructor exists
    public Car(Dog dog) {
        this.dog = dog;
    }
}

```

---

## III. REST & Annotations

* **`@RequestBody`**: Internally uses the **Jackson Library** to map incoming JSON strings into Java Objects (POJOs).
* **`@PathVariable`**: Extracts values from the URL path.
* **`ResponseEntity`**: The "Gold Standard" for API responses. It allows you to return the body, HTTP Status (201, 404, 500), and custom Headers.

```java
@GetMapping("/{id}")
public ResponseEntity<User> getUser(@PathVariable ObjectId id) {
    User user = userService.findById(id);
    return user != null 
        ? new ResponseEntity<>(user, HttpStatus.OK) 
        : new ResponseEntity<>(HttpStatus.NOT_FOUND);
}

```

---

## IV. MongoDB Integration with Spring Data JPA

### 1. Conceptual Hierarchy

* **JPA**: A specification for Relational DBs.
* **Hibernate**: An implementation of JPA.
* **Spring Data MongoDB**: Not a JPA implementation (since Mongo is NoSQL), but it follows the same "Repository" pattern to provide a consistent developer experience.

### 2. Repository Logic

By extending `MongoRepository<Entity, Id>`, Spring generates the implementation at runtime using **Dynamic Proxies**.

```java
public interface UserRepository extends MongoRepository<User, ObjectId> {
    // Query DSL: Spring parses this name to create a query automatically
    Optional<User> findByEmail(String email);
}

```

### 3. Indexing & Relationships

* **`@Indexed(unique = true)`**: Creates a MongoDB index for performance and data integrity.
* **`@DBRef`**: Stores only the ID of the related document.
* *Internal Working*: When you fetch a document with `@DBRef`, Spring performs a **second query** to fetch the related data.
* *Performance Warning*: In high-load apps, avoid `@DBRef`. **Embedding** (storing objects inside objects) is the "NoSQL way" to avoid expensive joins/lookups.



---

## V. Advanced: Transactions in MongoDB

### 1. The Requirement

Transactions (Multi-document ACID) only work on MongoDB **Replica Sets**. They do not work on a standalone single-node installation.

### 2. The Implementation

You must register a `MongoTransactionManager` as a Bean.

```java
@Configuration
@EnableTransactionManagement
public class MongoConfig {
    @Bean
    public PlatformTransactionManager transactionManager(MongoDatabaseFactory dbFactory) {
        return new MongoTransactionManager(dbFactory);
    }
}

```

### 3. Usage with `@Transactional`

When a method is marked `@Transactional`, Spring creates a proxy. It starts a session, runs your logic, and commits. If a `RuntimeException` occurs, it automatically rolls back all changes in that session.

```java
@Service
public class UserService {
    @Autowired private UserRepository userRepo;
    @Autowired private LogRepository logRepo;

    @Transactional
    public void createUserWithLog(User user) {
        userRepo.save(user); // Step 1
        if (true) throw new RuntimeException("Error!"); // Step 2: Trigger Failure
        logRepo.save(new Log("User created")); // This will never happen, and Step 1 is rolled back
    }
}

```

---

## VI. Lombok: Reducing Boilerplate

Use Lombok to keep your Entity classes clean.

```java
@Document(collection = "users")
@Data // Generates Getters, Setters, toString, Equals
@NoArgsConstructor // Required by Spring to instantiate the object
@AllArgsConstructor
@Builder // Useful for creating objects in tests
public class User {
    @Id
    private ObjectId id;
    @Indexed(unique = true)
    private String email;
}

```

## VI. Local Development: MongoDB Replica Set

To use Transactions locally, use this `docker-compose.yml` to start a single-node replica set:

```yaml
version: '3.8'
services:
  mongodb:
    image: mongo:6.0
    command: ["--replSet", "rs0", "--bind_ip_all"]
    ports:
      - 27017:27017
    healthcheck:
      test: test $$(echo "rs.initiate().ok || rs.status().ok" | mongo --quiet) -eq 1
      interval: 10s
      start_period: 30s

```

**Application Properties Connection:**

```properties
spring.data.mongodb.uri=mongodb://localhost:27017/mydatabase?replicaSet=rs0
spring.data.mongodb.auto-index-creation=true

```