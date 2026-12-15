package patmal.workshops.student.impl.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * The Java configuration of the container.
 *
 * - @ComponentScan: all our beans (facade, managers, repository) are under the logic package.
 * - @PropertySource: loads the settings of the system (the team limits) into the environment,
 *   so @Value("${...}") can read them.
 */
@Configuration
@ComponentScan("patmal.workshops.student.impl.logic")
@PropertySource("classpath:application.properties")
public class WorkshopSystemConfig {
}