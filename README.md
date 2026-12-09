# Leilão de carros · API

API em Java 17, Spring Boot 3.5 e MySQL. O frontend usa esta API para cadastrar contas, anunciar veículos e registrar lances.

## Executar no Windows

1. Crie o banco `leilao`. O projeto procura o MySQL em `localhost:3304`. Ajuste `spring.datasource.url` e `spring.datasource.username` conforme o ambiente.
2. Copie `src/main/resources/application-secrets(exemplo).properties` para `application-secrets.properties` na mesma pasta. Preencha a senha do MySQL, o segredo JWT (ao menos 32 bytes) e a validade do token em milissegundos.
3. Configure um servidor SMTP para cadastro e recuperação de senha. Use `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_AUTH`, `SMTP_STARTTLS` e a propriedade `spring.mail.password`. Para desenvolvimento com capturador local de e-mail, informe o host e a porta dele.
4. Execute `.\mvnw.cmd spring-boot:run`. A API atende em `http://localhost:8080`.

## Fluxo

- Cadastro, login e recuperação ficam em `/autenticacao`. O login devolve um JWT. As requisições autenticadas usam `Authorization: Bearer <token>`.
- O vendedor cria uma categoria e anuncia o carro com período, lance inicial e incremento mínimo.
- Outra conta pode ofertar enquanto o leilão está aberto. A API valida o valor e impede alterações no anúncio depois do primeiro lance.
- Os recursos REST são `/categoria`, `/leilao`, `/lance`, `/imagem`, `/feedback`, `/pagamento`, `/pessoa`, `/perfil` e `/pessoa-perfil`. Pessoas, perfis, vínculos de perfil e pagamentos exigem o perfil ADMIN.
- Use `GET /lance?leilao={id}` para consultar o histórico de ofertas do veículo.

Execute `.\mvnw.cmd "-Dtest=LanceServiceTests" test` para verificar as regras de lance.
