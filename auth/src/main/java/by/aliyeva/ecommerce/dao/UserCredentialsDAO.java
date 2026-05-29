package by.aliyeva.ecommerce.dao;

import by.aliyeva.ecommerce.mapper.UserCredentialsRowMapper;
import by.aliyeva.ecommerce.model.UserCredentials;
import java.sql.PreparedStatement;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserCredentialsDAO {

  private final JdbcTemplate jdbcTemplate;
  private final UserCredentialsRowMapper rowMapper;

  private static final class SQL {
    static final String SAVE_USER_CREDENTIALS = "INSERT INTO user_credentials (login, password_hash, user_id) VALUES (?, ?, ?)";
    static final String GET_USER_CREDENTIALS_BY_LOGIN = "SELECT * FROM user_credentials WHERE login = ?";
  }

  public UserCredentials save(UserCredentials userCredentials) {
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(SQL.SAVE_USER_CREDENTIALS, new String[]{"id"});
      ps.setString(1, userCredentials.getLogin());
      ps.setString(2, userCredentials.getPasswordHash());
      ps.setLong(3, userCredentials.getUserId());
      return ps;
    }, keyHolder);

    userCredentials.setId(keyHolder.getKey().longValue());
    return userCredentials;
  }

  public Optional<UserCredentials> findByLogin(String login) {
    try {
      return Optional.ofNullable(
          jdbcTemplate.queryForObject(SQL.GET_USER_CREDENTIALS_BY_LOGIN, rowMapper, login));
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }
}
