package by.aliyeva.ecommerce.repository;

import by.aliyeva.ecommerce.model.entity.Item;
import java.util.List;
import java.util.Optional;

public interface ItemDao {

  Item createItem(Item item);

  Optional<Item> getItemById(Long id);

  List<Item> getAllItems();
}
