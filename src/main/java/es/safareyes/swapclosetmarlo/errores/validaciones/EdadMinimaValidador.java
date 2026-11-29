package es.safareyes.swapclosetmarlo.errores.validaciones;

import es.safareyes.swapclosetmarlo.errores.validaciones.EdadMinima;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Period;

public class EdadMinimaValidador
        implements ConstraintValidator<EdadMinima, Timestamp> {

    @Override
    public boolean isValid(Timestamp fecha, ConstraintValidatorContext context) {

        if (fecha == null) {
            return false;
        }

        LocalDate nacimiento = fecha.toLocalDateTime().toLocalDate();
        LocalDate hoy = LocalDate.now();

        return Period.between(nacimiento, hoy).getYears() >= 16;
    }
}
