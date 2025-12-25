 - Maven -> build managememnt and dependencies management tools
- Maven reload // 
- build lifecycle
  - validate
    - validates pom.xml
  - compile
  - test
  - package
    - creates a jar file to package (fat jar)
  - verify
  - install
    - install jar into m2 folder
  - deploy


#### Files structure
- .idea 
  - related to intellij
- .mvn
  - used for maven wrapper 
- src
  - main
    - java
      - this has code
    - resouces
      - application.properties
        - it has properties
      - static
        - html, css
  - test
    - test cases

- pom.xml (mroject object model)
  - has how to build and what dependencies our project has
  - it has gav (groupId,artifectId, version)
  - plugins 
  - dependencies
  - parent
    - it inherits some required dependcies
    - 
  - properties


#### What is repacckaging
- mvn package will create 2 jars one fat jar and one jar.original, .original will be without the parent dependencies

#### SpringBoot 
- spring externilizes creation of object, it is called inversion of control
- it creates a IOC container and it contians all the objects and it gives it to them
- IOC is a part of spring
- Application context is a way to achive IOC containeer
- how does IOC ddecides if a class is kept in application context -> using `@Component` annotation
- `@Component` it registers a class as bean
- what is bean -> object that Spring creates, manages, and injects for you.
- `SpringBootApplication` this does three things
  - @Congiguration
    - if it is set on a class, it means that class will provide configureation
    - ot will usually used with another annotation `@Bean`
  - @EnableAutoConfiguration
    - 
  - @ComponentScan 
    - scans IOC components (classes with @Component)
    - but it scans evrythigng inside the package inside class and not outside that package
      - @AutoWired 
        - for dependecy injection, if car -> depends on dog then i can do
            ```java
            public class Car{
                @Autowired
                private Dog dog;
                
                public string ok(){
                    return dog.ok();
                }
            }
            ```

#### Springboot annotations
- `@RequestBody` - this tells java that take request object and convert it into java object
- @PathVariable - this is a parameter annotation that extracts path from Requestmappiing, ue {} wrapped values to get them
- 
- 
#### JPA - java persistance api
- set of rules way to achieve orm
- just a collection of interface and annnotation
- to use JPA, we need persistance provider, i.e hibernate, OpenJPA
- SpringDataJPA -> its not JPA impletion, it is a high level implentaion to make thing easy but it needs persistance provider to get things done
- JPA -> primary designed to work with relational DB
- and hence JPA is not used is not mongDb so we use SpringDataMongoDb
- DSL and Criteria api are two ways to inteact with a data when using spring data jpa

#### Connecting mongodb 
- use `spring-data-mongodb` dependency
- just give config in application.property and it will connect automatically
- variables
  - spring.data.mongodb.host
  - spring.data.mongodb.port
  - spring.data.mongodb.database
  - spring.data.mongodb.username
  - spring.data.mongodb.password
- for creating repository classes you need to create an interface using MongoRepository<Entity,OBjectId> 
- use @Indexed to index a filed in document and in it you can set unique = true
- use @DBref annotation to link two documents so that only a reference is stored but not the whole document
- spring will not auto index even if there is @Indexed annotation you need to run manual commands, to auto index use `spring.data.mongodb.auto-index-creation=true` in application.properties
- 

#### ResponseEntity
- if we want to send http code as well with response
- it is a class of spring and it provides method to set resposne body, status and headers
- you can return it like `return new ResponseEntity<>(Obj,HTTPStatus.OK)`

#### Project Lombok
- helps in creating generic methods like getters and setter and argument constructors
- it aims to reduce boilerplate code
- `@NoArgsConstructor` is also imp

### @DbRef
- you will need to cascade delete in case if you have used @DbRef, and that is the manual process in mongodb
- If you care about performance, never use @DBRef in production APIs, Dont use SQL mindset in NoSQL db

### Transactions in MongoDb
- Either all of it or nothing, mongodb supports it
- use `@Transactional` annotation so everythign that is in this method will be either all completed or none completed
- `@EnableTransactionManagement` will be required on root level application
- then you will needs `PlatformTransactionalManager` interface and its interface for mongodb is `@MongTransactionManager` so we will need to make a bean of it and tell spring 
- you can do it using this
    ```java
        import org.springframework.data.mongodb.MongoDatabaseFactory;import org.springframework.data.mongodb.MongoTransactionManager;import org.springframework.transaction.PlatformTransactionManager;@Bean
        public PlatformTransactionManager add(MongoDatabaseFactory dbFactory) {
            return new MongoTransactionManager(dbFactory);
        } 
    ```
- In mongoDb repliaction is necessary for transaction to work
- 