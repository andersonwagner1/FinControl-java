package br.com.apifinanca.service;

import br.com.apifinanca.dto.BasFluxoFinanceiroDetalhadoDto;
import br.com.apifinanca.dto.BasFluxoFinanceiroMensalDto;
import br.com.apifinanca.model.BasBancoConta;
import br.com.apifinanca.repository.BasBancoContaRepository;
import br.com.apifinanca.repository.BasMovimentacaoFinalRepository;
import br.com.apifinanca.repository.BasMovimentacaoRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashBoardService {

    private final BasMovimentacaoFinalRepository movimentacaoFinalrepository;
    private final BasMovimentacaoRepository movimentacaoRepository;
    private final BasBancoContaRepository bancoContaRespRepository;


    public DashBoardService(
            BasMovimentacaoFinalRepository movimentacaoFinalrepository,
            BasMovimentacaoRepository movimentacaoRepository,
            BasBancoContaRepository bancoContaRespRepository,
            EntityManager entityManager
    ) {
        this.movimentacaoFinalrepository = movimentacaoFinalrepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.bancoContaRespRepository = bancoContaRespRepository;
    }


     public BigDecimal toBigDecimal(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof BigDecimal bd) {
            return bd;
        }
        if (valor instanceof String str) {
            return new BigDecimal(str.trim());
        }
        if (valor instanceof BigInteger bi) {
            return new BigDecimal(bi);
        }
        if (valor instanceof Integer || valor instanceof Long || valor instanceof Short || valor instanceof Byte) {
            return BigDecimal.valueOf(((Number) valor).longValue());
        }
        if (valor instanceof Double || valor instanceof Float) {
            return BigDecimal.valueOf(((Number) valor).doubleValue());
        }
        throw new IllegalArgumentException("Tipo não suportado para BigDecimal: " + valor.getClass().getName());
    }


    @Transactional (readOnly = true)
    public List<BasFluxoFinanceiroDetalhadoDto> mostrarDetalhedePagamentos(int ano, int mes, String icRelatorio){
        List<Object[]> ret = null;

         List<BasFluxoFinanceiroDetalhadoDto> dtos = new ArrayList<BasFluxoFinanceiroDetalhadoDto>();
        if(icRelatorio.equals("INICIAL") || icRelatorio.equals("FINAL")){
             ret = movimentacaoFinalrepository.mostrarDetalhedePagamentosFinal(ano, mes);
                String detalhe = icRelatorio.equals("INICIAL") ? "Valor Inicial" : "Valor final";
                int pos =  icRelatorio.equals("INICIAL") ? 1 : 2;

             for(Object[] o : ret){
                BasFluxoFinanceiroDetalhadoDto dto = BasFluxoFinanceiroDetalhadoDto.builder()
                .bancoConta(o[0].toString())
                .dsTipoMovimentacao(detalhe)
                .valor((BigDecimal)o[pos])
                .build();
            dtos.add(dto);
        }

        



        }else{
             if(icRelatorio.equals("APLICACAO")){
                ret = movimentacaoFinalrepository.mostrarDetalhedePagamentosParaAplicacao(ano, mes);
             }
             if(icRelatorio.equals("RESGATE")){
                ret = movimentacaoFinalrepository.mostrarDetalhedePagamentosParaResgate(ano, mes);
             }

            if(!icRelatorio.equals("APLICACAO") && !icRelatorio.equals("RESGATE")){
               ret = movimentacaoFinalrepository.mostrarDetalhedePagamentos(ano, mes, icRelatorio);
             }

            for(Object[] o : ret){
                BasFluxoFinanceiroDetalhadoDto dto = BasFluxoFinanceiroDetalhadoDto.builder()
                    .bancoConta(o[0].toString())
                    .dsTipoMovimentacao(o[1].toString())
                    .valor((BigDecimal)o[2])
                    .build();
                    dtos.add(dto);
               }
        }
        


       
       
        return dtos;
    }

    @Transactional(readOnly = true)
    public List<BasFluxoFinanceiroMensalDto> listarTabelaMovimentacao(int ano, Long bancoContaId) {
         List<Object[]> saldoDaMovimentacaoAtual = null;
          List<Object[]> listaMovimentacaoMensal = null;
          List<Object[]> saldoAcumaladoMensalve = null; 
         
         if(bancoContaId == null || bancoContaId == 0){
            saldoDaMovimentacaoAtual = movimentacaoFinalrepository.buscarPorcompetenciaInicialApenasContaCorrente(ano);
            listaMovimentacaoMensal = movimentacaoRepository.relatorioDeMOvimentacaoMensalPorAno(ano);
            saldoAcumaladoMensalve = movimentacaoRepository.somatoriaSaldoFinal(ano);
         }else{
            saldoDaMovimentacaoAtual = movimentacaoFinalrepository.buscarPorcompetenciaInicialApenasContaCorrenteBancoContaId(ano, bancoContaId);
            BasBancoConta basBancoConta = bancoContaRespRepository.findById(bancoContaId).get();

            listaMovimentacaoMensal = movimentacaoRepository.relatorioDeMOvimentacaoMensalPorAnoBancoContaId(ano, basBancoConta.getBanco().getId(), basBancoConta.getConta().getId());
            saldoAcumaladoMensalve = movimentacaoRepository.somatoriaSaldoFinal(ano,bancoContaId);
         }
            
            int i = 0;
            
            String[] meses = {"Janeiro", "Fevereiro", "Março", "Abril","Maio","Junho","Julho","Agosto","Setembro","Outubro","Novembro", "Dezembro"};

            List<BasFluxoFinanceiroMensalDto> listafluxoFinanceiroMensalDto = new ArrayList<>();

            
            for(Object[] o : listaMovimentacaoMensal){
                BigDecimal saldoAnterior = toBigDecimal(saldoDaMovimentacaoAtual.get(i)[1]); // o sistema pega a movimentacao
                                
                BigDecimal vlRenda = toBigDecimal(o[1]); 
                BigDecimal vlRendimentoCorrente = toBigDecimal(o[2]); 
                BigDecimal vlCredito = toBigDecimal(o[3]) ; 
                vlCredito = vlCredito.add(vlRendimentoCorrente);
                
                BigDecimal vlTotalCredito = saldoAnterior.add(vlCredito).add(vlRenda);
                
                BigDecimal vlDebito = toBigDecimal(o[4]); 
                BigDecimal vlMensal = toBigDecimal(o[5]); 
                BigDecimal vlTotalDebito = vlMensal.add(vlDebito);

                BigDecimal vlAplicacao =toBigDecimal(o[6]); 
                BigDecimal vlResgate = toBigDecimal(o[7]); 
                BigDecimal vlPaganeotResgate = toBigDecimal(o[10]);

                vlResgate = vlResgate.add(vlPaganeotResgate);

                BigDecimal vlRendimento = toBigDecimal(o[8]); 
                BigDecimal vlRendimentoNegativo = toBigDecimal(o[9]); 
                BigDecimal vlTotalRendimento = vlRendimento.subtract(vlRendimentoNegativo);

               
                BigDecimal vlSaldoFinal = vlTotalCredito.subtract(vlTotalDebito).subtract(vlAplicacao).add(vlResgate);
                BigDecimal vlSaldoFinalAcumalado = toBigDecimal(saldoAcumaladoMensalve.get(i)[1]); 

                BigDecimal saldoFinalMovimentacaoFinal = toBigDecimal(saldoDaMovimentacaoAtual.get(i)[2]);   // verificar o saldo final
              
                
                BasFluxoFinanceiroMensalDto fluxoFinanceiroMensalDto = BasFluxoFinanceiroMensalDto.builder()
                    .mes(meses[i])
                    .saldoAnterior(saldoAnterior.doubleValue())
                    .credito(vlCredito.doubleValue())
                    .renda(vlRenda.doubleValue())
                    .totalCredito(vlTotalCredito.doubleValue())
                    .mensal(vlMensal.doubleValue())
                    .debito(vlDebito.doubleValue())
                    .totalDebito(vlTotalDebito.doubleValue())
                    .aplicacao(vlAplicacao.doubleValue())
                    .resgate(vlResgate.doubleValue())
                    .rendimento(vlRendimento.doubleValue())
                    .rendimentoNegativo(vlRendimentoNegativo.doubleValue())
                    .totalRendimento(vlTotalRendimento.doubleValue())
                    .saldoFinal(vlSaldoFinal.doubleValue())
                    .saldoFinalMovimentacao(vlSaldoFinalAcumalado.doubleValue())
                    .icCorreto(vlSaldoFinal.equals(saldoFinalMovimentacaoFinal))
                .build();

                System.out.println(saldoFinalMovimentacaoFinal + " " + vlSaldoFinal + " - " + vlSaldoFinal.equals(saldoFinalMovimentacaoFinal)) ;

                i++;
                listafluxoFinanceiroMensalDto.add(fluxoFinanceiroMensalDto);
            }


        return listafluxoFinanceiroMensalDto;
    }




    


   
}
