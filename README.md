# Brasa Emboi Tech

Aplicação web acadêmica para gerenciamento de produtos, estoque,
movimentações e vendas do Brasa Emboi. O sistema possui uma API REST
desenvolvida em Java com Spring Boot e uma interface web em HTML, CSS e
JavaScript.

## Autor
Rafael da Silva Silveira

## Funcionalidades

-   Cadastro, listagem, consulta, edição e exclusão de produtos.
-   Controle de estoque por unidade ou quilograma (KG).
-   Registro e consulta de entradas e saídas de estoque.
-   Registro de vendas com diferentes formas de pagamento.
-   Atualização do estoque após a realização de uma venda.
-   Consulta do histórico de vendas e movimentações.
-   Exportação de produtos e vendas em arquivos JSON para download.
-   Validação de dados enviados à API.

## Tecnologias

-   Java 21
-   Spring Boot
-   Spring Web MVC
-   Spring Data JPA / Hibernate
-   Jakarta Bean Validation
-   Banco de dados H2
-   HTML5, CSS3 e JavaScript
-   Maven

## Estrutura do projeto

``` text
tech/
├── src/
│   └── main/
│       ├── java/boi/embrasa/tech/
│       │   ├── TechApplication.java
│       │   ├── backend/
│       │   │   ├── controller/
│       │   │   ├── dto/
│       │   │   ├── entity/
│       │   │   ├── repository/
│       │   │   └── service/
│       │   └── frontend/
│       │       ├── home.html
│       │       ├── estilos.css
│       │       └── javascript/
│       │           ├── api.js
│       │           └── aplicacao.js
│       └── resources/
│           └── application.properties
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## Requisitos para executar

-   JDK 21 instalado.
-   IDE compatível com Maven (IntelliJ IDEA, Eclipse ou VS Code) ou
    terminal.
-   Navegador atualizado.

## Como executar o backend

Na raiz do projeto, onde está o `pom.xml`, execute:

### Windows

``` bat
mvnw.cmd spring-boot:run
```

### Linux ou macOS

``` bash
./mvnw spring-boot:run
```

Também é possível importar o projeto como Maven na IDE e executar a
classe `TechApplication`.

O backend inicia, por padrão, em:

``` text
http://localhost:8081
```

## Banco de dados H2

O projeto utiliza H2 em memória, configurado para desenvolvimento e
demonstração. Os dados são perdidos quando a aplicação é encerrada ou
reiniciada.

  Configuração   Valor
  -------------- ------------------------------------
  JDBC URL       `jdbc:h2:mem:brasaemboi`
  Driver         `org.h2.Driver`
  Usuário        `sa`
  Senha          (vazia)
  Console        `http://localhost:8081/h2-console`

No console H2, informe a JDBC URL acima e o usuário `sa`.

## Como executar a interface web

Os arquivos da interface estão em:

``` text
src/main/java/boi/embrasa/tech/frontend/
```

1.  Inicie o backend.
2.  Abra `home.html` em um navegador ou utilize a extensão Live Server
    do VS Code.
3.  Mantenha a API disponível em `http://localhost:8081`.

A configuração da URL base da API está no arquivo `javascript/api.js`.
Caso a interface seja executada em outro computador ou endereço, ajuste
a URL para apontar ao servidor backend e permita o acesso de rede
conforme necessário.

## Endpoints da API

### Produtos

  Método     Endpoint               Descrição
  ---------- ---------------------- ---------------------------
  `POST`     `/produtos`            Cadastrar produto
  `GET`      `/produtos`            Listar produtos
  `GET`      `/produtos/{id}`       Consultar produto por ID
  `PUT`      `/produtos/{id}`       Atualizar produto
  `DELETE`   `/produtos/{id}`       Excluir produto
  `GET`      `/produtos/exportar`   Exportar produtos em JSON

### Movimentações de estoque

  Método   Endpoint                Descrição
  -------- ----------------------- -------------------------------
  `POST`   `/movimentacoes`        Registrar movimentação
  `GET`    `/movimentacoes`        Listar movimentações
  `GET`    `/movimentacoes/{id}`   Consultar movimentação por ID

### Vendas

  Método   Endpoint             Descrição
  -------- -------------------- -------------------------
  `POST`   `/vendas`            Registrar venda
  `GET`    `/vendas`            Listar vendas
  `GET`    `/vendas/{id}`       Consultar venda por ID
  `GET`    `/vendas/exportar`   Exportar vendas em JSON

## Regras de negócio

-   Produtos podem ser controlados por unidade ou quilograma.
-   O estoque não deve ficar negativo.
-   A venda realiza a baixa de estoque dos produtos vendidos.
-   O preço unitário praticado é registrado no item da venda.
-   Uma saída de estoque não pode exceder a quantidade disponível.
-   Produtos vinculados a vendas ou movimentações não podem ser
    excluídos, preservando o histórico.

## Validações e tratamento de erros

Os DTOs e entidades utilizam validações Jakarta Bean Validation,
incluindo campos obrigatórios, valores positivos e quantidades não
negativas quando aplicável. A API possui tratamento centralizado de
exceções por meio de `@RestControllerAdvice`.

## Exportação

A aplicação disponibiliza endpoints que retornam listas serializadas em
JSON e configuradas para download:

-   `GET /produtos/exportar`
-   `GET /vendas/exportar`

A interface possui ações para acionar essas exportações.

## Observações

-   O H2 está configurado em memória para facilitar a execução em
    ambiente acadêmico.
-   Para uso real em produção, seriam necessários ajustes de segurança,
    persistência, configuração e monitoramento.
