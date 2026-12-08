package org.pires.springstudy.user.repository;


import org.pires.springstudy.infrastructure.config.roles.UserRole;
import org.pires.springstudy.user.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    boolean existsByidentificadorLogin(String identificadorLogin); // repositorio sempre deve retornar a entidade

    Optional<Usuario> findByIdentificadorLogin(String identificadorLogin);


    @Transactional// n sei oq faz
    void deleteUserByIdentificadorLogin(String identificadorLogin);
    
    boolean existsByRole(UserRole role);
}