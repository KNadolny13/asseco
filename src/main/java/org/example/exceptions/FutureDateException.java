package org.example.exceptions;

import java.time.LocalDate;

public class FutureDateException extends RuntimeException {
    public FutureDateException(LocalDate date) {
        super(String.format("Date %s is from future", date));
    }
}
