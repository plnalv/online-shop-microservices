package by.aliyeva.ecommerce.config;

import jakarta.annotation.PostConstruct;
import liquibase.Liquibase;
import liquibase.database.DatabaseFactory;
import liquibase.ext.mongodb.database.MongoLiquibaseDatabase;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LiquibaseMongoConfig {

  @Value("${spring.data.mongodb.username}")
  private String username;

  @Value("${spring.data.mongodb.password}")
  private String password;

  @Value("${spring.data.mongodb.host}")
  private String host;

  @Value("${spring.data.mongodb.port}")
  private int port;

  @Value("${spring.data.mongodb.database}")
  private String database;

  @Value("${spring.data.mongodb.authentication-database}")
  private String authDatabase;

  @Value("${spring.liquibase.change-log}")
  private String changeLogFile;

  @Value("${spring.liquibase.enabled:true}")
  private boolean liquibaseEnabled;

  @PostConstruct
  public void runMigrations() {

    if (!liquibaseEnabled) {
      return;
    }

    String url = String.format("mongodb://%s:%s@%s:%d/%s?authSource=%s",
        username, password, host, port, database, authDatabase);

    String changelogPath = changeLogFile.replace("classpath:", "").replaceFirst("^/", "");

    try (MongoLiquibaseDatabase mongoDatabase = (MongoLiquibaseDatabase) DatabaseFactory
        .getInstance()
        .openDatabase(
            url,
            null,
            null,
            null,
            new ClassLoaderResourceAccessor());

        Liquibase liquibase = new Liquibase(
            changelogPath,
            new ClassLoaderResourceAccessor(),
            mongoDatabase)) {

      liquibase.update();

    } catch (Exception e) {
      throw new RuntimeException("Liquibase migration failed", e);
    }
  }
}