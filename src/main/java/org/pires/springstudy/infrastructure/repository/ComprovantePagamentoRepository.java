package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.ComprovantePagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ComprovantePagamentoRepository extends JpaRepository<ComprovantePagamento, UUID> {
}
