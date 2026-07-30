-- Cursos novos para testes de vagas limitadas
INSERT INTO T_CURSO (
    ID_UNIDADE_ENSINO,
    COD_CURSO,
    NOME_CURSO,
    DESCRICAO,
    CARGA_HORARIA,
    MODALIDADE,
    ATIVO
) VALUES
    (1, 'CDD-SP', 'Ciência de Dados',  'Formação em análise de dados, estatística e aprendizado de máquina.', 2400, 'PRESENCIAL', 1),
    (2, 'SEG-RJ', 'Cibersegurança',    'Formação em segurança da informação, redes e defesa cibernética.',  2000, 'HIBRIDO',    1);

-- Disciplinas do curso Ciência de Dados (ID_CURSO = 6)
INSERT INTO T_DISCIPLINA (
    ID_CURSO,
    COD_DISCIPLINA,
    NOME_DISCIPLINA,
    CARGA_HORARIA,
    NUM_PERIODO,
    ATIVO
) VALUES
    (6, 'EST-01',  'Estatística Aplicada',              80, 1, 1),
    (6, 'PYT-01',  'Python para Análise de Dados',      80, 1, 1),
    (6, 'ML-01',   'Aprendizado de Máquina',            80, 2, 1),
    (6, 'VIS-01',  'Visualização de Dados',             60, 3, 1);

-- Disciplinas do curso Cibersegurança (ID_CURSO = 7)
INSERT INTO T_DISCIPLINA (
    ID_CURSO,
    COD_DISCIPLINA,
    NOME_DISCIPLINA,
    CARGA_HORARIA,
    NUM_PERIODO,
    ATIVO
) VALUES
    (7, 'CRI-01',  'Criptografia',                      60, 1, 1),
    (7, 'PEN-01',  'Testes de Intrusão',                80, 2, 1),
    (7, 'SOC-01',  'Operações de Segurança (SOC)',      80, 3, 1),
    (7, 'FOR-01',  'Forense Digital',                   60, 4, 1);

-- Turmas com poucas vagas (3 a 5) para testes
INSERT INTO T_TURMA (
    ID_CURSO,
    COD_TURMA,
    NOME_TURMA,
    ANO_LETIVO,
    SEMESTRE,
    TURNO,
    VAGAS,
    DATA_INICIO,
    DATA_FIM,
    ATIVO
) VALUES
    (6, 'CDD-SP-2026-1A', 'CDD SP 2026/1 - Turma A', 2026, 1, 'NOTURNO',  3, '2026-02-02', '2026-06-30', 1),
    (6, 'CDD-SP-2026-1B', 'CDD SP 2026/1 - Turma B', 2026, 1, 'MATUTINO', 5, '2026-02-02', '2026-06-30', 1),
    (7, 'SEG-RJ-2026-1A', 'SEG RJ 2026/1 - Turma A', 2026, 1, 'NOTURNO',  4, '2026-02-09', '2026-07-03', 1);
