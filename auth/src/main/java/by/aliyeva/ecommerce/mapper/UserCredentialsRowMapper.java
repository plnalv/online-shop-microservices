package by.aliyeva.ecommerce.mapper;

import by.aliyeva.ecommerce.model.UserCredentials;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class UserCredentialsRowMapper implements RowMapper<UserCredentials> {

  @Override
  public UserCredentials mapRow(ResultSet rs, int rowNum) throws SQLException {
    UserCredentials credentials = new UserCredentials();
    credentials.setId(rs.getLong("id"));
    credentials.setLogin(rs.getString("login"));
    credentials.setPasswordHash(rs.getString("password_hash"));
    credentials.setUserId(rs.getLong("user_id"));
    return credentials;
  }
}
