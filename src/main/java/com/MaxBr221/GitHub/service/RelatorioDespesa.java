package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioDespesaResponseDTO;
import com.MaxBr221.GitHub.model.Despesa;
import com.MaxBr221.GitHub.repository.DespesaRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static com.MaxBr221.GitHub.tenant.TenantContext.getTenantId;

@Service
@RequiredArgsConstructor
public class RelatorioDespesa {

    private final DespesaRepository despesaRepository;
    private final ZoneId zone = ZoneId.of("America/Sao_Paulo");

    public RelatorioDespesaResponseDTO relatorioMensal(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDate primeiroDia = hoje.withDayOfMonth(1);
        LocalDate ultimoDia = hoje.withDayOfMonth(hoje.lengthOfMonth());
        List<Despesa> despesa = despesaRepository.findAllByProprietarioId(getTenantId());

        return montarRelatorio(despesa, primeiroDia, ultimoDia);

    }
    public RelatorioDespesaResponseDTO despesaSemanal(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDate segunda = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domingo = segunda.plusDays(6);

        List<Despesa> despesas = despesaRepository.findByDataBetweenAndProprietarioId(segunda, domingo, getTenantId());
        return montarRelatorio(despesas, segunda, domingo);


    }
    public RelatorioDespesaResponseDTO despesaAnual(){
        LocalDate hoje = LocalDate.now(zone);
        LocalDate inicio = hoje.withDayOfMonth(1);
        LocalDate fim = hoje.withDayOfMonth(hoje.lengthOfMonth());
        List<Despesa> despesas = despesaRepository.findAllByProprietarioId(getTenantId());

        return montarRelatorio(despesas, inicio, fim);

    }
    private RelatorioDespesaResponseDTO montarRelatorio(List<Despesa> despesas,
                                                        LocalDate inicio,
                                                        LocalDate fim){
        BigDecimal valorDespesa = BigDecimal.ZERO;
        for(Despesa despesa: despesas){
            valorDespesa = valorDespesa.add(despesa.getValor());
        }
        List<Despesa> despesaList = despesaRepository.findByDataBetweenAndProprietarioId(inicio, fim, getTenantId());
        String despesa =
                despesaList.isEmpty()
                        ? null
                        : despesaList.get(0).getCategoria().name();
        return new RelatorioDespesaResponseDTO(valorDespesa, despesa);
    }
}
