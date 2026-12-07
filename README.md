# Portal de Vendas

Requer Java 21, credenciais disponíveis na cadeia padrão do AWS SDK e a fila SQS `pedidos-novos` já criada na região configurada.

Execute `./mvnw spring-boot:run` e informe código, produto, quantidade e valor, um por linha. Encerre a entrada com Ctrl+D. O valor pode usar ponto ou vírgula decimal.

A região padrão é `us-east-1`; altere-a com `--aws.region=REGIAO`. Para LocalStack, configure credenciais de teste na cadeia padrão (por exemplo, `AWS_ACCESS_KEY_ID` e `AWS_SECRET_ACCESS_KEY`) e execute `./mvnw spring-boot:run -Dspring-boot.run.arguments="--aws.endpoint-url=http://localhost:4566 --aws.region=us-east-1"`.

Execute os testes com `./mvnw test`. Uma falha de envio é registrada no log; o pedido não é persistido nem reenviado pela aplicação.