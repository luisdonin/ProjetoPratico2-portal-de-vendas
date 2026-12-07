package com.example.projetopratico2portaldevendas;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlResponse;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PedidosRunnerTests {
    private final SqsClient sqs = mock(SqsClient.class);
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void enviaPedidoComoJson() throws Exception {
        when(sqs.getQueueUrl(any(GetQueueUrlRequest.class)))
                .thenReturn(GetQueueUrlResponse.builder().queueUrl("http://localhost/fila").build());
        executar("123\nProduto\n2\n10,50\n");

        ArgumentCaptor<GetQueueUrlRequest> fila = ArgumentCaptor.forClass(GetQueueUrlRequest.class);
        verify(sqs).getQueueUrl(fila.capture());
        assertEquals("pedidos-novos", fila.getValue().queueName());
        ArgumentCaptor<SendMessageRequest> mensagem = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(sqs).sendMessage(mensagem.capture());
        assertEquals("http://localhost/fila", mensagem.getValue().queueUrl());
        JsonNode json = mapper.readTree(mensagem.getValue().messageBody());
        assertEquals("123", json.get("codigo").asText());
        assertEquals("Produto", json.get("produto").asText());
        assertEquals(2, json.get("quantidade").asInt());
        assertEquals(0, json.get("valor").decimalValue().compareTo(new java.math.BigDecimal("10.50")));
        assertEquals("CRIADO", json.get("status").asText());
    }

    @Test
    void rejeitaPedidoInvalidoEContinuaAposFalhaDeEnvio() {
        when(sqs.getQueueUrl(any(GetQueueUrlRequest.class)))
                .thenThrow(new RuntimeException("SQS indisponível"))
                .thenReturn(GetQueueUrlResponse.builder().queueUrl("http://localhost/fila").build());
        executar("1\nProduto\ninvalido\n10\n2\nProduto\n1\n10\n3\nProduto\n1\n10\n");
        verify(sqs, times(2)).getQueueUrl(any(GetQueueUrlRequest.class));
        verify(sqs).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void encerraSemEnviarPedidoIncompleto() {
        executar("1\nProduto\n");
        verifyNoInteractions(sqs);
    }

    private void executar(String entrada) {
        ProjetoPratico2PortalDeVendasApplication.lerPedidos(
                new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)), sqs, mapper);
    }
}