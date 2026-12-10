CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    login VARCHAR(100) NOT NULL,
    senha VARCHAR(255) NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_login UNIQUE (login)
);

-- usuário de teste: login admin@medpro.com / senha 123456 (BCrypt)
INSERT INTO usuarios (login, senha) VALUES ('admin@medpro.com', '$2a$10$x6SQ9R9YXwoto2tD6f5E6eaJG.GdJqszPRuYEhduipSHYSmfAmPMK');
