CREATE UNIQUE INDEX uq_one_aluno_per_matricula_ativa
    ON matricula (id_aluno)
    WHERE status in ('ATIVA')