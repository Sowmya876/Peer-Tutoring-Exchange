package edu.sst.peertutoringexchange.exception;

public class TutorProfileNotFoundException extends RuntimeException {
    public TutorProfileNotFoundException(Long id) { super("Tutor profile with ID " + id + " was not found."); }
}
