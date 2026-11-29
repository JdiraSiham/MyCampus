package ma.ensam.mycampus.dao.entities.enums;

import java.time.LocalDateTime;

public enum StatutReservation {
    EN_ATTENTE,
    VALIDEE,
    REFUSEE,
    ANNULEE;

    public static final String MOTIF_EXPIRATION =
            "Réservation annulée automatiquement car la date prévue est dépassée sans validation du gestionnaire.";

    public boolean estExpiree(LocalDateTime dateDebut, LocalDateTime maintenant) {
        return this == EN_ATTENTE && !dateDebut.isAfter(maintenant);
    }
}
