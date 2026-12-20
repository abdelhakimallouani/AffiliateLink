// package ma.youcode.affiliatelink.integration;

// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
// import org.springframework.test.context.ActiveProfiles;
// import org.testcontainers.containers.PostgreSQLContainer;
// import org.testcontainers.junit.jupiter.Container;
// import org.testcontainers.junit.jupiter.Testcontainers;

// @SpringBootTest
// @Testcontainers
// @ActiveProfiles("test")
// public abstract class AbstractIntegrationTest {

//     @Container
//     @ServiceConnection
//     static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");
// }


package ma.youcode.affiliatelink.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18");

    static {
        postgres.start();
    }

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}

