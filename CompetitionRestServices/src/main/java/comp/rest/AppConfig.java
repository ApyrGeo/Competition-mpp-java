package comp.rest;

import comp.persistance.ChallengeRepository;
import comp.persistance.DB.ChallengeDBRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class AppConfig {

    @Bean
    public Properties dbProperties() {
        Properties props = new Properties();
        props.setProperty("jdbc.url", "jdbc:sqlite:C:\\Users\\geose\\OneDrive\\Desktop\\Facultate\\SEM_IV\\MPP\\competitions.db");

        return props;
    }

    @Bean
    public ChallengeRepository challengeRepository(Properties dbProperties) {
        return new ChallengeDBRepository(dbProperties);
    }
}
