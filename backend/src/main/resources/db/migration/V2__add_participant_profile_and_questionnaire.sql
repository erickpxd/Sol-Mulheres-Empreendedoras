CREATE TABLE participant_profiles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    nome_completo VARCHAR(160) NOT NULL,
    email VARCHAR(180) NOT NULL,
    telefone VARCHAR(30) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    data_nascimento DATE NOT NULL,
    idade INTEGER NOT NULL,
    rua VARCHAR(180) NOT NULL,
    bairro VARCHAR(120) NOT NULL,
    cidade VARCHAR(120) NOT NULL,
    cep VARCHAR(12) NOT NULL,
    nivel_escolaridade VARCHAR(80) NOT NULL,
    nome_empresa VARCHAR(180),
    cnpj VARCHAR(18),
    segmento VARCHAR(120),
    produtos_ou_servicos TEXT,
    aceite_lgpd BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_participant_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
);

UPDATE enrollments
SET status = 'PENDING_QUESTIONNAIRE'
WHERE status = 'PENDING';

UPDATE enrollments
SET status = 'COMPLETED'
WHERE status = 'CONFIRMED';

ALTER TABLE enrollments
    ADD CONSTRAINT uk_enrollments_user_course UNIQUE (user_id, course_id);

CREATE TABLE socio_economic_questionnaires (
    id UUID PRIMARY KEY,
    enrollment_id UUID NOT NULL UNIQUE,
    estado_civil VARCHAR(80),
    raca_cor VARCHAR(80),
    comunidade_tradicional VARCHAR(160),
    possui_deficiencia BOOLEAN NOT NULL,
    qual_deficiencia VARCHAR(160),
    bairro_municipio VARCHAR(160),
    quantidade_filhos_dependentes INTEGER,
    zona_residencia VARCHAR(60),
    grau_escolaridade VARCHAR(80),
    fez_curso_capacitacao BOOLEAN NOT NULL,
    cursos_capacitacao TEXT,
    participou_programa_empreendedorismo BOOLEAN NOT NULL,
    qual_programa VARCHAR(180),
    renda_mensal_individual NUMERIC(12, 2),
    renda_mensal_familiar NUMERIC(12, 2),
    fontes_renda TEXT,
    tipo_moradia VARCHAR(80),
    acessos_casa TEXT,
    area_negocio VARCHAR(120),
    tempo_negocio VARCHAR(80),
    negocio_formalizado BOOLEAN NOT NULL,
    quantidade_pessoas_trabalham INTEGER,
    faturamento_mensal NUMERIC(12, 2),
    recebeu_apoio_financeiro BOOLEAN NOT NULL,
    dificuldade_credito BOOLEAN NOT NULL,
    quais_dificuldades_credito TEXT,
    fez_investimento_negocio BOOLEAN NOT NULL,
    acesso_tecnologia TEXT,
    usa_redes_sociais BOOLEAN NOT NULL,
    redes_sociais_utilizadas TEXT,
    participa_associacao BOOLEAN NOT NULL,
    recebe_apoio_familia_comunidade BOOLEAN NOT NULL,
    acredita_rede_apoio BOOLEAN NOT NULL,
    principais_dificuldades TEXT,
    oportunidades_crescimento TEXT,
    expectativas_programa TEXT,
    renda_ou_qualidade_melhorou BOOLEAN NOT NULL,
    gera_empregos BOOLEAN NOT NULL,
    sofreu_preconceito_genero BOOLEAN NOT NULL,
    divisao_tempo_tarefas_negocio TEXT,
    sentimento_apos_projeto TEXT,
    aceite_lgpd BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_questionnaires_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments (id)
);
