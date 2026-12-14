# Leilão de carros · API

API em Java 17, Spring Boot 3.5 e MySQL. O frontend usa esta API para cadastrar contas, anunciar veículos e registrar lances.

## Executar no Windows

1. Crie o banco `leilao`. O projeto procura o MySQL em `localhost:3304`. Ajuste `spring.datasource.url` e `spring.datasource.username` conforme o ambiente.
2. Copie `src/main/resources/application-secrets(exemplo).properties` para `application-secrets.properties` na mesma pasta. Preencha a senha do MySQL, o segredo JWT (ao menos 32 bytes) e a validade do token em milissegundos.
3. Configure um servidor SMTP para cadastro e recuperação de senha. Use `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_AUTH`, `SMTP_STARTTLS` e a propriedade `spring.mail.password`. Para desenvolvimento com capturador local de e-mail, informe o host e a porta dele.
4. Execute `.\mvnw.cmd spring-boot:run`. A API atende em `http://localhost:8080`.

Em produção, configure `app.cors.allowed-origins` e `leilao.websocket-origins` apenas com a origem HTTPS do frontend. Os valores padrão atendem ao desenvolvimento local.

## Fluxo

- Cadastro, login e recuperação ficam em `/autenticacao`. O login devolve um JWT. As requisições autenticadas usam `Authorization: Bearer <token>`.
- O vendedor cria uma categoria e anuncia o carro com período, lance inicial e incremento mínimo.
- Outra conta pode ofertar enquanto o leilão está aberto. A API valida o valor e impede alterações no anúncio depois do primeiro lance.
- Os recursos REST são `/categoria`, `/leilao`, `/lance`, `/imagem`, `/feedback`, `/pagamento`, `/pessoa`, `/perfil` e `/pessoa-perfil`. Pessoas, perfis, vínculos de perfil e pagamentos exigem o perfil ADMIN.
- A leitura administrativa bruta de lances (`GET /lance?leilao={id}`) exige perfil ADMIN. O histórico público e filtrado está em `GET /leiloes/{id}`.

Execute `.\mvnw.cmd "-Dtest=LanceServiceTests" test` para verificar as regras de lance.

## Catálogo e painel

- `GET /leiloes`: público, `termo`, `categoria`, `anteriores`, `inicio`, `fim`, `page`, `size`, `sort`. Datas ISO locais; página inicial 0; tamanho entre 1 e 100. Exemplo: `/leiloes?termo=Corolla&size=12&sort=dataHoraFim,asc`.
- `GET /leiloes/{id}`: dados públicos, imagens, preço atual e últimos 10 lances. Rascunhos e cancelados não são públicos.
- `GET /categorias`: categorias públicas paginadas.
- `/painel/leiloes`: CRUD de ADMIN e VENDEDOR; vendedores alteram somente os próprios. Anúncios com lances mantêm o bloqueio de edição/exclusão.
- `/painel/categorias`: CRUD ADMIN. Categorias com leilões não podem ser excluídas.
- `/pessoas`, `/perfis`: administração paginada. `POST/DELETE /pessoas/{id}/perfis/{perfil}` atribui ou retira perfis. A conta autenticada também pode consultar/editar os próprios dados em `/conta`, sem alterar perfis.
- `POST /leiloes/{id}/imagens`: multipart, campo `arquivo`, JPEG/PNG até 5 MB e 20 megapixels, limite de 12 fotos. O arquivo é decodificado e salvo como PNG em blocos de até 1 MiB na tabela `imagem_conteudo`, com nome aleatório. A exclusão da imagem remove os blocos na mesma transação. Listagem/remoção exigem ADMIN ou vendedor responsável. Fotos privadas têm rota autenticada de leitura.
- `/feedbacks`: criação por participante de leilão encerrado, uma avaliação por autor/leilão. Autor ou ADMIN pode editar/excluir. `GET /vendedores/{id}/feedbacks` expõe notas e comentários públicos paginados.

Listas usam `{ content, number, size, totalElements, totalPages }`. Erros incluem `codigo`, `erro`, `mensagem`, `caminho`, `dataHora`, `detalhes` e `campos` (`campo`, `mensagem`, `codigo` da validação). Os antigos endpoints de pessoa/perfil/associação/imagem/feedback foram desativados; use as rotas acima.

## Dados locais de demonstração

Ative **somente no ambiente local** com `SPRING_PROFILES_ACTIVE=demo` ou `--spring.profiles.active=demo`. São criados 24 anúncios fictícios, 6 categorias, lances e avaliações. O processo é idempotente e não altera anúncios/contas existentes. Não inclui fotos de veículos reais: elas podem ser enviadas no painel.

| Conta | E-mail | Senha local |
| --- | --- | --- |
| Administrador | admin@leilao.local | Carros#2026 |
| Vendedor | vendedor@leilao.local | Carros#2026 |
| Comprador | comprador@leilao.local | Carros#2026 |

As contas só são criadas no perfil `demo`. Não ative esse perfil em produção. A inicialização normal cria apenas os três tipos de perfil, sem contas padrão.

## Validação

`AtividadesTests` exercita catálogo público, paginação, filtros, CRUD, validação, permissões, upload válido/falso, avaliações e invalidação de sessão. Usa H2 e e-mail simulado, sem tocar no banco real. Execute com `./mvnw test` ou Maven instalado. Nesta máquina a validação foi executada com dependências já disponíveis (Spring Boot 3.4.5/JJWT 0.11.5); o POM principal permanece em 3.5.0/0.11.2. A validação com as versões exatas e a auditoria de dependências exigem acesso aos repositórios externos.

### Imagens externas e atualização de lances

`POST /leiloes/{id}/imagens/url` aceita `{ "url": "https://site.example/carro.png" }`. Somente URLs HTTPS com extensão `.png`, `.jpg`, `.jpeg` ou `.webp` são aceitas. O arquivo permanece no site indicado, sem download pelo servidor. O painel também aceita upload de JPEG/PNG.

`GET /ws/leiloes/{id}` abre um canal público somente de leitura. Depois de um lance confirmado na transação, os clientes do leilão recebem `{"tipo":"LANCE_ATUALIZADO","leilaoId":123}` e consultam `GET /leiloes/{id}` para exibir o maior valor e os últimos lances. Somente origens listadas em `leilao.websocket-origins` podem conectar.
