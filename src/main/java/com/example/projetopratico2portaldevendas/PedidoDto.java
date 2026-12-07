package com.example.projetopratico2portaldevendas;

import java.math.BigDecimal;

public record PedidoDto(String codigo, String produto, int quantidade, BigDecimal valor, String status) {
}