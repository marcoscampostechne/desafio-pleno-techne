INSERT INTO T_DISCIPLINA (
    ID_CURSO,
    COD_DISCIPLINA,
    NOME_DISCIPLINA,
    CARGA_HORARIA,
    NUM_PERIODO,
    ATIVO
) VALUES
    -- ADS-SP (ID_CURSO = 1)
    (1, 'ALG-01',  'Algoritmos e Lógica de Programação', 80, 1, 1),
    (1, 'BD-01',   'Banco de Dados I',                   80, 2, 1),
    (1, 'POO-01',  'Programação Orientada a Objetos',    80, 2, 1),
    (1, 'WEB-01',  'Desenvolvimento Web',                80, 3, 1),
    -- ENG-SP (ID_CURSO = 2)
    (2, 'REQ-01',  'Engenharia de Requisitos',           60, 1, 1),
    (2, 'ARQ-01',  'Arquitetura de Software',            80, 3, 1),
    (2, 'QUAL-01', 'Qualidade de Software',              60, 4, 1),
    -- ADS-RJ (ID_CURSO = 3)
    (3, 'ALG-01',  'Algoritmos e Lógica de Programação', 80, 1, 1),
    (3, 'BD-01',   'Banco de Dados I',                   80, 2, 1),
    (3, 'RED-01',  'Redes de Computadores',              60, 3, 1),
    -- GTI-BH (ID_CURSO = 4)
    (4, 'GOV-01',  'Governança de TI',                   60, 1, 1),
    (4, 'INF-01',  'Infraestrutura de TI',               80, 2, 1),
    -- ADS-POA (ID_CURSO = 5)
    (5, 'ALG-01',  'Algoritmos e Lógica de Programação', 80, 1, 1),
    (5, 'POO-01',  'Programação Orientada a Objetos',    80, 2, 1);
