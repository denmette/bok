package dev.casteels.baropkamp;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Runs work that must not delay an answer, such as the report of a sign-in block, on Spring's task executor.
 */
@Configuration(proxyBeanMethods = false)
@EnableAsync
class AsyncConfiguration {
}
