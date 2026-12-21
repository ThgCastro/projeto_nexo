package org.curso.ecommerce.projeto_nexo.usuario.application.service;

import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.usuario.application.dto.UsuarioRequestDTO;
import org.curso.ecommerce.projeto_nexo.usuario.application.dto.UsuarioResponseDTO;
import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.entity.Role;
import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.entity.Usuario;
import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dto){
        if (repository.existsByEmail(dto.email())){
            throw new IllegalArgumentException("Usuário já existe com esse e-mail");
        }
        Usuario usuario = new Usuario();
        usuario.setClerkId(dto.clerkId());
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setRole(Role.USUARIO);

        Usuario salvo = repository.save(usuario);
        return UsuarioResponseDTO.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos(){
        return repository.findAll()
                .stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public void criarSeNaoExistir(String clerkId, String nome, String email){
        if (repository.findByClerkId(clerkId).isPresent()){
            return;
        }
        String nomeValido = (nome == null || nome.isBlank())
                ? email.split("@")[0]
                : nome.trim();
        Usuario usuario = new Usuario();
        usuario.setClerkId(clerkId);
        usuario.setEmail(email);
        usuario.setNome(nomeValido);
        usuario.setRole(Role.USUARIO);
        repository.save(usuario);
    }
}
