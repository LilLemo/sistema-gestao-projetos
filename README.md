# Sistema de Gestão de Projetos e Equipes

> Aplicação desktop desenvolvida em Java com interface gráfica Swing para gerenciamento de projetos, equipes e colaboradores. Projeto desenvolvido como atividade avaliativa (A3) da UC **Programação de Soluções Computacionais** — Anhembi Morumbi, 2026.

---

## Sumário

- [Sobre o Sistema](#sobre-o-sistema)
- [Funcionalidades](#funcionalidades)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura](#arquitetura)
- [Pré-requisitos](#pré-requisitos)
- [Como Compilar e Executar](#como-compilar-e-executar)
- [Acesso Inicial](#acesso-inicial)
- [Perfis de Usuário](#perfis-de-usuário)
- [Capturas de Tela](#capturas-de-tela)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Persistência de Dados](#persistência-de-dados)
- [Autor](#autor)

---

## Sobre o Sistema

O **Sistema de Gestão de Projetos e Equipes** foi desenvolvido para atender às necessidades de empresas orientadas a projetos, especialmente no controle efetivo do ciclo de vida de projetos de software. A ferramenta permite o cadastro e acompanhamento de projetos, distribuição de equipes, controle de prazos e registro completo de auditoria de todas as ações realizadas no sistema.

---

## Funcionalidades

### Gestão de Usuários
- Cadastro com nome, CPF (com máscara automática `000.000.000-00`), e-mail, cargo, login e senha
- Três perfis de acesso: **Administrador**, **Gerente** e **Colaborador**
- Validação de campos obrigatórios (nome, e-mail, login, senha)
- Proteção de exclusão por perfil (nenhum usuário pode excluir a si mesmo; gerentes só podem remover colaboradores)

### Gestão de Projetos
- Cadastro com nome, descrição, data de início, data de término e gerente responsável
- Campo de data com máscara automática `DD/MM/AAAA` e calendário visual para seleção
- 4 status de projeto: **Planejado**, **Em Andamento**, **Concluído**, **Cancelado**
- 5 níveis de prioridade com código de cores: **Muito Baixa** (verde) → **Baixa** → **Média** → **Alta** → **Muito Alta** (vermelho)
- Indicador visual `✓` para projetos concluídos e `!` para projetos aguardando aprovação
- Exportação da listagem em formato **CSV** (compatível com Excel)

### Fluxo de Conclusão
- Colaboradores podem **solicitar a conclusão** de projetos ativos
- Gerentes e Administradores recebem a solicitação e podem **aprovar ou rejeitar**
- Ao aprovar, o projeto recebe status *Concluído* com data de finalização registrada automaticamente

### Gestão de Equipes
- Criação de equipes com nome e descrição
- Adição e remoção de membros diretamente no painel de gerenciamento
- Alocação de equipes em múltiplos projetos
- Visualização dos nomes dos membros e projetos (não apenas IDs)

### Tela de Detalhe do Projeto
- Cabeçalho com nome, status, prioridade, período e descrição completa
- Lista de colaboradores ativos no projeto
- **Timeline de notas** com cards individuais mostrando autor e data
- Botão de edição por nota (com registro de quem editou e quando)
- **Histórico de Auditoria** completo: criação, mudanças de status, alterações de prioridade, notas adicionadas/editadas, solicitações e aprovações

---

## Tecnologias Utilizadas

| Tecnologia | Uso |
|---|---|
| Java 17 (LTS) | Linguagem principal |
| Java Swing | Interface gráfica |
| Java Nimbus L&F | Estilo visual da interface |
| `java.time` | Controle de datas e horários |
| I/O com `BufferedReader`/`BufferedWriter` | Persistência em arquivos `.data` |
| Git + GitHub | Controle de versão |

---

## Arquitetura

O projeto segue o padrão **MVC** com separação em camadas:

```
┌─────────────────────────────────────────────────────────┐
│                        VIEW (ui/)                       │
│  LoginFrame · MainFrame · ProjetoPanel · EquipePanel    │
│  UsuarioPanel · ProjetoDetalheDialog · CampoData        │
├─────────────────────────────────────────────────────────┤
│                    SERVICE (service/)                   │
│  ProjetoService · UsuarioService · EquipeService        │
│  NotaService · AuditoriaService                         │
├─────────────────────────────────────────────────────────┤
│                  REPOSITORY (repository/)               │
│  ProjetoRepository · UsuarioRepository · EquipeRep.     │
│  NotaRepository · AuditoriaRepository                   │
├─────────────────────────────────────────────────────────┤
│                     MODEL (model/)                      │
│  Projeto · Usuario · Equipe · Nota · Auditoria          │
├─────────────────────────────────────────────────────────┤
│                     ENUMS (enums/)                      │
│  PerfilUsuario · StatusProjeto · PrioridadeProjeto      │
└─────────────────────────────────────────────────────────┘
```

### Princípios de POO aplicados

- **Encapsulamento**: atributos privados com acesso via getters/setters em todas as entidades
- **Herança**: perfis de usuário derivam de uma estrutura base comum via enum `PerfilUsuario`
- **Polimorfismo**: comportamento de botões e painéis varia conforme o perfil do usuário logado
- **Abstração**: camadas separadas ocultam detalhes de implementação (ex.: a UI não sabe como os dados são salvos)

---

## Pré-requisitos

- **Java 17 ou superior** instalado e configurado no PATH
- Nenhuma dependência externa — usa apenas bibliotecas padrão do Java

### Verificar se o Java está instalado

```bash
java -version
```

A saída deve ser algo como:
```
openjdk version "17.x.x" ...
```

Caso não tenha, baixe o **JDK 17 LTS** (Temurin) em:
👉 [https://adoptium.net](https://adoptium.net)

> **Usuários Windows**: durante a instalação, marque a opção **"Add to PATH"** e **"Set JAVA_HOME"** para evitar configuração manual.

---

## Como Compilar e Executar

### 1. Clone o repositório

```bash
git clone https://github.com/SEU_USUARIO/sistema-gestao-projetos.git
cd sistema-gestao-projetos
```

### 2. Crie a pasta de saída

```bash
mkdir out
```

### 3. Compile o projeto

**Linux / macOS:**
```bash
find src -name "*.java" | xargs javac -d out
```

**Windows (PowerShell):**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName)
```

**Windows (Prompt de Comando):**
```cmd
dir /s /b src\*.java > fontes.txt
javac -d out @fontes.txt
```

### 4. Execute o sistema

```bash
java -cp out br.gestao.Main
```

> **Observação**: os arquivos de dados (`.data`) serão criados automaticamente na pasta onde o comando `java` for executado. Execute sempre a partir da mesma pasta para manter os dados entre sessões.

---

## Acesso Inicial

Na primeira execução, o sistema cria automaticamente um usuário administrador padrão:

| Campo | Valor |
|---|---|
| Login | `admin` |
| Senha | `admin123` |
| Perfil | Administrador |

> Recomendamos criar novos usuários com perfis adequados assim que o sistema for iniciado pela primeira vez.

---

## Perfis de Usuário

| Perfil | Permissões |
|---|---|
| **Administrador** | Acesso total: gerencia usuários, projetos e equipes. Pode aprovar ou rejeitar solicitações de conclusão. |
| **Gerente** | Cria e edita projetos, aloca equipes, aprova ou rejeita conclusões. Vê todos os projetos. |
| **Colaborador** | Visualiza projetos, adiciona e edita suas próprias notas, solicita conclusão de projetos ativos. |

### Regras de proteção

- Nenhum usuário pode excluir a si mesmo
- Gerentes só podem excluir Colaboradores
- Colaboradores não podem excluir nenhum perfil
- Notas de projetos **Concluídos** ou **Cancelados** não podem ser adicionadas ou editadas

---

## Capturas de Tela

### 1. Tela de Login

![Tela de Login](docs/images/01-login.png)

Autenticação segura com validação de login e senha. Na primeira execução, utilize `admin` / `admin123`.

---

### 2. Painel de Projetos — Administrador

![Painel de Projetos](docs/images/02-admin-projetos.png)

Listagem completa dos projetos com cores por prioridade, indicadores visuais de status (`✓` concluído, `!` aguardando aprovação) e legenda interativa.

---

### 3. Detalhe do Projeto — Timeline de Notas

![Timeline de Notas](docs/images/03-detalhe-timeline.png)

Tela de detalhe com cabeçalho colorido por prioridade, lista de colaboradores ativos e timeline cronológica de notas em cards com indicação de edições.

---

### 4. Histórico de Auditoria

![Histórico de Auditoria](docs/images/04-auditoria.png)

Registro completo e imutável de todas as ações realizadas no projeto: criação, alterações de status e prioridade, notas adicionadas/editadas, solicitações e aprovações de conclusão.

---

### 5. Gerenciamento de Equipe

![Gerenciamento de Equipe](docs/images/05-gerenciar-equipe.png)

Interface para adicionar e remover membros de equipes com visualização por nome completo e perfil.

---

### 6. Gestão de Usuários

![Gestão de Usuários](docs/images/06-gestao-usuarios.png)

Cadastro de usuários com máscara automática de CPF, validação de campos obrigatórios e controle de perfil de acesso.

---

### 7. Criação de Projeto

![Criação de Projeto](docs/images/07-criar-projeto.png)

Formulário de criação com campo de data inteligente (máscara + calendário visual), seleção de gerente responsável e definição de prioridade.

---

### 8. Solicitação de Conclusão

![Solicitação de Conclusão](docs/images/08-solicitar-conclusao.png)

Colaboradores podem solicitar a conclusão de projetos ativos. A solicitação fica registrada e visível para gerentes e administradores.

---

### 9. Aprovação de Conclusão

![Aprovação de Conclusão](docs/images/09-aprovar-conclusao.png)

Gerentes e administradores recebem a solicitação com o nome de quem solicitou e podem aprovar (finalizando o projeto com data de conclusão) ou rejeitar.

---

## Estrutura do Projeto

```
sistema-gestao-projetos/
│
├── src/
│   └── br/gestao/
│       ├── Main.java                        # Ponto de entrada
│       │
│       ├── enums/
│       │   ├── PerfilUsuario.java           # ADMINISTRADOR, GERENTE, COLABORADOR
│       │   ├── StatusProjeto.java           # PLANEJADO, EM_ANDAMENTO, CONCLUIDO, CANCELADO
│       │   └── PrioridadeProjeto.java       # MUITO_BAIXA a MUITO_ALTA (com cor)
│       │
│       ├── model/
│       │   ├── Usuario.java
│       │   ├── Projeto.java
│       │   ├── Equipe.java
│       │   ├── Nota.java
│       │   └── Auditoria.java
│       │
│       ├── repository/
│       │   ├── UsuarioRepository.java
│       │   ├── ProjetoRepository.java
│       │   ├── EquipeRepository.java
│       │   ├── NotaRepository.java
│       │   └── AuditoriaRepository.java
│       │
│       ├── service/
│       │   ├── UsuarioService.java
│       │   ├── ProjetoService.java          # Inclui lógica de auditoria automática
│       │   ├── EquipeService.java
│       │   ├── NotaService.java
│       │   └── AuditoriaService.java
│       │
│       └── ui/
│           ├── LoginFrame.java
│           ├── MainFrame.java
│           ├── ProjetoPanel.java
│           ├── ProjetoDetalheDialog.java
│           ├── EquipePanel.java
│           ├── UsuarioPanel.java
│           └── CampoData.java               # Campo de data com máscara e calendário
│
├── out/                                     # Gerada após compilação (não versionada)
│
├── docs/
│   └── images/                              # Capturas de tela do sistema
│
└── README.md
```

---

## Persistência de Dados

Os dados são armazenados em arquivos de texto com delimitador `|` no diretório de execução:

| Arquivo | Conteúdo |
|---|---|
| `usuarios.data` | Cadastro de usuários e perfis |
| `projetos.data` | Projetos com status, prioridade e solicitações |
| `equipes.data` | Equipes, membros e projetos vinculados |
| `notas.data` | Notas da timeline com histórico de edições |
| `auditoria.data` | Log completo de todas as ações do sistema |

> Os arquivos são criados automaticamente na primeira execução. Para resetar o sistema, basta apagar os arquivos `.data`.

---

## Autor

**Leonardo Moura Rebouças**
- GitHub: [@LilLemo](https://github.com/LilLemo)
- Curso: Tecnólogo em Inteligência Artificial — Anhembi Morumbi
- Período: 2026

---

*Projeto desenvolvido como atividade avaliativa A3 da UC Programação de Soluções Computacionais, em parceria com a Oracle Academy.*
