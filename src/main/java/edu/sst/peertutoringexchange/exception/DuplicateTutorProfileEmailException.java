package edu.sst.peertutoringexchange.exception;

public class DuplicateTutorProfileEmailException extends RuntimeException {
    public DuplicateTutorProfileEmailException(String email) { super("A tutor profile already uses email " + email + "."); }
}
