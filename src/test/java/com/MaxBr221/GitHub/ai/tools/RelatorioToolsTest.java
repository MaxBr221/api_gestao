package com.MaxBr221.GitHub.ai.tools;

import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioResponseDTO;
import com.MaxBr221.GitHub.model.CategoriaDespesa;
import com.MaxBr221.GitHub.model.Despesa;
import com.MaxBr221.GitHub.repository.DespesaRepository;
import com.MaxBr221.GitHub.service.RelatorioService;
import com.MaxBr221.GitHub.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RelatorioToolsTest {

    @Mock
    private RelatorioService relatorioService;

    @Mock
    private DespesaRepository despesaRepository;

    @InjectMocks
    private RelatorioTools relatorioTools;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @DisplayName("Deve consultar faturamento normalizando datas ISO e invertidas")
    void shouldQueryRevenueWithNormalizedDates() {
        LocalDate inicio = LocalDate.of(2026, 11, 27);
        LocalDate fim = LocalDate.of(2026, 12, 27);
        RelatorioResponseDTO esperado = new RelatorioResponseDTO(new BigDecimal("1800.00"), 36, "Corte");

        when(relatorioService.relatorioPorPeriodo(inicio, fim)).thenReturn(esperado);

        RelatorioResponseDTO resultado = relatorioTools.relatorioPorPeriodo("27/12/2026", "2026-11-27");

        assertThat(resultado).isEqualTo(esperado);
        verify(relatorioService).relatorioPorPeriodo(inicio, fim);
    }

    @Test
    @DisplayName("Deve consultar despesas do proprietário autenticado no período")
    void shouldQueryExpensesForCurrentTenant() {
        TenantContext.setTenantId(42L);
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 27);

        Despesa d1 = new Despesa();
        d1.setValor(new BigDecimal("120.50"));
        d1.setCategoria(CategoriaDespesa.ENERGIA);

        Despesa d2 = new Despesa();
        d2.setValor(new BigDecimal("79.50"));
        d2.setCategoria(CategoriaDespesa.INTERNET);

        when(despesaRepository.findByDataBetweenAndProprietarioId(inicio, fim, 42L))
                .thenReturn(List.of(d1, d2));

        RelatorioTools.ResumoDespesasPeriodoDTO resumo =
                relatorioTools.consultarDespesasPorPeriodo("2026-12-01", "2026-12-27");

        assertThat(resumo.totalDespesas()).isEqualByComparingTo("200.00");
        assertThat(resumo.quantidadeDespesas()).isEqualTo(2);
        assertThat(resumo.principalCategoria()).isEqualTo("ENERGIA");
    }
}
