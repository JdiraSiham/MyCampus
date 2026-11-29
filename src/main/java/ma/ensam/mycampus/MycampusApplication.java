package ma.ensam.mycampus;

import ma.ensam.mycampus.service.interfaces.UtilisateurService;
import ma.ensam.mycampus.service.interfaces.ReservationMaterielService;
import ma.ensam.mycampus.service.interfaces.ReservationSalleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Clock;
import java.time.ZoneId;
import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class MycampusApplication {

    private static final ZoneId APPLICATION_ZONE = ZoneId.of("UTC");

    private final ObjectProvider<ReservationSalleService> reservationSalleService;
    private final ObjectProvider<ReservationMaterielService> reservationMaterielService;

    public MycampusApplication(
            ObjectProvider<ReservationSalleService> reservationSalleService,
            ObjectProvider<ReservationMaterielService> reservationMaterielService) {
        this.reservationSalleService = reservationSalleService;
        this.reservationMaterielService = reservationMaterielService;
    }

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

    @Scheduled(
            fixedDelayString = "${mycampus.reservations.expiration-interval-ms:60000}",
            initialDelayString = "${mycampus.reservations.expiration-initial-delay-ms:0}")
    public void annulerReservationsExpirees() {
        reservationSalleService.getObject().annulerReservationsExpirees();
        reservationMaterielService.getObject().annulerReservationsExpirees();
    }

    @Bean
    public CommandLineRunner initialiserDonnees(UtilisateurService utilisateurService) {
        return args -> utilisateurService.initialiserPremierAdmin();
    }
}