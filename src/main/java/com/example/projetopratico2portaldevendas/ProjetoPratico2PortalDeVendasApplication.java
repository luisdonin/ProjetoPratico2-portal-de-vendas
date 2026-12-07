package com.example.projetopratico2portaldevendas;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

@SpringBootApplication
public class ProjetoPratico2PortalDeVendasApplication {
    private static final Logger log = LoggerFactory.getLogger(ProjetoPratico2PortalDeVendasApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ProjetoPratico2PortalDeVendasApplication.class, args);
    }

    @Bean
    CommandLineRunner pedidosRunner(SqsClient sqsClient) {
        return args -> lerPedidos(System.in, sqsClient, new ObjectMapper());
    }

    static void lerPedidos(InputStream entrada, SqsClient sqsClient, ObjectMapper mapper) {
        Scanner scanner = new Scanner(entrada);
        while (true) {
            try {
                System.out.print("Código: ");
                String codigo = scanner.nextLine().trim();
                System.out.print("Produto: ");
                String produto = scanner.nextLine().trim();
                System.out.print("Quantidade: ");
                String quantidadeInformada = scanner.nextLine().trim();
                System.out.print("Valor: ");
                String valorInformado = scanner.nextLine().trim();
                int quantidade = Integer.parseInt(quantidadeInformada);
                BigDecimal valor = new BigDecimal(valorInformado.replace(',', '.'));
                if (codigo.isBlank() || produto.isBlank() || quantidade <= 0 || valor.signum() <= 0) {
                    throw new IllegalArgumentException("Informe código e produto e valores positivos.");
                }
                PedidoDto pedido = new PedidoDto(codigo, produto, quantidade, valor, "CRIADO");
                try {
                    String json = mapper.writeValueAsString(pedido);
                    String queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder().queueName("pedidos-novos").build()).queueUrl();
                    sqsClient.sendMessage(SendMessageRequest.builder().queueUrl(queueUrl).messageBody(json).build());
                    log.info("Pedido {} enviado para a fila pedidos-novos", codigo);
                } catch (Exception e) {
                    log.error("Falha ao enviar o pedido {} para a fila pedidos-novos", codigo, e);
                }
            } catch (NoSuchElementException e) {
                log.info("Entrada encerrada; finalizando leitura de pedidos");
                return;
            } catch (IllegalArgumentException e) {
                log.error("Pedido inválido: {}", e.getMessage());
            }
        }
    }
}
