package realestate.securityservice;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CredentialPropertiesTest {
    @ParameterizedTest
    @CsvSource({
            "jwt.secret, JWT_SECRET",
            "cloudinary.api_key, CLOUDINARY_API_KEY",
            "cloudinary.api_secret, CLOUDINARY_API_SECRET",
            "spring.datasource.password, DB_PASSWORD",
            "spring.mail.password, MAIL_PASSWORD"
    })
    void requiresExternalValueWithoutFallback(String property, String variable) throws IOException {
        var config = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"));
        var expression = config.getProperty(property);
        var environment = new MockEnvironment();
        assertThrows(IllegalArgumentException.class, () -> environment.resolveRequiredPlaceholders(expression));

        var value = UUID.randomUUID().toString();
        environment.setProperty(variable, value);
        assertEquals(value, environment.resolveRequiredPlaceholders(expression));
    }
}
