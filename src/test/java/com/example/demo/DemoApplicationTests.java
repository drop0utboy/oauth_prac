package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class DemoApplicationTests {

    // DB 안 띄우므로 JdbcTemplate을 목으로 대체해서 의존성만 해소
    @MockBean
    JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {}
}
