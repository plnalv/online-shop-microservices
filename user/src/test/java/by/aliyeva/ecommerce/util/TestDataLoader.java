package by.aliyeva.ecommerce.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.Map;

public class TestDataLoader {

  private static final ObjectMapper objectMapper;

  static {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  public static <T> Map<String, T> loadTestData(String fileName, TypeReference<Map<String, T>> typeReference) {
    ClassPathResource resource = new ClassPathResource(fileName);
    try {
      return objectMapper.readValue(resource.getInputStream(), typeReference);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
