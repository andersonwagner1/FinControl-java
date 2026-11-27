package br.com.apifinanca.dto;

import java.math.BigDecimal;

import lombok.Builder;


@Builder 
public record BasFluxoFinanceiroDetalhadoDto(
      String bancoConta,
      BigDecimal valor,
      String dsTipoMovimentacao
        
) {

}
