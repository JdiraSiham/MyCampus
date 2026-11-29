package ma.ensam.mycampus.dao.repositories;

import ma.ensam.mycampus.dao.entities.ReservationSalle;
import ma.ensam.mycampus.dao.entities.enums.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface ReservationSalleRepository extends JpaRepository<ReservationSalle, Long> {

    List<ReservationSalle> findByDemandeurId(Long demandeurId);

    List<ReservationSalle> findBySalleId(Long salleId);

    List<ReservationSalle> findByStatut(StatutReservation statut);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ReservationSalle r where r.id = :id")
    Optional<ReservationSalle> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<ReservationSalle> findByStatutAndDateDebutLessThanEqual(
            StatutReservation statut, LocalDateTime dateDebut);

    boolean existsBySalleIdAndStatutInAndDateFinAfter(
            Long salleId, List<StatutReservation> statuts, LocalDateTime date);

    boolean existsBySalleIdAndStatutInAndDateDebutBeforeAndDateFinAfter(
            Long salleId, List<StatutReservation> statuts,
            LocalDateTime fin, LocalDateTime debut);
    List<ReservationSalle> findByDemandeurIdAndStatutInAndDateFinAfter(
            Long demandeurId, List<StatutReservation> statuts, LocalDateTime date);
}