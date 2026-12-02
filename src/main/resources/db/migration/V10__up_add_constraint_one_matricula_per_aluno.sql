CREATE UNIQUE INDEX uq_one_aluno_per_matricula_ativa
    ON matricula (id_aluno)
    WHERE status in ('ATIVA');

CREATE UNIQUE INDEX  uq_one_matricula_plano_per_matricula
ON matricula_plano (id_matricula) WHERE matricula_plano.id_matricula
IS DISTINCT FROM matricula_plano.id_matricula;

CREATE UNIQUE INDEX uq_one_cobranca_pendente_per_aluno
ON cobranca (id_matricula_plano)

ALTER TABLE pagamento ADD COLUMN id_usuario uuid;
ALTER TABLE pagamento ADD CONSTRAINT fk_pagamento_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id);