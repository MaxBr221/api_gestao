package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.dtos.entitysDTO.ServicoRequestDTO;
import com.MaxBr221.GitHub.dtos.entitysDTO.ServicoResponseDTO;
import com.MaxBr221.GitHub.exception.EventFullException;
import com.MaxBr221.GitHub.exception.ResourceNotFoundException;
import com.MaxBr221.GitHub.model.Proprietario;
import com.MaxBr221.GitHub.model.Servico;
import com.MaxBr221.GitHub.repository.ProprietarioRepository;
import com.MaxBr221.GitHub.repository.ServicoRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.MaxBr221.GitHub.tenant.TenantContext.getTenantId;

@Service
@RequiredArgsConstructor
public class ServicoService {
    private final ServicoRepository servicoRepository;
    private final ProprietarioRepository proprietarioRepository;

    @Transactional
    public ServicoResponseDTO create(ServicoRequestDTO servicoRequestDTO){
        if(servicoRepository.existsByNomeAndProprietarioId(servicoRequestDTO.nome(), getTenantId())){
            throw new EventFullException("Serviço já cadastrado!");
        }
        Proprietario proprietario = proprietarioRepository.findById(getTenantId())
                .orElseThrow(()-> new ResourceNotFoundException("Proprietario não encontrado!"));

        Servico novoServico = new Servico();
        BeanUtils.copyProperties(servicoRequestDTO, novoServico);
        novoServico.setProprietario(proprietario);
        Servico servicoSalvo = servicoRepository.save(novoServico);

        return new ServicoResponseDTO(servicoSalvo);
    }
    public void delete(Long id){
        Servico servico = buscaServico(id);
        servicoRepository.delete(servico);
    }
    public ServicoResponseDTO findById(Long id){
        Servico servico = buscaServico(id);
        return new ServicoResponseDTO(servico);
    }
    public List<ServicoResponseDTO> findAll(){
        return servicoRepository.findAllByProprietarioId(getTenantId())
                .stream()
                .map(servico -> new ServicoResponseDTO(servico))
                .toList();
    }
    @Transactional
    public ServicoResponseDTO update(Long id, ServicoRequestDTO servicoRequestDTO){
        Servico servico = buscaServico(id);

        servico.setDescricao(servicoRequestDTO.descricao());
        servico.setNome(servicoRequestDTO.nome());
        servico.setPreco(servicoRequestDTO.preco());
        BeanUtils.copyProperties(servicoRequestDTO, servico);
        Servico servicoSalvo = servicoRepository.save(servico);
        return new ServicoResponseDTO(servicoSalvo);
    }
    private Servico buscaServico(Long id){
        return servicoRepository.findByIdAndProprietarioId(id, getTenantId())
                .orElseThrow(()-> new ResourceNotFoundException("Serviço não existente!"));
    }
    
}
