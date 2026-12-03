ALTER TABLE pagamento
    ADD COLUMN id_usuario uuid;
ALTER TABLE pagamento
    ADD CONSTRAINT fk_pagamento_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id);

ALTER TABLE pagamento
    ADD CONSTRAINT ck_if_dinheiro_usuario CHECK (pagamento.metodo_pagamento IN ('DINHEIRO') AND id_usuario IS NOT NULl
        OR pagamento.metodo_pagamento IN ('CARTAO_DEBITO', 'CARTAO_CREDITO', 'PIX'))