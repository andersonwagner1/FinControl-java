package br.com.apifinanca.repository;

import br.com.apifinanca.model.BasMovimentacaoFinal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BasMovimentacaoFinalRepository extends JpaRepository<BasMovimentacaoFinal, Long> {

    List<BasMovimentacaoFinal> findByCompetenciaNrAno(Integer ano);

    @Query("""
            select movimentacaoFinal
            from BasMovimentacaoFinal movimentacaoFinal
            join movimentacaoFinal.competencia competencia
            join movimentacaoFinal.bancoConta bancoConta
            where competencia.nrAno = :ano
              and bancoConta.banco.id = :bancoId
              and bancoConta.conta.id = :contaId
            order by competencia.nrMes
            """)
    List<BasMovimentacaoFinal> buscarPorAnoEBancoConta(
            @Param("ano") Integer ano,
            @Param("bancoId") Long bancoId,
            @Param("contaId") Long contaId
    );

    Optional<BasMovimentacaoFinal> findByCompetencia_IdAndBancoConta_Id(
            Long bancoContaIdcompetenciaId,
            Long bancoContaId
    );

    @Query("""
            select movimentacaoFinal
            from BasMovimentacaoFinal movimentacaoFinal
            join movimentacaoFinal.competencia competencia
            join movimentacaoFinal.bancoConta bancoConta
            where competencia.nrAno = :ano
              and competencia.nrMes = :mes
              and bancoConta.banco.id = :bancoId
              and bancoConta.conta.id = :contaId
            """)
    List<BasMovimentacaoFinal> buscarPorCompetenciaEBancoConta(
            @Param("ano") Integer ano,
            @Param("mes") Integer mes,
            @Param("bancoId") Long bancoId,
            @Param("contaId") Long contaId
    );


    /**
     * Usnado para realizar consulta de relatorio do valor inicial do ano, para pegar o valor inicial do ano, que é o valor final do mes de dezembro do ano anterior
     */
     @Query(value = """
                SELECT NR_MES, SUM(VL_SALDO_INICIAL) AS Saldo_INICIAL, SUM(VL_SALDO_FINAL) AS SALDO_FINAL 
                FROM VW_RELATORIO_FINAL
                WHERE NR_ANO = :ano
                GROUP BY NR_MES
                order by NR_MES
        """, nativeQuery = true)
    List<Object[]> buscarPorcompetenciaInicial(int ano);


      @Query(value = """
                SELECT NR_MES, SUM(VL_SALDO_INICIAL) AS Saldo_INICIAL, SUM(VL_SALDO_FINAL) AS SALDO_FINAL 
                FROM VW_RELATORIO_FINAL
                WHERE NR_ANO = :ano
                AND BANCO_CONTA LIKE '%Corrente'
                GROUP BY NR_MES
                order by NR_MES
        """, nativeQuery = true)
    List<Object[]> buscarPorcompetenciaInicialApenasContaCorrente(int ano);


       @Query(value = """
                SELECT NR_MES, SUM(VL_SALDO_INICIAL) AS Saldo_INICIAL, SUM(VL_SALDO_FINAL) AS SALDO_FINAL 
                FROM VW_RELATORIO_FINAL
                WHERE NR_ANO = :ano
                AND BANCO_CONTA_ID =:bancoContaId
                AND BANCO_CONTA LIKE '%Corrente'
                GROUP BY NR_MES
                order by NR_MES
        """, nativeQuery = true)
    List<Object[]> buscarPorcompetenciaInicialApenasContaCorrenteBancoContaId(int ano, Long bancoContaId);



    @Query(value= """
                select BANCO_CONTA, DS_TIPO_MOVIMENTACAO, VALOR from vw_movimentacao_ativo
                where nr_ano = :ano
                and nr_mes = :mes
                and ic_relatorio = :icRelatorio
  
        """, nativeQuery = true)

        List<Object[]> mostrarDetalhedePagamentos(int ano, int mes, String icRelatorio);

         @Query(value= """
                select BANCO_CONTA, DS_TIPO_MOVIMENTACAO, VALOR from vw_movimentacao_ativo
                where nr_ano = :ano
                and nr_mes = :mes
                and id_conta <> 1
                AND IC_RELATORIO in ('APLICACAO')
		AND VALOR > 0
      
      
               
        """, nativeQuery = true)
//AND ic_relatorio not in ('RENDIMENTO_NEGATIVO', 'RENDIMENTO', 'TRANSFERENCIA')
        List<Object[]> mostrarDetalhedePagamentosParaAplicacao(int ano, int mes);


          @Query(value= """
                select BANCO_CONTA, DS_TIPO_MOVIMENTACAO, VALOR from vw_movimentacao_ativo
                where nr_ano = :ano
                and nr_mes = :mes
                and id_conta <> 1				
                AND ic_relatorio in ('RESGATE')
	        aND VALOR < 0
      
        """, nativeQuery = true)
        List<Object[]> mostrarDetalhedePagamentosParaResgate(int ano, int mes);


        @Query(value= """
                select banco_conta, vl_saldo_inicial, vl_saldo_final from vw_relatorio_final rf
                inner join bas_banco_conta bc on rf.banco_conta_id = bc.id
                where nr_ano = :ano
                and nr_mes = :mes
                and conta_id = 1
                
        """, nativeQuery = true)

        List<Object[]> mostrarDetalhedePagamentosFinal(int ano, int mes);
}
