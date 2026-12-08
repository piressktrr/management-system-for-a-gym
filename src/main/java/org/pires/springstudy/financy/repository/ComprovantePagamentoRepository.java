package org.pires.springstudy.financy.repository;

import org.pires.springstudy.financy.entity.ComprovantePagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ComprovantePagamentoRepository extends JpaRepository<ComprovantePagamento, UUID> {
}
