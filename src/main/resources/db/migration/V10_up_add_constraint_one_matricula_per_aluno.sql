ALTER TABLE matricula
    ADD constraint uk_aluno UNIQUE (id_aluno, status);
