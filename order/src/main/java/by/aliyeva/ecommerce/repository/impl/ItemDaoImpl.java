package by.aliyeva.ecommerce.repository.impl;

import by.aliyeva.ecommerce.mapper.ItemRowMapper;
import by.aliyeva.ecommerce.model.entity.Item;
import by.aliyeva.ecommerce.repository.ItemDao;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ItemDaoImpl implements ItemDao {

  private final JdbcTemplate jdbcTemplate;
  private final ItemRowMapper itemRowMapper;

  private static final class SQL {
    static final String SAVE_ITEM = "INSERT INTO items (name, price) VALUES(?, ?)";
    static final String GET_ITEM_BY_ID = "SELECT * FROM items WHERE id = ?";
    static final String GET_ALL_ITEMS = "SELECT * FROM items";
  }

  @Override
  public Item createItem(Item item) {
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(SQL.SAVE_ITEM, new String[]{"id"});
      ps.setString(1, item.getName());
      ps.setBigDecimal(2, item.getPrice());
      return ps;
    }, keyHolder);

    item.setId(keyHolder.getKey().longValue());
    return item;
  }

  @Override
  public Optional<Item> getItemById(Long id) {
    try{
      return Optional.ofNullable(
          jdbcTemplate.queryForObject(SQL.GET_ITEM_BY_ID, itemRowMapper, id));
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public List<Item> getAllItems() {
    return jdbcTemplate.query(SQL.GET_ALL_ITEMS, itemRowMapper);
  }
}