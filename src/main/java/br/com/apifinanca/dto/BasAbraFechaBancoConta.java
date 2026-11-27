package br.com.apifinanca.dto;

import br.com.apifinanca.enumerador.EnumSimNao;

import br.com.apifinanca.model.BasMovimentacaoFinal;

public record BasAbraFechaBancoConta(
        Long bancoContaId,
        Long competenciaId,
        EnumSimNao icFechado
) {

    public static BasAbraFechaBancoConta from(BasMovimentacaoFinal movimentacaoFinal) {
        return new BasAbraFechaBancoConta(
                movimentacaoFinal.getBancoConta().getId(),
                movimentacaoFinal.getCompetencia().getId(),
                movimentacaoFinal.getIcFechado()
        );
    }
}