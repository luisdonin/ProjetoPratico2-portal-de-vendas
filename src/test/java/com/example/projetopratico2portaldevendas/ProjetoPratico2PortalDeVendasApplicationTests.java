package com.example.projetopratico2portaldevendas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class ProjetoPratico2PortalDeVendasApplicationTests {

    @MockitoBean(name = "pedidosRunner")
    private CommandLineRunner pedidosRunner;

    @Test
    void contextLoads() {
    }

}
