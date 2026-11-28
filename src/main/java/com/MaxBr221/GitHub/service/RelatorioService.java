package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioSemanalResponseDTO;
import com.MaxBr221.GitHub.dtos.entitysDTO.ServicosRealizado;
import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioResponseDTO;
import com.MaxBr221.GitHub.model.Atendimento;
import com.MaxBr221.GitHub.repository.AtendimentoRepository;
import com.MaxBr221.GitHub.repository.AtendimentoServicoRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RelatorioService {
    private final AtendimentoServicoRepository atendimentoServicoRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final ZoneId zone = ZoneId.of("America/Sao_Paulo");

    public RelatorioResponseDTO relatorioDiario(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDateTime inicio = hoje.atStartOfDay();

        LocalDateTime fim = hoje.atTime(LocalTime.MAX);
        if(!verificaData(inicio, fim)){
            throw new IllegalArgumentException("Data digitada está incorreta!");
        }
        List<Atendimento> atendimentosDoDia = buscarAtendimentos(inicio, fim);
        return montarRelatorio(atendimentosDoDia, inicio, fim);
    }

    public RelatorioResponseDTO relatorioMensal(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDate primeiroDia = hoje.withDayOfMonth(1);
        LocalDate ultimoDia = hoje.withDayOfMonth(hoje.lengthOfMonth());
        if(!verificaData(primeiroDia, ultimoDia)){
            throw new IllegalArgumentException("Data digitada está incorreta!");
        }
        List<Atendimento> atendimentosDoMes = buscarAtendimentos(primeiroDia.atStartOfDay(), ultimoDia.atTime(LocalTime.MAX));

        return montarRelatorio(atendimentosDoMes, primeiroDia.atStartOfDay(), ultimoDia.atTime(LocalTime.MAX));
    }
    public RelatorioResponseDTO relatorioAnual(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDate primeiroDia = hoje.withDayOfYear(1);
        LocalDate ultimoDia = hoje.withDayOfYear(hoje.lengthOfYear());
        if(!verificaData(primeiroDia, ultimoDia)){
            throw new IllegalArgumentException("Data digitada está incorreta!");
        }
        List<Atendimento> atendimentosDoMes = buscarAtendimentos(primeiroDia.atStartOfDay(), ultimoDia.atTime(LocalTime.MAX));

        return montarRelatorio(atendimentosDoMes, primeiroDia.atStartOfDay(), ultimoDia.atTime(LocalTime.MAX));
    }
    public List<RelatorioSemanalResponseDTO> relatorioSemanal(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDate segunda = hoje.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
        );
        LocalDate domingo = segunda.plusDays(6);

        return faturamentoSemanal(segunda, domingo);
    }
    public RelatorioResponseDTO relatorioPorPeriodo(LocalDate inicio, LocalDate fim){
        if(!verificaData(inicio, fim)){
            throw new IllegalArgumentException("Data digitada está incorreta!");
        }
        LocalDateTime dataInicio = inicio.atStartOfDay();
        LocalDateTime dataFinal = fim.atTime(LocalTime.MAX);

        List<Atendimento> atendimentos = buscarAtendimentos(dataInicio, dataFinal);
        return montarRelatorio(atendimentos, dataInicio, dataFinal);
    }
    public List<ServicosRealizado> servicosRealizadoHoje(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDateTime inicio = hoje.atStartOfDay();
        LocalDateTime fim = hoje.atTime(LocalTime.MAX);

        return atendimentoServicoRepository.findServicoRealizado(getTenantId(), inicio, fim);
    }
    //sobrecarga de metodos
    private boolean verificaData(LocalDate inicio, LocalDate fim) {
        return inicio != null
                && fim != null
                && !inicio.isAfter(fim);

    }
    private List<RelatorioSemanalResponseDTO> faturamentoSemanal(LocalDate segunda, LocalDate domingo){
        if(!verificaData(segunda, domingo)){
            throw new IllegalArgumentException("Data digitada está incorreta!");
        }
        List<Atendimento> atendimentoSemanais = buscarAtendimentos(
                segunda.atStartOfDay(),
                domingo.atTime(LocalTime.MAX));

        Map<DayOfWeek, BigDecimal> faturamentoPorDia = atendimentoSemanais.stream()
                .collect(Collectors.groupingBy(
                        atendimento -> atendimento.getDataServico().getDayOfWeek(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Atendimento::getValor,
                                BigDecimal::add
                        )
                ));
        List<RelatorioSemanalResponseDTO> relatorios = Arrays.stream(DayOfWeek.values())
                .map(dia -> new RelatorioSemanalResponseDTO(
                        dia, faturamentoPorDia.getOrDefault(dia, BigDecimal.ZERO)))
                .toList();
        return relatorios;
    }
    //sobrecarga de metodos
    private boolean verificaData(LocalDateTime inicio, LocalDateTime fim) {
        return inicio != null
                && fim != null
                && !inicio.isAfter(fim);
    }
    private RelatorioResponseDTO montarRelatorio(List<Atendimento> atendimentos, LocalDateTime inicio, LocalDateTime fim){
        int contAtendimentos = 0;
        BigDecimal faturamentoRelatorio = BigDecimal.ZERO;
        for(Atendimento a: atendimentos){
            faturamentoRelatorio = faturamentoRelatorio.add(a.getValor());
            contAtendimentos ++;
        }
        Long tenantId = TenantContext.getTenantId();
        List<ServicosRealizado> servicos = atendimentoServicoRepository.findServicoRealizado(tenantId, inicio, fim);

        String servicoMaisRealizado =
                servicos.isEmpty()
                        ? null
                        : servicos.get(0).nome();

        return new RelatorioResponseDTO(faturamentoRelatorio, contAtendimentos, servicoMaisRealizado);
    }
    private Long getTenantId() {
        return TenantContext.getTenantId();
    }
    private List<Atendimento> buscarAtendimentos(LocalDateTime inicio, LocalDateTime fim){
        return atendimentoRepository
                .findByProprietarioIdAndDataServicoBetween(
                        getTenantId(),
                        inicio,
                        fim
                );
    }
}
