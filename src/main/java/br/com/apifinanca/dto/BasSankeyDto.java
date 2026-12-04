package br.com.apifinanca.dto;

import java.math.BigDecimal;

public record BasSankeyDto(
        String origem,
        String destino,
        BigDecimal valor
) {
}
