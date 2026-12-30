package dev.casteels.baropkamp.usecase;

import com.vaadin.browserless.SecuredBrowserlessApplicationContext;
import com.vaadin.browserless.SpringBrowserlessApplicationContext;
import dev.casteels.baropkamp.BarOpKampApplication;
import dev.casteels.baropkamp.TestcontainersConfiguration;
import dev.casteels.baropkamp.account.LeakedPasswordServiceClient;
import dev.casteels.baropkamp.account.LeakedPasswordServiceClientFake;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * The application the scenarios run against: the real services and a PostgreSQL container, with the
 * views driven in the JVM by Vaadin Browserless. Only the Email Service, the Leaked Password Service and the
 * browser are replaced.
 */
@CucumberContextConfiguration
@SpringBootTest
@Import({ TestcontainersConfiguration.class, CucumberSpringConfiguration.Browserless.class })
class CucumberSpringConfiguration {

    // The Email Service: replaced so that no scenario reaches a mail server.
    @MockitoBean
    private JavaMailSenderImpl mailSender;

    // The Leaked Password Service: replaced so that no scenario reaches the real service (NFR-026).
    static final LeakedPasswordServiceClientFake LEAKED_PASSWORD_SERVICE = new LeakedPasswordServiceClientFake();

    @TestBean
    private LeakedPasswordServiceClient leakedPasswordService;

    static LeakedPasswordServiceClient leakedPasswordService() {
        return LEAKED_PASSWORD_SERVICE;
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Browserless {

        @Bean
        SecuredBrowserlessApplicationContext<Authentication> browserlessApplicationContext(
                ApplicationContext applicationContext) {
            return SpringBrowserlessApplicationContext.createSecured(applicationContext,
                    BarOpKampApplication.class);
        }

        // The browser of the Staff User, which Browserless does not have (UC-011 BR-006, BR-007).
        @Bean
        @Primary
        TestBrowser testBrowser() {
            return new TestBrowser();
        }
    }
}
