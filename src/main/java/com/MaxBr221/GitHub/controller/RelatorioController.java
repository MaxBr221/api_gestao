package com.MaxBr221.GitHub.controller;

import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioSemanalResponseDTO;
import com.MaxBr221.GitHub.dtos.entitysDTO.ServicosRealizado;
import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioResponseDTO;
import com.MaxBr221.GitHub.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/relatorio")
@RequiredArgsConstructor
@Slf4j
public class RelatorioController {
    private final RelatorioService relatorioService;

    @GetMapping("/diario")
    public ResponseEntity<RelatorioResponseDTO> relatorioDiario(){
        RelatorioResponseDTO relatorioResponseDTO = relatorioService.relatorioDiario();
        log.info("Listando relatorio diario!");
        return ResponseEntity.ok(relatorioResponseDTO);
    }
    @GetMapping("/mensal")
    public ResponseEntity<RelatorioResponseDTO> relatorioMensal(){
        RelatorioResponseDTO relatorioResponseDTO = relatorioService.relatorioMensal();
        log.info("Listando relatorio mensal!");
        return ResponseEntity.ok(relatorioResponseDTO);
    }
    @GetMapping("/anual")
    public ResponseEntity<RelatorioResponseDTO> relatorioAnual(){
        RelatorioResponseDTO relatorioResponseDTO = relatorioService.relatorioAnual();
        log.info("Listando relatorio anual!");
        return ResponseEntity.ok(relatorioResponseDTO);
    }
    @GetMapping("/semanal")
    public ResponseEntity<List<RelatorioSemanalResponseDTO>> relatoriosemanal(){
        List<RelatorioSemanalResponseDTO> relatorioSemanalDTO = relatorioService.relatorioSemanal();
        log.info("Listando relatorio semanal!");
        return ResponseEntity.ok(relatorioSemanalDTO);
    }
    @GetMapping("/servicodehoje")
    public ResponseEntity<List<ServicosRealizado>> servicosDeHoje(){
        List<ServicosRealizado> servicos = relatorioService.servicosRealizadoHoje();
        log.info("Listando serviços realizados no dia de hoje!");
        return ResponseEntity.ok(servicos);
    }
    @GetMapping("/periodo")
    public ResponseEntity<RelatorioResponseDTO> relatorioPorPeriodo(@RequestBody LocalDate inicio,
                                                                    @RequestBody LocalDate fim){
        RelatorioResponseDTO relatorioPeriodo = relatorioService.relatorioPorPeriodo(inicio, fim);
        log.info("Buscando relatorio por periodo");
        return ResponseEntity.ok(relatorioPeriodo);
    }

}
