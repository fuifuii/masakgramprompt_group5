package edu.utem.ftmk.masakgramprompt;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import edu.utem.ftmk.masakgramprompt.repository.LlmModelRepository;


@SpringBootApplication
@EnableScheduling
public class MasakGramPromptApplication {

    public static void main(String[] args) {
        SpringApplication.run(MasakGramPromptApplication.class, args);
    }

    @Bean
    public CommandLineRunner testDatabaseConnection(LlmModelRepository repository) {
        return args -> {
            System.out.println("======================================");
            System.out.println("TESTING DATABASE CONNECTION...");
            long modelCount = repository.count();
            System.out.println("Success! Found " + modelCount + " LLM models in the database.");
            System.out.println("======================================");
        };
    }
}