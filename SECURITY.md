# Revisão de segurança

Referência utilizada: OWASP Top 10:2025 — https://top10.owasp.org/2025/

## Correções implementadas

- A01 - As entidades relacionadas a pessoas omitem e-mail, senha, foto e atributos internos nas respostas. Rotas administrativas continuam restritas a ADMIN. Os proprietários dos anúncios são definidos a partir da sessão. A leitura dos endpoints legados de leilão fica restrita ao ADMIN e ao vendedor dono; a leitura bruta de lances fica restrita ao ADMIN.
- A02 — A API envia política de conteúdo restritiva e política de referência. CORS aceita uma lista explícita configurável por `app.cors.allowed-origins`; em produção, configure somente a origem HTTPS do frontend. HTTPS/HSTS devem ser configurados no servidor de publicação.
- A04 e A07 — Senhas usam BCrypt. Novas senhas exigem oito caracteres e têm limite de 72 bytes. Login simultâneo é permitido; logout e alteração de senha invalidam todos os tokens da conta por uma versão persistida no banco. Tokens antigos sem versão exigem novo login.
- A05 e A08 — Textos têm limites de tamanho. O cadastro de leilão copia somente campos permitidos. Consultas parametrizadas existentes são preservadas. O React renderiza os textos informados pelo usuário.
- A06 — O filtro de autenticação limita os POSTs por endereço remoto a 20 por minuto, com mapa limitado a dez mil endereços. Esse controle é local a uma instância e não confia em cabeçalhos encaminhados pelo cliente.
- A09 e A10 — Erros internos registram a classe da falha sem registrar senhas ou tokens. Falhas de autorização, JSON inválido e conflitos de integridade recebem respostas específicas e mensagens genéricas. Ainda falta centralização de logs de segurança e alertas; o log local não é monitoramento de produção.
- Frontend — O token passa a usar sessionStorage. O token antigo do localStorage é removido. Isso conserva a sessão ao recarregar a aba, mas scripts executados na mesma origem ainda podem acessá-lo.

## Limites e validação pendente

Esta revisão cobre o código e os fluxos modificados. Não constitui certificação de ausência de vulnerabilidades.

A auditoria npm falhou por indisponibilidade de DNS para registry.npmjs.org. A03 permanece pendente de uma auditoria de dependências com acesso ao registro e atualização dos componentes afetados. A compilação local foi verificada com o conjunto de dependências disponível, baseado em Spring Boot 3.4.5. O POM do projeto continua em 3.5.0.

Em publicação, configurar HTTPS, segredos próprios, limites e monitoramento centralizados, backups e usuário de banco com privilégios mínimos. A captura de e-mail e a conta de teste pertencem somente ao iniciador local.
