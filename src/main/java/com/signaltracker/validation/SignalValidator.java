package com.signaltracker.validation;

import com.signaltracker.dto.SignalRequest;
import com.signaltracker.entity.Direction;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDateTime;

public class SignalValidator implements ConstraintValidator<ValidSignal, SignalRequest> {

    @Override
    public boolean isValid(SignalRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }

        boolean valid = true;

        if (context != null) {
            context.disableDefaultConstraintViolation();
        }

        if (request.getDirection() == Direction.BUY) {
            if (request.getStopLoss().compareTo(request.getEntryPrice()) >= 0) {
                addViolation(context, "For BUY signal, stop loss must be less than entry price");
                valid = false;
            }
            if (request.getTargetPrice().compareTo(request.getEntryPrice()) <= 0) {
                addViolation(context, "For BUY signal, target price must be greater than entry price");
                valid = false;
            }
        } else if (request.getDirection() == Direction.SELL) {
            if (request.getStopLoss().compareTo(request.getEntryPrice()) <= 0) {
                addViolation(context, "For SELL signal, stop loss must be greater than entry price");
                valid = false;
            }
            if (request.getTargetPrice().compareTo(request.getEntryPrice()) >= 0) {
                addViolation(context, "For SELL signal, target price must be less than entry price");
                valid = false;
            }
        }

        // Time validations
        if (request.getEntryTime() != null && request.getExpiryTime() != null) {
            if (request.getExpiryTime().isBefore(request.getEntryTime()) || request.getExpiryTime().isEqual(request.getEntryTime())) {
                addViolation(context, "Expiry time must be after entry time");
                valid = false;
            }

            LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
            if (request.getEntryTime().isBefore(twentyFourHoursAgo)) {
                addViolation(context, "Entry time cannot be more than 24 hours in the past");
                valid = false;
            }
        }

        return valid;
    }

    private void addViolation(ConstraintValidatorContext context, String message) {
        if (context != null) {
            context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        }
    }
}
