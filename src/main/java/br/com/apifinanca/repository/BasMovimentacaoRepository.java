package br.com.apifinanca.repository;

import br.com.apifinanca.enumerador.EnumSimNao;
import br.com.apifinanca.model.BasMovimentacao;

import org.antlr.v4.runtime.atn.SemanticContext.AND;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BasMovimentacaoRepository extends JpaRepository<BasMovimentacao, Long> {

    @Query("""
            select movimentacao
            from BasMovimentacao movimentacao
            where movimentacao.competencia.id = :competenciaId
              and movimentacao.bancoConta.id = :bancoContaId
              and movimentacao.icSituacao = :icSituacao
            order by movimentacao.dtMovimentacao, movimentacao.nrPosicao,  movimentacao.id
            """)
    List<BasMovimentacao> buscarAtivasPorCompetenciaEConta(
            @Param("competenciaId") Long competenciaId,
            @Param("bancoContaId") Long bancoContaId,
            @Param("icSituacao") EnumSimNao icSituacao
    );

    @Query("""
            select movimentacao
            from BasMovimentacao movimentacao
            join movimentacao.competencia competencia
            join movimentacao.bancoConta bancoConta
            where competencia.nrAno = :ano
              and competencia.nrMes = :mes
              and bancoConta.banco.id = :bancoId
              and bancoConta.conta.id = :contaId
              and movimentacao.icSituacao = :icSituacao
              order by movimentacao.dtMovimentacao, movimentacao.nrPosicao,  movimentacao.id
            """)
    List<BasMovimentacao> buscarPorCompetenciaEBancoConta(
            @Param("ano") Integer ano,
            @Param("mes") Integer mes,
            @Param("bancoId") Long bancoId,
            @Param("contaId") Long contaId,
            @Param("icSituacao") EnumSimNao icSituacao
    );



    /**
     * tipo de movimentacao por testes
     */
@Query(value = """
    SELECT 
VALOR, 
DS_TIPO_MOVIMENTACAO, 
DT_MOVIMENTACAO, 
BANCO_CONTA 
FROM VW_MOVIMENTACAO_ATIVO
WHERE NR_ANO = :ano
AND NR_MES = :mes
AND IC_RELATORIO = :icRelatorio

 """, nativeQuery = true)
public List<Object[]> relatorioPorCampo(@Param("ano") Integer ano, @Param("mes") Integer mes, @Param("icRelatorio") String icRelatorio);

/**
 * codigo com 43 para verificar o cartão de credito
 */
@Query(value = """
    SELECT 
VALOR, 
DS_TIPO_MOVIMENTACAO, 
DT_MOVIMENTACAO, 
BANCO_CONTA 
FROM VW_MOVIMENTACAO_ATIVO
WHERE NR_ANO = :ano
AND NR_MES = :mes
AND IC_RELATORIO = :icRelatorio
and ID_CONTA = 1



 """, nativeQuery = true)
public List<Object[]> relatorioPorCampoApenasContaCorrente(@Param("ano") Integer ano, @Param("mes") Integer mes, @Param("icRelatorio") String icRelatorio);

@Query(value = """
    SELECT 
VALOR*-1 AS VALOR, 
DS_TIPO_MOVIMENTACAO, 
DT_MOVIMENTACAO, 
BANCO_CONTA 
FROM VW_MOVIMENTACAO_ATIVO
WHERE NR_ANO = :ano
AND NR_MES = :mes
AND IC_RELATORIO IN('RESGATE','MENSAL') 
AND ID_CONTA <> 1
 """, nativeQuery = true)
 public List<Object[]> relatorioPorCampoApenasResgate(@Param("ano") Integer ano, @Param("mes") Integer mes);


 @Query(value = """
    SELECT 
VALOR, 
DS_TIPO_MOVIMENTACAO, 
DT_MOVIMENTACAO, 
BANCO_CONTA 
FROM VW_MOVIMENTACAO_ATIVO
WHERE NR_ANO = :ano
AND NR_MES = :mes
AND IC_RELATORIO = :icRelatorio
and ID_CONTA = 1



 """, nativeQuery = true)
public List<Object[]> relatorioPorCampoApenasContaAplicacao(@Param("ano") Integer ano, @Param("mes") Integer mes, @Param("icRelatorio") String icRelatorio);


    /**
     * Emitir relatorios para saber a movimentação final
     */
 @Query(value = """
    SELECT 
    NR_MES, 
	SUM(CASE WHEN IC_RELATORIO = 'RENDA' AND ID_CONTA = 1 THEN VL_CREDITO ELSE 0 END) AS RENDA, 
	SUM(CASE WHEN (IC_RELATORIO = 'RENDIMENTO') AND ID_CONTA = 1 THEN VL_CREDITO ELSE 0 END) AS rendimento_corrente,
    SUM(CASE WHEN IC_RELATORIO = 'CREDITO' AND ID_CONTA = 1 THEN VL_CREDITO ELSE 0 END) AS CREDITO,    
	SUM(CASE WHEN IC_RELATORIO = 'DEBITO' THEN VL_DEBITO ELSE 0 END) AS dEBITO,
	SUM(CASE WHEN IC_RELATORIO = 'MENSAL' THEN VL_DEBITO ELSE 0 END) AS MENSAL,
	SUM(CASE WHEN IC_RELATORIO = 'APLICACAO' AND ID_CONTA = 1 THEN VL_DEBITO ELSE 0 END) AS APLICACAO,
	SUM(CASE WHEN (IC_RELATORIO = 'RESGATE' AND ID_CONTA = 1)  THEN VL_CREDITO ELSE 0 END) AS RESGATE,
	SUM(CASE WHEN IC_RELATORIO = 'RENDIMENTO' AND ID_CONTA <> 1 THEN VL_CREDITO ELSE 0 END) AS RENDIMENTO,
	SUM(CASE WHEN IC_RELATORIO = 'RENDIMENTO_NEGATIVO' AND ID_CONTA <> 1 THEN VL_DEBITO ELSE 0 END) AS RENDIMENTO_NEGATIVO,
        SUM(CASE WHEN (ID_CONTA IN(2,4) AND IC_TIPO IN('D') ) THEN VL_DEBITO ELSE 0 END) AS MOVIMENTACAO_RESGATE
        
FROM VW_MOVIMENTACAO_ATIVO MA
WHERE NR_ANO = :ano
GROUP BY NR_MES
ORDER BY NR_MES
         """, nativeQuery = true)
public List<Object[]> relatorioDeMOvimentacaoMensalPorAno(Integer ano);


    /**
     * Emitir relatorios para saber a movimentação final
     */
 @Query(value = """

           SELECT 
    NR_MES, 
	SUM(CASE WHEN IC_RELATORIO = 'RENDA' AND ID_CONTA = 1 THEN VL_CREDITO ELSE 0 END) AS RENDA, 
	SUM(CASE WHEN (IC_RELATORIO = 'RENDIMENTO') AND ID_CONTA = 1 THEN VL_CREDITO ELSE 0 END) AS rendimento_corrente,
    SUM(CASE WHEN IC_RELATORIO = 'CREDITO' AND ID_CONTA = 1 THEN VL_CREDITO ELSE 0 END) AS CREDITO,    
	SUM(CASE WHEN IC_RELATORIO = 'DEBITO' THEN VL_DEBITO ELSE 0 END) AS dEBITO,
	SUM(CASE WHEN IC_RELATORIO = 'MENSAL' THEN VL_DEBITO ELSE 0 END) AS MENSAL,
	SUM(CASE WHEN IC_RELATORIO = 'APLICACAO' AND ID_CONTA = 1 THEN VL_DEBITO ELSE 0 END) AS APLICACAO,
	SUM(CASE WHEN (IC_RELATORIO = 'RESGATE' AND ID_CONTA = 1) OR (ID_CONTA<> 1 AND IC_RELATORIO IN('APLICACAO', 'RESGATE','TRANSFERENCIA')) THEN VL_CREDITO ELSE 0 END) AS RESGATE,
	SUM(CASE WHEN IC_RELATORIO = 'RENDIMENTO' AND ID_CONTA <> 1 THEN VL_CREDITO ELSE 0 END) AS RENDIMENTO,
	SUM(CASE WHEN IC_RELATORIO = 'RENDIMENTO_NEGATIVO' AND ID_CONTA <> 1 THEN VL_DEBITO ELSE 0 END) AS RENDIMENTO_NEGATIVO	
FROM VW_MOVIMENTACAO_ATIVO MA
WHERE NR_ANO = :ano
AND ID_CONTA = :contaId
AND ID_BANCO = :bancoId
GROUP BY NR_MES
ORDER BY NR_MES
         """, nativeQuery = true)
public List<Object[]> relatorioDeMOvimentacaoMensalPorAnoBancoContaId(Integer ano, Long bancoId, Long contaId);


 @Query(value = """
SELECT NR_MES, 
SUM(VL_SALDO_FINAL) AS SALDO_FINAL 
	FROM VW_RELATORIO_FINAL
    WHERE NR_ANO = :ano

    GROUP BY NR_MES
    Order by NR_MES
         """, nativeQuery = true)
public List<Object[]> somatoriaSaldoFinal(Integer ano);


 @Query(value = """
SELECT NR_MES, 
SUM(VL_SALDO_FINAL) AS SALDO_FINAL 
	FROM VW_RELATORIO_FINAL
    WHERE NR_ANO = :ano
    AND BANCO_CONTA_ID = :bancoContaId
    GROUP BY NR_MES
    Order by NR_MES
         """, nativeQuery = true)
public List<Object[]> somatoriaSaldoFinal(Integer ano, Long bancoContaId);


/**
 * Verifique se existe algum campo rendimento cadastrado no sistema
 * @return
 */
        @Query (value = """
                SELECT x FROM BasMovimentacao x
                WHERE x.bancoConta.id = :idBancoConta
                AND x.competencia.id = :idCompetencia
                AND x.tipoMovimentacao.id in(21,6)
                """)
    List<BasMovimentacao> buscarSeExisteRendimento(Long idBancoConta, Long idCompetencia);

}
