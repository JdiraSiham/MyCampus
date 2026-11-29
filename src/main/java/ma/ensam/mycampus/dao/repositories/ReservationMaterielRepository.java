package ma.ensam.mycampus.dao.repositories;

import ma.ensam.mycampus.dao.entities.ReservationMateriel;
import ma.ensam.mycampus.dao.entities.enums.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface ReservationMaterielRepository extends JpaRepository<ReservationMateriel, Long> {

    List<ReservationMateriel> findByDemandeurId(Long demandeurId);

    List<ReservationMateriel> findByMaterielId(Long materielId);

    List<ReservationMateriel> findByStatut(StatutReservation statut);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ReservationMateriel r where r.id = :id")
    Optional<ReservationMateriel> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<ReservationMateriel> findByStatutAndDateDebutLessThanEqual(
            StatutReservation statut, LocalDateTime dateDebut);

    boolean existsByMaterielIdAndStatutInAndDateFinAfter(
            Long materielId, List<StatutReservation> statuts, LocalDateTime date);
    List<ReservationMateriel> findByMaterielIdAndStatutInAndDateDebutBeforeAndDateFinAfter(
            Long materielId, List<StatutReservation> statuts,
            LocalDateTime fin, LocalDateTime debut);
    boolean existsByDemandeurIdAndMaterielIdAndStatut(
            Long demandeurId, Long materielId, StatutReservation statut);

    List<ReservationMateriel> findByMaterielIdAndStatutInAndDateDebutAfter(
            Long materielId, List<StatutReservation> statuts, LocalDateTime date);
    List<ReservationMateriel> findByDemandeurIdAndStatutInAndDateFinAfter(
            Long demandeurId, List<StatutReservation> statuts, LocalDateTime date);
}