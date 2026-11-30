package org.pires.springstudy.infrastructure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Fetch;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "aviso")
public class Aviso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cobranca", nullable = false)
    private Cobranca cobranca;

    @Column(nullable = false)
    private String cpfAluno;

    @Column(nullable = false)
    private LocalDateTime diaDoAviso;



}
