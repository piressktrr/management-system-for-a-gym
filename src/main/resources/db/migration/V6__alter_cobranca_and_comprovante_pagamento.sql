ALTER TABLE cobranca
    DROP CONSTRAINT fk_cobranca_matricula;

ALTER TABLE comprovante_pagamento
    ADD CONSTRAINT uc_comprovante_pagamento_id_pagamento UNIQUE (id_pagamento);

ALTER TABLE cobranca
    DROP COLUMN id_matricula;

ALTER TABLE comprovante_pagamento
    ALTER COLUMN proxima_renovacao DROP NOT NULL;

ALTER TABLE comprovante_pagamento
    ALTER COLUMN valor_pagamento TYPE DECIMAL(10, 2) USING (valor_pagamento::DECIMAL(10, 2));

