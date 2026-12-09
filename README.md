# 🐾 PetStay — Pet Shop & Hotel para Cães

Aplicação desktop desenvolvida em **Java 17 + JavaFX + JPA/Hibernate + SQLite** como trabalho final da disciplina
**Linguagem de Programação III** do curso de Bacharelado em Ciência da Computação.

## Integrante

- **José Henrique Martins**

## Vídeo de apresentação

▶️ **[Assistir no YouTube](https://www.youtube.com/watch?v=0ljaYUNb_T0)** *(vídeo não listado, até 5 minutos)*

---

## Descrição do problema

Muitos tutores não têm com quem deixar seus cães quando viajam, trabalham por longos períodos ou passam por
alguma emergência. Hotéis para cães resolvem esse problema, mas costumam controlar reservas, baias e serviços
em cadernos ou planilhas, o que gera **reservas duplicadas na mesma baia**, **cães alojados em acomodações
incompatíveis com seu porte**, cobranças erradas e falta de informações importantes (alergias, remédios,
contato do tutor) no momento do check-in.

O mesmo estabelecimento normalmente também funciona como **pet shop** (banho, tosa, adestramento...), com uma
agenda que costuma lotar e gerar conflitos de horário.

## Objetivo da aplicação

O **PetStay** centraliza a operação de um pet shop com hotel para cães:

- cadastrar tutores, pets, serviços e acomodações (baias/suítes);
- controlar o **ciclo completo da hospedagem**: reserva → check-in → check-out (ou cancelamento),
  impedindo conflitos de acomodação e calculando automaticamente diárias, serviços adicionais e total;
- organizar a **agenda do pet shop**, respeitando a capacidade de atendimentos por horário;
- acompanhar a ocupação e o faturamento em um **painel com gráficos**.

## Principais funcionalidades

| Área | Funcionalidades |
|---|---|
| **Login** | Autenticação com senha armazenada como hash SHA-256 + salt; perfis **Administrador** e **Atendente** (controle de permissões). |
| **Painel** | Hóspedes atuais e taxa de ocupação, faturamento do mês, gráfico de reservas por status (PieChart), faturamento dos últimos 6 meses (BarChart), check-ins/check-outs do dia e agenda do dia. |
| **Hotel - Reservas** (fluxo principal) | Nova reserva em janela modal: escolha do cão, período, **apenas acomodações livres e compatíveis com o porte**, serviços adicionais (ListView com quantidade e subtotal) e **total recalculado em tempo real**. Check-in, check-out, cancelamento, edição, exclusão, filtros (texto, status, período), painel de detalhes e exportação CSV. |
| **Agenda Pet Shop** | CRUD de agendamentos (banho, tosa...) com limite de **2 atendimentos por horário**, sem permitir o mesmo pet duas vezes no mesmo horário; concluir/cancelar atendimento; filtros por data e status; total dos atendimentos listados. |
| **Tutores** | CRUD completo com máscaras de CPF e telefone, validação de CPF (dígitos verificadores), CPF único e lista dos pets do tutor selecionado. |
| **Pets** | CRUD completo (espécie, porte, raça, peso, nascimento, observações) com filtro por espécie. |
| **Serviços** *(somente administrador)* | CRUD do catálogo de serviços com preço, duração e situação ativo/inativo. |
| **Acomodações** *(somente administrador)* | CRUD das baias/suítes com porte máximo e valor da diária. |
| **Em todas as listagens** | Pesquisa instantânea (ignora acentos e maiúsculas), ordenação por coluna, contador "X de Y registros" e **exportação para CSV** (abre no Excel). |

### Regras de negócio implementadas

- O hotel hospeda **somente cães**; o pet shop atende qualquer espécie.
- Uma acomodação só comporta pets do seu porte ou menor (ex.: baia *Média* aceita cães pequenos e médios).
- Uma acomodação não pode ter duas reservas ativas no mesmo período, e um mesmo cão não pode ter duas reservas sobrepostas.
- O dia de saída não é cobrado; máximo de 60 diárias; nova reserva não pode começar no passado.
- O valor da diária e o preço dos serviços são "congelados" na reserva (reajustes posteriores não alteram reservas já feitas).
- Check-in só a partir da data de entrada; check-out só para hóspedes; cancelamento só antes do check-in.
- Tutores, pets, serviços e acomodações que possuem histórico não podem ser excluídos (a mensagem orienta a inativar).
- Atendentes não podem excluir registros nem acessar os cadastros de preços (Serviços e Acomodações).

## Tecnologias utilizadas

| Tecnologia | Uso |
|---|---|
| Java 17 | Linguagem (records, pattern matching de `instanceof`, text blocks, lambdas e Streams) |
| JavaFX 21 (controls + fxml) | Interface gráfica |
| FXML + Scene Builder | Definição das telas (`src/main/resources/br/com/petstay/view`) |
| CSS do JavaFX | Tema visual próprio (`estilo.css`) |
| Jakarta Persistence (JPA) 3.1 + Hibernate ORM 6.6 | Mapeamento objeto-relacional e transações |
| SQLite (sqlite-jdbc) + `hibernate-community-dialects` | Banco de dados em arquivo |
| Maven | Build e dependências |
| JUnit 5 | Testes de validação, regras de reserva e rollback de transação |
| Git / GitHub | Controle de versão |

## Estrutura geral do projeto

```
petstay/
├── pom.xml
├── README.md
├── docs/
│   ├── diagrama-classes.png        # diagrama de classes (gerado a partir do .puml)
│   ├── diagrama-classes.puml
│   └── imagens/                    # prints das telas
└── src/
    ├── main/
    │   ├── java/br/com/petstay/
    │   │   ├── App.java / Launcher.java   # inicialização da aplicação
    │   │   ├── model/          # entidades JPA (@Entity) e enums
    │   │   ├── persistencia/   # JPAUtil (EntityManagerFactory, transações, rollback) e PersistenciaException
    │   │   ├── repository/     # RepositorioBase genérico + um repositório por entidade
    │   │   ├── service/        # regras de negócio, validação, autenticação, painel e dados iniciais
    │   │   ├── controller/     # controllers das telas FXML (CrudController genérico + específicos)
    │   │   ├── view/           # componentes visuais personalizados (BadgeCelula, ItemServicoCelula)
    │   │   └── util/           # alertas, máscaras, formatação, exportação CSV, sessão, carregamento de telas
    │   └── resources/
    │       ├── META-INF/persistence.xml
    │       └── br/com/petstay/
    │           ├── view/       # arquivos .fxml
    │           └── css/        # estilo.css
    └── test/java/br/com/petstay/   # testes JUnit + ferramenta de captura das telas para o README
```

### Arquitetura em camadas

```
FXML (view) ──► Controller ──► Service (regras/validação) ──► Repository ──► JPAUtil (transação) ──► Hibernate ──► SQLite
```

- **Controller** apenas lê a tela, chama o serviço e mostra o resultado; os erros são tratados de forma
  centralizada por `TratadorErros`, que exibe a mensagem adequada (aviso de validação, regra de negócio
  ou erro de banco) sem encerrar a aplicação.
- **Service** valida os dados com o `Validador` (que acumula todos os erros e os mostra de uma vez) e aplica as regras de negócio.
- **Repository** encapsula o JPQL. O `RepositorioBase<T>` implementa o CRUD genérico; os repositórios
  específicos adicionam consultas com `join fetch` para carregar os relacionamentos.
- **JPAUtil.executarEmTransacao** abre a transação, faz *commit* e, em caso de qualquer exceção, *rollback*,
  traduzindo erros técnicos do SQLite (UNIQUE, FOREIGN KEY, banco ocupado...) para mensagens compreensíveis.

## Requisitos técnicos x implementação

| Requisito | Onde está |
|---|---|
| JavaFX, FXML, Controllers, navegação | 10 arquivos FXML; `PrincipalController` troca as telas no `StackPane` central (com animação de *fade*); a reserva abre em janela **modal**; login → janela principal. |
| TableView, ComboBox, ListView, TextField, TextArea, Button, Alert, DatePicker, Spinner, CheckBox, Charts | Todas as telas de cadastro; `ReservaForm.fxml`; `Dashboard.fxml`; `Alertas`. |
| `ObservableList` alimentando componentes + atualização após inclusão/edição/exclusão | `CrudController.registros` → `FilteredList` → `SortedList` → `TableView`; `substituirOuAdicionar` e `registros.remove` atualizam a tabela na hora; `ReservaFormController.itens` → `ListView`. |
| **Bindings** | Total da reserva (`diárias × diária + Σ serviços`) com `Bindings.createObjectBinding`; contador "X de Y registros"; total dos agendamentos/reservas listados; botão **Salvar** habilitado só com campos obrigatórios; botões Check-in/Check-out/Cancelar habilitados conforme o status; título "Novo cadastro/Editando"; botão Entrar do login. |
| **Listeners** | Pesquisa e filtros; seleção da tabela preenche o formulário; troca de pet/datas recalcula as acomodações disponíveis; data de entrada ajusta a de saída; menu sempre com um item selecionado. |
| JPA/Hibernate + SQLite, `@Entity`, IDs gerados | 8 entidades em `model/`, todas com `@GeneratedValue(strategy = IDENTITY)`; `persistence.xml`. |
| Relacionamentos | `@OneToMany`/`@ManyToOne` (Tutor–Pet, Reserva–ItemReserva) e `@ManyToOne` (Reserva→Pet, Reserva→Acomodação, ItemReserva→Serviço, Agendamento→Pet/Serviço). |
| Vários registros na mesma transação | A reserva e todos os seus `ItemReserva` são gravados juntos (`cascade = ALL`) em uma única transação; os dados iniciais também. |
| Sem JDBC direto | Todo acesso é feito por `EntityManager`/JPQL. |
| Lambdas e Streams (uso significativo) | `DashboardService` (`groupingBy`, `reducing`, `Stream.iterate` para faturamento mensal); `ReservaService.listarAcomodacoesDisponiveis` (filtra por porte/ocupação e ordena); `Reserva.getValorServicos`; validação de conflitos; filtros com `Predicate.and`; `ExportadorCsv`; `algumVazio(...)`. |
| Exceções e rollback | `JPAUtil` (rollback), `PersistenciaException`, `NegocioException`, `ValidacaoException`, `TratadorErros` e *handler* global de exceções em `App`. |
| Testes | `mvn test`: valida CPF, cálculo e gravação de reserva com serviços, conflito de acomodação, regra "somente cães", CPF duplicado e **rollback** de transação com falha. |

## Recursos adicionais

- 📊 **Painel (dashboard)** com indicadores, barra de ocupação, PieChart e BarChart (com *tooltip* de valores).
- 🔐 **Autenticação** com hash + salt e **controle de permissões** por perfil.
- 🎨 **Tema CSS** próprio e consistente (cores da marca, cartões, etiquetas coloridas de status).
- 🧩 **Componentes personalizados**: `BadgeCelula` (célula de tabela com etiqueta colorida) e `ItemServicoCelula` (célula de lista com subtotal e botão remover).
- ⌨️ **Máscaras de entrada** para CPF, telefone, valores decimais e números inteiros.
- 🔎 **Filtros avançados** (texto sem acentos, status, período, espécie) e ordenação por coluna.
- 📤 **Exportação para CSV** de qualquer listagem (exporta exatamente as colunas e linhas exibidas).
- ✨ **Animações**: *fade* na troca de telas e no login; "tremida" do cartão de login ao errar a senha.

## Como configurar e executar

### Pré-requisitos

- **JDK 17 ou superior** (testado com JDK 21);
- **Maven 3.8+** (ou use o Maven embutido do IntelliJ IDEA / NetBeans);
- Não é necessário instalar banco de dados: o SQLite é um arquivo criado automaticamente.

### Executando pelo terminal

```bash
git clone https://github.com/HenryMaru/petstay.git
```

```bash
cd petstay
```

```bash
mvn clean javafx:run
```

### Gerando o JAR executável

```bash
mvn clean package
```

```bash
java -jar target/petstay.jar
```

> O JAR inclui o JavaFX do sistema operacional em que foi gerado; gere-o na mesma plataforma em que vai executá-lo.

### Executando pela IDE

- **IntelliJ IDEA / NetBeans**: abra a pasta do projeto (é reconhecido como projeto Maven) e execute o goal
  `javafx:run` ou a classe `br.com.petstay.Launcher`.

### Rodando os testes

```bash
mvn test
```

### Usuários de demonstração

| Usuário | Senha | Perfil |
|---|---|---|
| `admin` | `admin123` | Administrador (acesso total) |
| `atendente` | `atende123` | Atendente (sem exclusões e sem cadastros de preços) |

### Editando as telas no Scene Builder

Abra qualquer arquivo de `src/main/resources/br/com/petstay/view/` no Scene Builder. Os controllers estão
indicados no atributo `fx:controller` de cada FXML.

## Banco de dados

- **SGBD:** SQLite, arquivo **`petstay.db`** criado automaticamente na pasta onde a aplicação é executada
  (o arquivo está no `.gitignore`, portanto não vai para o repositório).
- **Criação das tabelas:** automática pelo Hibernate (`hibernate.hbm2ddl.auto = update`) a partir das entidades.
- **Dados iniciais:** na primeira execução, o `DadosIniciaisService` grava — em **uma única transação** — os
  usuários de demonstração, 7 serviços, 6 acomodações, 4 tutores, 6 pets, reservas (históricas, em andamento e
  futuras) e agendamentos. Para recomeçar do zero, basta apagar o arquivo `petstay.db`.
- **Integridade:** chaves estrangeiras ativadas (`foreign_keys=on`), colunas `unique` (CPF, login, nome do
  serviço, identificação da acomodação) e `not null` nos campos obrigatórios.
- **Outro local para o banco (opcional):** `mvn javafx:run -Djavafx.options=-Dpetstay.db=/caminho/meu.db`
  ou `java -Dpetstay.db=/caminho/meu.db -jar target/petstay.jar`.

### Tabelas e relacionamentos

| Tabela | Relacionamentos |
|---|---|
| `usuario` | — |
| `tutor` | 1 tutor **possui** N pets |
| `pet` | N:1 com `tutor` (`tutor_id`) |
| `servico` | — |
| `acomodacao` | — |
| `reserva` | N:1 com `pet` (`pet_id`) e N:1 com `acomodacao` (`acomodacao_id`) |
| `item_reserva` | N:1 com `reserva` (`reserva_id`) e N:1 com `servico` (`servico_id`) — tabela que liga a reserva aos serviços contratados |
| `agendamento` | N:1 com `pet` (`pet_id`) e N:1 com `servico` (`servico_id`) |

## Prints das principais telas

### Login
![Tela de login](docs/imagens/tela-login.png)

### Painel
![Painel com indicadores e gráficos](docs/imagens/painel.png)

### Hotel - Reservas (fluxo principal)
![Listagem de reservas com detalhes](docs/imagens/reservas.png)

### Nova reserva (janela modal)
![Formulário de reserva com cálculo automático](docs/imagens/reserva-formulario.png)

### Agenda do Pet Shop
![Agenda do pet shop](docs/imagens/agenda.png)

### Cadastro de tutores
![Cadastro de tutores](docs/imagens/tutores.png)

### Cadastro de pets
![Cadastro de pets](docs/imagens/pets.png)

### Cadastro de serviços
![Cadastro de serviços](docs/imagens/servicos.png)

### Cadastro de acomodações
![Cadastro de acomodações](docs/imagens/acomodacoes.png)

### Validação de dados
![Mensagem de validação](docs/imagens/validacao.png)

> As imagens são geradas pela própria aplicação com a ferramenta `src/test/java/br/com/petstay/ferramentas/CapturaTelas.java`.

## Diagrama de classes

![Diagrama de classes](docs/diagrama-classes.png)

O código-fonte do diagrama está em [`docs/diagrama-classes.puml`](docs/diagrama-classes.puml) (PlantUML).
