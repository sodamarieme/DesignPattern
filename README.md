# BadWallet Project

## Run the project

Requirements:
- Java 17+
- Maven 3.6+

Build:
```bash
mvn clean install
```

Run the services:

Terminal 1:
```bash
mvn -pl badwallet-api spring-boot:run
```

Terminal 2:
```bash
mvn -pl payment-service spring-boot:run
```

Ports:
- BadWallet API: http://localhost:8080
- Payment Service: http://localhost:8081

Test requests:
- Open [test.http](test.http) in VS Code with the REST Client extension.
