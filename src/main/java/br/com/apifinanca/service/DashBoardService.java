package br.com.apifinanca.service;

import br.com.apifinanca.dto.BasFluxoFinanceiroDetalhadoDto;
import br.com.apifinanca.dto.BasFluxoFinanceiroMensalDto;
import br.com.apifinanca.dto.BasSankeyDto;
import br.com.apifinanca.repository.BasBancoContaRepository;
import br.com.apifinanca.repository.BasMovimentacaoFinalRepository;
import br.com.apifinanca.repository.BasMovimentacaoRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    private BigDecimal realizarSomatoria(List<Object[]> valores) {
        BigDecimal soma = BigDecimal.ZERO;
       for(Object[] o : valores){
        BigDecimal vl = BigDecimal.ZERO;
            if(o[0] != null){
              vl = toBigDecimal(o[0]);
                if(vl.compareTo(BigDecimal.ZERO) < 0){
                    vl = vl.multiply(BigDecimal.valueOf(-1));
                }
            }
            
            soma = soma.add(vl);
            
        }
        return soma;
    }

    @Transactional(readOnly = true)
    public List<BasFluxoFinanceiroMensalDto> listarTabelaMovimentacao(int ano, Long bancoContaId) {
        List<Object[]> saldoDaMovimentacaoAtual = null;
        List<Object[]> saldoAcumaladoMensalve = null; 

        saldoDaMovimentacaoAtual = movimentacaoFinalrepository.buscarPorcompetenciaInicialApenasContaCorrente(ano);
        saldoAcumaladoMensalve = movimentacaoRepository.somatoriaSaldoFinal(ano);

        String[] meses = {"Janeiro", "Fevereiro", "Março", "Abril","Maio","Junho","Julho","Agosto","Setembro","Outubro","Novembro", "Dezembro"};
        List<BasFluxoFinanceiroMensalDto> listafluxoFinanceiroMensalDto = new ArrayList<>();
        
        for(int mes = 1; mes <= saldoDaMovimentacaoAtual.size(); mes++){
            
            List<Object[]> retRendas = movimentacaoRepository.relatorioPorCampo(ano, mes, "RENDA");
            List<Object[]> retContaRendimentos = movimentacaoRepository.relatorioPorCampoApenasContaCorrente(ano, mes, "RENDIMENTO");
            List<Object[]> retCreditos = movimentacaoRepository.relatorioPorCampo(ano, mes, "CREDITO");
            
            List<Object[]> retDebitos = movimentacaoRepository.relatorioPorCampo(ano, mes, "DEBITO");
            List<Object[]> retMensais = movimentacaoRepository.relatorioPorCampo(ano, mes, "MENSAL");

            List<Object[]> retAplicacoes = movimentacaoRepository.relatorioPorCampoApenasContaCorrente(ano, mes, "APLICACAO");
            List<Object[]> retResgates = movimentacaoRepository.relatorioPorCampoApenasResgate(ano, mes);
         
            List<Object[]> retRendimentos = movimentacaoRepository.relatorioPorCampo(ano, mes, "RENDIMENTO");
            List<Object[]> retRendimentosNegativos = movimentacaoRepository.relatorioPorCampo(ano, mes, "RENDIMENTO_NEGATIVO");


            Object[] saldoInicial = saldoDaMovimentacaoAtual.get(mes-1);

            BigDecimal saldoInicialMes = toBigDecimal(saldoInicial[1]);
            BigDecimal saldoFinalMes = toBigDecimal(saldoInicial[2]);
            BigDecimal somatoriaRendas = realizarSomatoria(retRendas);
            BigDecimal somatoriaCreditos = realizarSomatoria(retCreditos);
            BigDecimal somatoriaCreditoRendimentos = realizarSomatoria(retContaRendimentos);
            BigDecimal somatoriaDebitos = realizarSomatoria(retDebitos);
            BigDecimal somatoriaMensais = realizarSomatoria(retMensais);
            BigDecimal somatoriaAplicacoes = realizarSomatoria(retAplicacoes);
            BigDecimal somatoriaResgates = realizarSomatoria(retResgates);
            BigDecimal somatoriaRendimentos = realizarSomatoria(retRendimentos);
            BigDecimal somatoriaRendimentosNegativos = realizarSomatoria(retRendimentosNegativos);

            BigDecimal saldoTotalCredito =  saldoInicialMes.add(somatoriaRendas).add(somatoriaCreditos).add(somatoriaCreditoRendimentos);
            BigDecimal saldoTotalDebito =  somatoriaDebitos.add(somatoriaMensais);
            //System.out.println("Saldo Total de saldoTotalCredito: " + saldoTotalCredito);
            //System.out.println("Saldo Total de saldoInicialMes: " + saldoInicialMes);
            //System.out.println("Saldo Total de somatoriaRendas: " + somatoriaRendas);
            //System.out.println("Saldo Total de somatoriaCreditos: " + somatoriaCreditos);
            //System.out.println("Saldo Total de somatoriaCreditoRendimentos: " + somatoriaCreditoRendimentos);
            
            BigDecimal saldoTotalRendimento = somatoriaRendimentos.subtract(somatoriaRendimentosNegativos);

            BigDecimal saldoFinalCalculado = saldoTotalCredito.subtract(saldoTotalDebito).subtract(somatoriaAplicacoes).add(somatoriaResgates);
            BigDecimal vlSaldoFinalAcumalado = toBigDecimal(saldoAcumaladoMensalve.get(mes-1)[1]); 

            BasFluxoFinanceiroMensalDto dto = BasFluxoFinanceiroMensalDto.builder()
                    .mes(meses[mes - 1])
                    .saldoAnterior(saldoInicialMes.doubleValue())
                    .credito(somatoriaCreditos.doubleValue())
                    .renda(somatoriaRendas.doubleValue())
                    .totalCredito(saldoTotalCredito.doubleValue())
                    .mensal(somatoriaMensais.doubleValue())
                    .debito(somatoriaDebitos.doubleValue())
                    .totalDebito(saldoTotalDebito.doubleValue())
                    .aplicacao(somatoriaAplicacoes.doubleValue())
                    .resgate(somatoriaResgates.doubleValue())
                    .rendimento(somatoriaRendimentos.doubleValue())
                    .rendimentoNegativo(somatoriaRendimentosNegativos.doubleValue())
                    .totalRendimento(saldoTotalRendimento.doubleValue())
                    .saldoFinal(saldoFinalCalculado.doubleValue())
                    .saldoFinalMovimentacao(vlSaldoFinalAcumalado.doubleValue())
                    .icCorreto(saldoFinalCalculado.equals(saldoFinalMes))
                .build();
                listafluxoFinanceiroMensalDto.add(dto);
        }

        return listafluxoFinanceiroMensalDto;
    }


    @Transactional(readOnly = true)
    public List<BasSankeyDto> montarSankay(int ano, int mes) {
        Map<LinkKey, BigDecimal> links = new LinkedHashMap<>();

        for (Object[] linha : movimentacaoFinalrepository.listarEntradasSankey(ano, mes)) {
            String descricao = texto(linha[0]);
            String bancoConta = texto(linha[1]);
            BigDecimal valor = toBigDecimal(linha[2]);
            if (descricao == null || bancoConta == null || valor == null) {
                continue;
            }

            adicionarLink(links, descricao, bancoConta, valor);
            adicionarLink(links, bancoConta, "Corrente", valor);
        }

        for (Object[] linha : movimentacaoFinalrepository.listarSaidasSankey(ano, mes)) {
            String tipoMovimentacao = texto(linha[0]);
            String investimento = texto(linha[1]);
            BigDecimal valor = toBigDecimal(linha[2]);
            if (tipoMovimentacao == null || valor == null) {
                continue;
            }

            adicionarLink(links, "Corrente", tipoMovimentacao, valor);
            if (investimento != null) {
                adicionarLink(links, tipoMovimentacao, investimento, valor);
            }
        }

        return links.entrySet().stream()
                .map(entry -> new BasSankeyDto(entry.getKey().origem(), entry.getKey().destino(), entry.getValue()))
                .toList();
    }

    private void adicionarLink(Map<LinkKey, BigDecimal> links, String origem, String destino, BigDecimal valor) {
        links.merge(new LinkKey(origem, destino), valor, BigDecimal::add);
    }

    private String texto(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().trim();
        return texto.isEmpty() ? null : texto;
    }

    private record LinkKey(String origem, String destino) {
    }
}
