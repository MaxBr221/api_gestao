package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.dtos.entitysDTO.DespesaRequestDTO;
import com.MaxBr221.GitHub.dtos.entitysDTO.DespesaResponseDTO;
import com.MaxBr221.GitHub.exception.ResourceNotFoundException;
import com.MaxBr221.GitHub.exception.UnauthorizedException;
import com.MaxBr221.GitHub.model.Despesa;
import com.MaxBr221.GitHub.model.Proprietario;
import com.MaxBr221.GitHub.repository.DespesaRepository;
import com.MaxBr221.GitHub.repository.ProprietarioRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.MaxBr221.GitHub.tenant.TenantContext.getTenantId;

@RequiredArgsConstructor
@Service
public class DespesaService {
    private final DespesaRepository despesaRepository;
    private final ProprietarioRepository proprietarioRepository;

    @Transactional
    public void criarDespesa(DespesaRequestDTO despesaDTO){
        Proprietario proprietario = proprietarioRepository.findById(getTenantId())
                .orElseThrow(()-> new ResourceNotFoundException("Proprietario não encontrado!"));
        if(despesaDTO.data().isAfter(LocalDate.now())){
            throw new UnauthorizedException("Não é possivel criar despesas futuras!");
        }
        Despesa despesa = new Despesa();
        despesa.setDescricao(despesaDTO.descricao());
        despesa.setProprietario(proprietario);
        despesa.setObservacao(despesaDTO.observacao());
        despesa.setValor(despesaDTO.valor());
        despesa.setData(despesaDTO.data());
        despesa.setCategoria(despesaDTO.categoria());
        despesaRepository.save(despesa);
    }

    public DespesaResponseDTO findById(Long id){
        Despesa despesa = buscaDespesa(id);
        return new DespesaResponseDTO(despesa);
    }
    public List<DespesaResponseDTO> findAll(){
        return despesaRepository.findAllByProprietarioId(getTenantId())
                .stream()
                .map(despesa -> new DespesaResponseDTO(despesa))
                .toList();
    }
    public void delete(Long id){
        Despesa despesa = buscaDespesa(id);
        despesaRepository.delete(despesa);
    }
    @Transactional
    public DespesaResponseDTO update(Long id, DespesaRequestDTO despesaDTO){
        Despesa despesa = buscaDespesa(id);
        despesa.setCategoria(despesaDTO.categoria());
        despesa.setDescricao(despesaDTO.descricao());
        despesa.setObservacao(despesaDTO.observacao());
        despesa.setValor(despesaDTO.valor());
        despesa.setData(despesaDTO.data());
        Despesa despesaSalva = despesaRepository.save(despesa);

        return new DespesaResponseDTO(despesaSalva);
    }
    private Despesa buscaDespesa(Long id){
        return despesaRepository.findByIdAndProprietarioId(id, getTenantId())
                .orElseThrow(()-> new ResourceNotFoundException("Proprietario não existente!"));
    }
}
