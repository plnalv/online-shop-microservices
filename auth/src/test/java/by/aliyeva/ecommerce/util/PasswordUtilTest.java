package by.aliyeva.ecommerce.util;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

  @Test
  void hashPassword_WhenTheSamePassword_ThenGenerateDifferentHashes() {
    String password = "testPassword";

    String hashed1 = PasswordUtil.hashPassword(password);
    String hashed2 = PasswordUtil.hashPassword(password);

    assertAll(
        () -> assertNotNull(hashed1),
        () -> assertNotNull(hashed2),
        () -> assertNotEquals(hashed1, hashed2)
    );
  }

  @Test
  void verifyPassword_WhenCorrectAndIncorrectPassword_ShouldReturnTrueForCorrectAndFalseForIncorrect() {
    String correctPassword = "testPassword";
    String incorrectPassword = "wrongPassword";

    String hashed = PasswordUtil.hashPassword(correctPassword);

    assertAll(
        () -> assertNotNull(hashed),
        () -> assertTrue(PasswordUtil.verifyPassword(correctPassword, hashed)),
        () -> assertFalse(PasswordUtil.verifyPassword(incorrectPassword, hashed))
    );
  }
}
