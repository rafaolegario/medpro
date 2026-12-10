CREATE TABLE consultas (
    id BIGSERIAL NOT NULL,
    medico_id BIGINT NOT NULL,
    paciente_id BIGINT NOT NULL,
    data_hora TIMESTAMP NOT NULL,
    cancelada BOOLEAN NOT NULL DEFAULT FALSE,
    motivo_cancelamento SMALLINT,

    PRIMARY KEY (id),
    CONSTRAINT fk_consultas_medico_id FOREIGN KEY (medico_id) REFERENCES medicos(id),
    CONSTRAINT fk_consultas_paciente_id FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
);
