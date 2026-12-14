# Deploy gratuito

## Recursos

- API Spring Boot no Render Free, via Docker.
- Frontend React/Vite como Static Site no Render.
- Banco MySQL compatível no TiDB Cloud Starter, mantendo o limite de gasto em zero.
- E-mails transacionais pela API HTTPS do Brevo.

O Render Free pode suspender a API após 15 minutos sem tráfego e o primeiro acesso pode demorar cerca de um minuto. O banco gratuito do Render expira em 30 dias, por isso esta configuração usa TiDB. A API do Brevo evita as portas SMTP que o Render Free bloqueia.

## 1. Banco TiDB

1. Crie uma instância **TiDB Cloud Starter MySQL-compatible** e deixe o limite de gasto em `0`.
2. Crie uma senha para o usuário do banco e copie host, porta `4000`, nome do banco, usuário e senha na opção de conexão.
3. No Render, configure `SPRING_DATASOURCE_URL` neste formato:

   `jdbc:mysql://HOST:4000/NOME_DO_BANCO?sslMode=VERIFY_IDENTITY`

4. Configure `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` com os valores do TiDB. O Hibernate cria/atualiza as tabelas e os perfis na inicialização.

O Starter oferece uma cota mensal gratuita e restringe novas conexões se a cota for atingida. Não informe cartão nem aumente o limite de gasto.

## 2. E-mail Brevo

1. Crie uma conta Brevo, gere uma chave de API e valide um remetente em **Transactional > Senders** (ou a área equivalente da conta).
2. No serviço `leilao-api` do Render, preencha `BREVO_API_KEY` e `BREVO_SENDER_EMAIL` com a chave e o endereço remetente validado. `BREVO_SENDER_NAME` pode permanecer como `Leilao de Carros`.
3. O cadastro e a recuperação de senha usam a API transacional HTTPS do Brevo. Não coloque a chave no frontend nem nos arquivos versionados.

O plano gratuito do Brevo permite até 300 envios por dia. A ativação de envio depende da validação da conta e do remetente.

## 3. Criar admin e comprador

Preencha estes valores nas variáveis de ambiente do serviço antes do primeiro deploy:

| Variável | Uso |
| --- | --- |
| `BOOTSTRAP_ADMIN_EMAIL` | E-mail do administrador |
| `BOOTSTRAP_ADMIN_PASSWORD` | Senha exclusiva, com 12 a 72 bytes |
| `BOOTSTRAP_ADMIN_NAME` | Nome exibido (opcional) |
| `BOOTSTRAP_BUYER_EMAIL` | E-mail do comprador, diferente do admin |
| `BOOTSTRAP_BUYER_PASSWORD` | Senha exclusiva, com 12 a 72 bytes |
| `BOOTSTRAP_BUYER_NAME` | Nome exibido (opcional) |

Na inicialização, a API cria as contas com senha BCrypt e os perfis `ADMIN` e `COMPRADOR`. O processo é idempotente e não redefine senha de contas já existentes. As senhas não são fornecidas por padrão: defina-as no Render e guarde-as em local seguro.

## 4. Render

1. Faça push das alterações para os repositórios GitHub. O Render só consegue implantar conteúdo que esteja publicado no GitHub.
2. No painel Render, crie um **Blueprint** para cada repositório, apontando para seu `render.yaml`.
3. No backend, forneça as variáveis `SPRING_DATASOURCE_*`, `APP_CORS_ALLOWED_ORIGINS`, `LEILAO_WEBSOCKET_ORIGINS`, `BREVO_*` e `BOOTSTRAP_*` quando solicitadas.
4. No frontend, configure `VITE_API_URL` com a URL pública da API, por exemplo `https://leilao-api.onrender.com`.
5. Depois que o site estático for criado, copie sua origem HTTPS exata (sem barra final) para `APP_CORS_ALLOWED_ORIGINS` e `LEILAO_WEBSOCKET_ORIGINS` no backend e faça novo deploy.
6. Mantenha `SPRING_PROFILES_ACTIVE=prod`. Não ative o perfil `demo` em produção.

O arquivo `render.yaml` do backend gera `JWT_SECRET` automaticamente. Não compartilhe nem versiona os segredos inseridos no painel.


## Fotos dos leilões

O Hibernate cria a tabela `imagem_conteudo` no banco configurado ao iniciar a API com `ddl-auto=update`. Os uploads passam a fazer parte do backup do banco e consomem espaço no TiDB. Não é preciso configurar disco no Render. Imagens por URL continuam hospedadas na origem.

Antes de substituir a versão antiga, guarde uma cópia dos PNGs do diretório `uploads` se ainda estiverem disponíveis. Na inicialização, a API importa os arquivos presentes em `leilao.upload-dir` (padrão `uploads`) cujo nome corresponde a um registro sem conteúdo. A importação preserva os originais e não duplica fotos. Se o disco temporário já tiver sido descartado, será necessário reenviar os arquivos ausentes.
