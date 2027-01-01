package edu.sst.peertutoringexchange.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TrimmedSizeValidator implements ConstraintValidator<TrimmedSize, CharSequence> {
    private int min;
    private int max;

    @Override
    public void initialize(TrimmedSize constraint) {
        min = constraint.min();
        max = constraint.max();
    }

    @Override
    public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
        if (value == null) return true;
        int length = value.toString().trim().length();
        return length >= min && length <= max;
    }
}
