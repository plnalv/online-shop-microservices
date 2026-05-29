package by.aliyeva.ecommerce.repository;

import by.aliyeva.ecommerce.entity.CardInfo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardInfoRepository extends JpaRepository<CardInfo, Long> {

  List<CardInfo> findByUserId(Long userId);

  Optional<CardInfo> findByNumber(String number);

}
