package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.dtos.entitysDTO.AtendimentoServicoRequestDTO;
import com.MaxBr221.GitHub.dtos.entitysDTO.AtendimentoServicoResponseDTO;
import com.MaxBr221.GitHub.exception.EventFullException;
import com.MaxBr221.GitHub.exception.ResourceNotFoundException;
import com.MaxBr221.GitHub.model.Atendimento;
import com.MaxBr221.GitHub.model.AtendimentoServico;
import com.MaxBr221.GitHub.repository.AtendimentoServicoRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.MaxBr221.GitHub.tenant.TenantContext.getTenantId;

@Service
@RequiredArgsConstructor
public class AtendimentoServicoService {
    private final AtendimentoServicoRepository atendimentoServicoRepository;

    @Transactional
    public AtendimentoServicoResponseDTO create(AtendimentoServicoRequestDTO atendimento){
        if(atendimentoServicoRepository.existsByIdAndAtendimentoProprietarioId(atendimento.atendimentoId(),getTenantId())){
            throw new EventFullException("Atendimento já criado!");
        }
        AtendimentoServico novoAtendimento = new AtendimentoServico();
        BeanUtils.copyProperties(atendimento, novoAtendimento);
        AtendimentoServico atendimentoSalvo = atendimentoServicoRepository.save(novoAtendimento);
        return new AtendimentoServicoResponseDTO(atendimentoSalvo);

    }
    public AtendimentoServicoResponseDTO findById(Long id){
        AtendimentoServico atendimentoServico = buscarAtendimentoServico(id);
        return new AtendimentoServicoResponseDTO(atendimentoServico);
    }
    public List<AtendimentoServicoResponseDTO> findAll(){
        return atendimentoServicoRepository.findAllByAtendimentoProprietarioId(getTenantId())
                .stream()
                .map(atendimentoServico -> new AtendimentoServicoResponseDTO(atendimentoServico))
                .toList();
    }
    public void delete(Long id){
        AtendimentoServico atendimentoServico = buscarAtendimentoServico(id);
        atendimentoServicoRepository.delete(atendimentoServico);
    }
    private AtendimentoServico buscarAtendimentoServico(Long id){
        return atendimentoServicoRepository.findByIdAndAtendimentoProprietarioId(id, getTenantId())
                .orElseThrow(()-> new ResourceNotFoundException("Atendimento não encotrado!"));
    }

}
