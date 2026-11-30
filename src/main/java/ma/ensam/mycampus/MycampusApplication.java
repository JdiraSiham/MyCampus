package ma.ensam.mycampus;

import ma.ensam.mycampus.service.interfaces.UtilisateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.ZoneId;
import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class MycampusApplication {

    private static final ZoneId APPLICATION_ZONE = ZoneId.of("UTC");

    static {
        TimeZone.setDefault(TimeZone.getTimeZone(APPLICATION_ZONE));
    }

    public static void main(String[] args) {
        SpringApplication.run(MycampusApplication.class, args);
    }

    @Bean
    public Clock applicationClock() {
        return Clock.system(APPLICATION_ZONE);
    }

    @Bean
    public CommandLineRunner initialiserDonnees(UtilisateurService utilisateurService) {
        return args -> utilisateurService.initialiserPremierAdmin();
    }
}