package com.hoopsleague.infrastructure;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Base de los tests de integración: levanta un PostgreSQL real (Testcontainers) una sola vez y lo
 * comparte entre todas las subclases. Flyway aplica las migraciones sobre esa base y, con
 * {@code ddl-auto: validate}, Hibernate comprueba que las entidades JPA calzan con el esquema.
 * Requiere Docker corriendo.
 */
@SpringBootTest
public abstract class IntegrationTestBase {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start(); // singleton: el reaper de Testcontainers lo detiene al terminar la JVM
    }

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registro) {
        registro.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registro.add("spring.datasource.username", POSTGRES::getUsername);
        registro.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
