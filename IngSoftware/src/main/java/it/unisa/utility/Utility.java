package it.unisa.utility;

import java.time.Duration;
import java.time.LocalDateTime;

public class Utility {
    public final static long settimana = 7L * 60 * 24;
    public static boolean checkSovrapposizioneIntervalli(LocalDateTime aInizio, LocalDateTime aFine,LocalDateTime bInizio, LocalDateTime bFine) {
        long durataA = Duration.between(aInizio, aFine).toMinutes();
        long DurataB = Duration.between(bInizio, bFine).toMinutes();
        if (durataA >= settimana || DurataB >= settimana) return  true;

        long a0 = (aInizio.getDayOfWeek().getValue() - 1) * 24L * 60 + aInizio.getHour() * 60L + aInizio.getMinute();
        long a1 = a0 + durataA;
        long b0 = (bInizio.getDayOfWeek().getValue() - 1) * 24L * 60 + bInizio.getHour() * 60L + bInizio.getMinute();
        long b1 = b0 + DurataB;

        if (
            (a0 < b1 - settimana && b0 - settimana < a1)||
            (a0 < b1 && b0 < a1)||
            (a0 < b1 + settimana && b0 + settimana < a1)) return true;

        return false;
    }
}
