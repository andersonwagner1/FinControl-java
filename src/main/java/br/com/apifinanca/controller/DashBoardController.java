package br.com.apifinanca.controller;

import br.com.apifinanca.dto.BasFluxoFinanceiroDetalhadoDto;
import br.com.apifinanca.dto.BasFluxoFinanceiroMensalDto;
import br.com.apifinanca.dto.RetornoDto;
import br.com.apifinanca.service.DashBoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = {"http://localhost:4200", "http://127.0.0.1:4200"})
@Tag(name = "DashBoardController")
public class DashBoardController {

    private final DashBoardService service;

    public DashBoardController(DashBoardService service) {
        this.service = service;
    }

    

    @GetMapping("/tabela/{ano}/{bancoContaId}")
    @Operation(summary = "Lista movimentações da tabela")
    public ResponseEntity<RetornoDto<List<BasFluxoFinanceiroMensalDto>>> listarTabelaMovimentacao(
            @PathVariable int ano,
            @PathVariable Long bancoContaId
    ) {
         List<BasFluxoFinanceiroMensalDto> ret = service.listarTabelaMovimentacao(ano, bancoContaId);
        return ResponseEntity.ok(new RetornoDto<>(
                true,
                "Movimentações listadas com sucesso",
                ret
        ));
    }


        @GetMapping("/tabela-detalhe/{ano}/{mes}/{icRelatorio}")
    @Operation(summary = "Lista movimentações da tabela")
    public ResponseEntity<RetornoDto<List<BasFluxoFinanceiroDetalhadoDto>>> listarDetalhesPagamentos(
            @PathVariable int ano,
            @PathVariable int mes,
            @PathVariable String icRelatorio
    ) {
         List<BasFluxoFinanceiroDetalhadoDto> ret = service.mostrarDetalhedePagamentos(ano, mes, icRelatorio);
        return ResponseEntity.ok(new RetornoDto<>(
                true,
                "Movimentações listadas com sucesso",
                ret
        ));
    }



       /*@GetMapping("/tabela-detalhe/{ano}/{mes}/{icRelatorio}")
    @Operation(summary = "Lista movimentações da tabela")
    public ResponseEntity<RetornoDto<List<BasFluxoFinanceiroDetalhadoDto>>> listarDetalhesPagamentos(
            @PathVariable int ano,
            @PathVariable int mes,
            @PathVariable String icRelatorio
    ) {
         List<BasFluxoFinanceiroDetalhadoDto> ret = service.mostrarDetalhedePagamentos(ano, mes, icRelatorio);
        return ResponseEntity.ok(new RetornoDto<>(
                true,
                "Movimentações listadas com sucesso",
                ret
        ));
    }
*/
   
}
