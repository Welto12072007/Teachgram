# Projeto Desafio Final Fullstack — TEACH 3035

> Arquivo de contexto temporário para consulta durante o desenvolvimento.
> Baseado no PDF `57Desafio Final Fullstack140.pdf`.

---

## Visão Geral

Desenvolver uma **API de rede social** em **Spring Boot** + **frontend responsivo** que consome essa API. Funcionalidades: criar/editar/excluir/listar usuários e posts, login, curtidas, amigos.

### Stack obrigatória (backend)
- **Spring Boot** (gerenciador de dependências: **Maven**)
- **JPA** para mapeamento (relação **1xN** entre User e Post)
- **PostgreSQL** (credenciais em `application.yml` ou `xml`)
- **Spring Security** para login (username + senha **criptografada**)

### Stack frontend
- Layout fornecido via **Figma**:
  https://www.figma.com/design/kstnnREkgicTbvFxfBzu3C/Teach-3035---Desafio-Front-end-final?node-id=0-1&t=jze2w9JUtB0X97oQ-1
- Interface **responsiva**

---

## Mapeamento JPA

**User 1 ───< N Post** (um usuário tem vários posts)

Adicionar também: relação **N–N entre usuários** (amigos).

---

## Entidade: User

| Atributo | Tipo | Descrição |
|---|---|---|
| `deleted` | Boolean | Exclusão **lógica** (true = inativo, não deletar do banco) |
| `createdAt` | LocalDate | Data de criação |
| `updatedAt` | LocalDate | Data da última atualização |
| `name` | String | Nome completo. **Não nulo** |
| `userName` | String | Identificador único, usado no login. **Não nulo** |
| `phone` | String | Telefone (sem regra de validação) |
| `mail` | String | E-mail. **Validar se contém `@`**. **Não nulo** |
| `password` | String | Senha (criptografada). **Não nulo** |
| `profileLink` | String | Link de imagem de perfil (URL pública) |
| `bio` / `description` | String | Bio (adicionada na implementação frontend) |

---

## Entidade: Post

| Atributo | Tipo | Descrição |
|---|---|---|
| `deleted` | Boolean | Exclusão **lógica** |
| `createdAt` | LocalDate | Data de criação |
| `updatedAt` | LocalDate | Data de atualização |
| `title` | String | Máx **50 chars**. **Não nulo** |
| `description` | String | Máx **200 chars** |
| `photoLink` | String | URL de imagem |
| `videoLink` | String | URL de vídeo |
| `private` | Boolean | `true` = só dono vê; `false` = público. **Não nulo** |

---

## Controllers / Endpoints

### Usuários
- **POST signup** — criar usuário próprio
  - Validar: `userName`, `mail`, `phone` únicos; `mail` contém `@`
  - `name`, `userName`, `mail`, `password` não podem ser nulos
- **PUT** — editar perfil
- **DELETE** — deletar conta (exclusão lógica via `deleted`)
- **GET** — listar todos os usuários **não deletados** (para futura feature de amigos)
- **POST /login** — Spring Security com `userName` + senha criptografada
- **GET by id** — listagem de usuários pelo ID do user logado
- **POST amigos** — endpoint que recebe IDs dos usuários para criar relação N–N

### Posts
- **POST** — criar post vinculado ao usuário autenticado
  - `title` e `private` não podem ser nulos
- **PUT** — atualizar post
- **DELETE** — exclusão lógica
- **GET by userId** — listar posts de um usuário
- **PATCH privacidade** — alterar `private` (true/false)
- **POST curtir** — funcionalidade de curtida
  - Contagem do número de curtidas
  - **Não precisa identificar quem curtiu** (pode curtir várias vezes — animação do coração)

---

## Frontend — Telas

1. **Login** — e-mail + senha; mensagens de erro (senha errada, e-mail não cadastrado)
   - *Extra:* integração Google/Apple
2. **Criação de usuário (signup)** — nome, e-mail, telefone, descrição, foto, senha; mensagens de erro
3. **Edição/Excluir conta** — editar mesmos campos do signup + nome de usuário + bio
   - Convenção: nome de usuário inicia com `@` + valor do campo `nome` sem espaços
   - Ex: `Nome: Maria da Silva` → `Nome do usuário: @MariaDaSilva`
4. **Perfil** — dados do usuário (nome, descrição, foto) + postagens pessoais
   - Botões: adicionar amigo, editar perfil, lista de amigos, ir para feed
5. **Amigos** — listagem **paginada** com nome + foto; clicar abre perfil daquele usuário
6. **Feed** — postagens de usuários/amigos em ordem **cronológica**
   - Cada post mostra: nome do usuário, imagem, botão curtir

---

## Implementações adicionais no backend (lista do PDF)
- Envio do atributo `description`/bio na criação/edição do usuário
- Funcionalidade de curtir + contagem
- Endpoint de listagem de usuários pelo id do user logado
- Endpoint de post com IDs de usuários para relação user-user (amigos)
- Relação **N–N entre usuários**

---

## Entrega
- **GitHub** — link postado nos comentários da atividade
- Figma: link acima

---

## Observações
- Exclusão sempre **lógica** (campo `deleted`)
- Senha **criptografada** ao salvar no banco
- Validações: e-mail com `@`, campos obrigatórios não nulos, unicidade de `userName`/`mail`/`phone`

---

## Design System (Figma — Teachgram)

### Identidade
- **Nome do produto:** Teachgram
- **Logo:** círculo com degradê laranja→rosa, símbolo "∞"/"oa" branco
- **Cor primária (botões/ações):** coral/salmão `#F47C7C` aprox
- **Cor de erro:** vermelho com bolinha à esquerda do texto
- **Cor de fundo:** branco; tela de splash em coral preenchido
- **Tipografia:** sans-serif (próxima de Inter/Roboto)
- **Layout login/signup:** split — formulário esquerda + imagem decorativa direita (recorte arredondado)

### Componentes recorrentes
- Sidebar fixa esquerda (perfil/feed/configurações): 5 itens com ícone + texto — **Feed**, **Amigos**, **Perfil**, **Configurações**, **Criar (+)**
- Cards de post: avatar circular + `@username` + tempo relativo ("há 5 min") + texto + imagem + ícone coração + "X curtidas" + menu ⋮
- Modais: fundo cinza translúcido + card branco centrado + X para fechar
- Botões: coral preenchido (ação primária) | outline coral (cancelar/secundário)

### Estados de relacionamento (botão no perfil de outro user)
- **Adicionar** (coral preenchido) — quando ainda não é amigo
- **Amigos ✓** (com dropdown) — quando já é amigo (permite desfazer)

---

## Telas — Catálogo Completo (19 telas mapeadas do Figma)

### Autenticação
1. **Login** — E-mail, Senha, "Lembrar senha", "Esqueci minha senha", botão Entrar, "Cadastre-se", divisor "Entrar com", botões Google e Apple
2. **Login erro** — mensagem em vermelho "Senha incorreta" abaixo do campo
3. **Criar conta (signup)** — Nome, E-mail, Username (`@seu_username`), Descrição, Celular, Senha + botão **Próximo** + link "Já possui conta? Entrar"
4. **Criar conta erro** — "Campo não preenchido" em vermelho abaixo do campo
5. **Foto de perfil** — etapa 2 do signup: campo único "Link" + botão **Salvar** + seta ← voltar

### Splash
6. **Página de carregamento** — fundo coral cheio + logo + "Carregando..."

### Perfil
7. **Perfil próprio** (ex: Maria) — sidebar + avatar grande + nome + ocupação + bio + **50 Posts / 100 Amigos** + grid 3 colunas de fotos
8. **Perfil de outro usuário (não amigo)** — mesma estrutura + botão **Adicionar** (coral) + ícone engrenagem
9. **Perfil de amigo** — botão **Amigos ✓** (dropdown)
10. **Modal de Amigos** — overlay sobre o perfil, lista paginada (1,2,3,4,5...) com avatar + `@username` + nome real + botão "Ver perfil" + X

### Configurações
11. **Configurações (menu)** — lista: "Configurações da conta >", "Editar perfil >", "Excluir conta" (link vermelho)
12. **Configurações da conta** — formulário: Nome, Email, Celular, Senha + botão **Salvar** + seta ← voltar
13. **Editar Perfil** — foto circular + campos: Foto de perfil (URL), Nome, Nome do usuário, Bio + botões **Cancelar** (outline) e **Atualizar** (coral)
14. **Modal Excluir conta** — "Todos os seus dados serão excluídos." + botões **Cancelar** (outline) e **Confirmar** (coral)

### Feed e Publicações
15. **Feed** — lista vertical de posts; cada post: avatar + `@username` + tempo relativo + texto + imagem + ❤️ + "X curtidas" + menu ⋮
16. **Nova publicação — passo 1** — modal pequeno "Criar nova publicação" + campo "Link da imagem" + X
17. **Nova publicação — passo 2** — preview da imagem + botão **Avançar** no topo direito + X
18. **Nova publicação — passo 3** — preview + campo "Escreva uma legenda..." + botão **Compartilhar**
19. **Editar publicação** — preview + legenda editável + botão **Salvar** + X

### Ações em post (no feed)
- Menu ⋮ no card abre dropdown com **Editar** / **Excluir**
- **Excluir publicação?** — modal com Cancelar/Confirmar
- Curtir: clique no coração (incrementa contador; pode curtir múltiplas vezes — animação)

---

## Convenção de Username
- Formato: `@` + nome sem espaços (ex: "Maria da Silva" → `@MariaDaSilva`)
- Exibido no formulário de signup como placeholder `@seu_username`

## Fluxos especiais
- **Signup**: 2 etapas → dados básicos → foto de perfil
- **Criar publicação**: 3 etapas → link da imagem → preview/avançar → legenda/compartilhar
- **Excluir conta/post**: sempre via modal de confirmação
- **Lista de amigos**: paginada (numeração 1,2,3,4,5...), aparece como modal sobre o perfil

---

## Responsivo (Mobile)

### Navegação
- **Sidebar desktop é substituída por bottom-nav fixa** com 5 ícones:
  1. 🏠 Home (Feed)
  2. 👥 Amigos
  3. ➕ Criar (em destaque com borda/quadrado)
  4. ⚙️ Configurações
  5. 👤 Avatar do usuário (Perfil)

### Diferenças de layout
- Login/Signup: full-width, sem split da imagem decorativa
- Perfil: avatar **centralizado** acima do nome (não ao lado), contadores em linha
- **Amigos vira tela cheia** no mobile (com paginação no rodapé), não modal sobre perfil
- Modais (Criar publicação, Excluir, etc): aparecem sobre a tela com X no canto, mesmo comportamento
- Feed: posts em coluna única, full-width
- Logo Teachgram no topo de cada tela autenticada
- Etapas de criar publicação são as mesmas (link → carregamento → legenda/compartilhar)

### Tela extra capturada
- **Nova publicação - carregamento** — estado entre o "Avançar" e a tela de legenda, mostra a imagem com fundo levemente escuro/loading (presente tanto no web quanto mobile)
