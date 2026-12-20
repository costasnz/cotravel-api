package pt.isec.pd.cotravel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CoTravelApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoTravelApplication.class, args);
    }
}
