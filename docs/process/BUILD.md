Build individual jar files and execute
> mvn package -Padmin && java -jar target/admin.jar
> mvn package -Pbot && java -jar target/bot.jar
> mvn package -Pscraper && java -jar target/scraper.jar

Checks
> mvn pmd:pmd pmd:check
> mvn spotless:check
> mvn test
> mvn checkstyle:check
