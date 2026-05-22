package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests du validateur de mot de passe")
public class PasswordValidatorTest {

    @Test
    @DisplayName("Un mot de passe correct est valide")
    public void isValidWithCorrectPasswordReturnsTrue() {
        PasswordValidator validator = new PasswordValidator();

        boolean resultat = validator.isValid("Password1!");

        assertTrue(resultat);
    }

    @Test
    @DisplayName("Un mot de passe incorrect est invalide")
    public void isValidWithIncorrectPasswordReturnsFalse() {
        PasswordValidator validator = new PasswordValidator();

        boolean resultat = validator.isValid("short1!");

        assertFalse(resultat);
    }

    @ParameterizedTest(name = "password = {0}, resultat attendu = {1}")
    @DisplayName("Validation avec CsvSource")
    @CsvSource(value = {
            "Password1!, true",
            "Admin2024@, true",
            "short1!, false",
            "PASSWORD1!, false",
            "password1!, false",
            "Password!, false",
            "Password1, false",
            "NULL, false"
    }, nullValues = "NULL")
    public void isValidReturnsExpectedResult(String password, boolean resultatAttendu) {
        PasswordValidator validator = new PasswordValidator();

        boolean resultat = validator.isValid(password);

        assertEquals(resultatAttendu, resultat);
    }

    @ParameterizedTest(name = "password invalide = {0}")
    @DisplayName("Plusieurs mots de passe invalides avec ValueSource")
    @ValueSource(strings = {
            "short1!",
            "PASSWORD1!",
            "password1!",
            "Password!",
            "Password1"
    })
    public void isValidWithInvalidPasswordsReturnsFalse(String password) {
        PasswordValidator validator = new PasswordValidator();

        boolean resultat = validator.isValid(password);

        assertFalse(resultat);
    }

    @ParameterizedTest(name = "password = {0}")
    @DisplayName("Null et chaine vide sont invalides")
    @NullAndEmptySource
    public void isValidWithNullOrEmptyStringReturnsFalse(String password) {
        PasswordValidator validator = new PasswordValidator();

        boolean resultat = validator.isValid(password);

        assertFalse(resultat);
    }

    @ParameterizedTest(name = "password = {0}, message attendu = {1}")
    @DisplayName("Messages d'erreur avec MethodSource")
    @MethodSource("expectedMessages")
    public void getErrorMessageReturnsExpectedMessage(String password, String messageAttendu) {
        PasswordValidator validator = new PasswordValidator();

        String message = validator.getErrorMessage(password);

        assertEquals(messageAttendu, message);
    }

    private static Stream<Arguments> expectedMessages() {
        return Stream.of(
                Arguments.of(null, "Password must not be null"),
                Arguments.of("short1!", "Password must contain at least 8 characters"),
                Arguments.of("PASSWORD1!", "Password must contain at least one lowercase letter"),
                Arguments.of("password1!", "Password must contain at least one uppercase letter"),
                Arguments.of("Password!", "Password must contain at least one digit"),
                Arguments.of("Password1", "Password must contain at least one special character"),
                Arguments.of("Password1!", "Password is valid")
        );
    }
}