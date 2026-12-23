# Guia de contribuição

Este documento define um fluxo simples para desenvolver, revisar e versionar o
Gerenciamento de Biblioteca.

## 1. Antes de começar

- Leia o [README principal](README.md) e confira os requisitos do ambiente.
- Atualize sua branch `main` antes de iniciar uma tarefa.
- Crie uma branch específica; não desenvolva diretamente em `main`.
- Nunca inclua `backend/.env`, senhas, tokens, chaves privadas ou dados pessoais reais.
- Prefira alterações pequenas, focadas e fáceis de revisar.

## 2. Estratégia de branches

Use nomes curtos, em minúsculas, com palavras separadas por hífen:

| Tipo | Padrão | Exemplo |
|---|---|---|
| Nova funcionalidade | `feature/` | `feature/reserva-livros` |
| Correção | `fix/` | `fix/calculo-multa` |
| Refatoração | `refactor/` | `refactor/emprestimo-service` |
| Testes | `test/` | `test/emprestimo-service` |
| Documentação | `docs/` | `docs/guia-contribuicao` |
| Manutenção | `chore/` | `chore/atualizar-dependencias` |

Exemplo:

```bash
git switch main
git pull origin main
git switch -c feature/reserva-livros
```

## 3. Padrão de commits

Adote Conventional Commits:

```text
<tipo>(<escopo>): <descrição curta no imperativo>
```

Tipos recomendados:

- `feat`: funcionalidade nova.
- `fix`: correção de defeito.
- `refactor`: reorganização sem mudar comportamento.
- `test`: inclusão ou ajuste de testes.
- `docs`: documentação.
- `style`: formatação sem mudança de lógica.
- `chore`: manutenção, configuração ou dependências.
- `build`: build e empacotamento.
- `ci`: integração e entrega contínuas.

Exemplos:

```bash
git commit -m "feat(emprestimos): adicionar renovacao de emprestimo"
git commit -m "fix(multas): corrigir calculo de dias em atraso"
git commit -m "test(biblioteca): cobrir atualizacao de exemplares"
git commit -m "docs: documentar fluxo de contribuicao"
```

Boas práticas:

- Um commit deve representar uma mudança lógica.
- Evite mensagens vagas como `ajustes`, `alterações` ou `corrigindo`.
- Não misture refatoração extensa com implementação de funcionalidade.
- Não faça commit de arquivos gerados, dependências ou configurações locais.

## 4. Fluxo recomendado

1. Atualize `main` e crie uma branch.
2. Implemente uma alteração pequena.
3. Execute os testes relevantes.
4. Revise o diff e verifique se não há segredos ou arquivos locais.
5. Crie um commit seguindo o padrão acima.
6. Envie a branch e abra um Pull Request.
7. Aguarde a CI e revise os comentários antes do merge.

```bash
git status
git diff
git diff --check
git add <arquivos-da-tarefa>
git diff --cached
git commit -m "tipo(escopo): descricao"
git push -u origin feature/nome-da-tarefa
```

## 5. Boas práticas de implementação

### Backend Java / Spring

- Mantenha responsabilidades separadas: Controller HTTP, Service/regras de negócio,
  Repository/persistência, DTO/contrato da API e Mapper/conversão.
- Prefira injeção por construtor; evite `@Autowired` em atributos.
- Use `@Transactional` em operações de serviço que precisam de atomicidade e
  `@Transactional(readOnly = true)` nas consultas.
- Valide entradas na borda da API com Jakarta Validation (`@Valid`).
- Não exponha entidades JPA diretamente nos endpoints.
- Não retorne stack traces, senhas, tokens ou detalhes internos em mensagens de erro.
- Use migrations Flyway para alterações de schema; não altere migrations já aplicadas
  em ambientes compartilhados. Crie uma nova migration.
- Ao alterar regras de negócio, inclua testes para o cenário esperado e casos-limite.
- Evite lógica de negócio em Controllers e consultas desnecessárias em loops.

### Testes

- Dê nomes que expliquem cenário e resultado esperado.
- Cubra sucesso, validações, inexistência de recursos e conflitos.
- Teste regras de domínio, não detalhes internos de implementação.
- Não dependa de serviços externos reais nos testes unitários.
- Para testes que exigem banco, use ambiente de teste isolado e dados descartáveis.

### Frontend

- Mantenha componentes, serviços, modelos e regras de apresentação com responsabilidades claras.
- Evite duplicar chamadas HTTP e regras de validação.
- Trate estados de carregamento, sucesso, vazio e erro.
- Não armazene segredos no frontend; qualquer valor enviado ao navegador é público.

## 6. Checklist antes do Pull Request

- [ ] A alteração tem escopo pequeno e objetivo claro.
- [ ] O código segue a organização e os padrões existentes.
- [ ] Foram adicionados/atualizados testes relevantes.
- [ ] Os testes e o build local passaram.
- [ ] A documentação foi atualizada quando necessário.
- [ ] `git diff --check` não aponta problemas.
- [ ] Nenhum `backend/.env`, segredo, dado real ou arquivo gerado foi incluído.
- [ ] As migrations são novas e compatíveis com o histórico existente.
- [ ] O Pull Request explica contexto, solução e como validar.
