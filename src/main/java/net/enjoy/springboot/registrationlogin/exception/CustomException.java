package net.enjoy.springboot.registrationlogin.exception;

public class CustomException extends RuntimeException {
    private final String errorCode;
    private final String details;

    public CustomException(String message, String errorCode, String details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }

    public CustomException(String message, String errorCode) {
        this(message, errorCode, null);
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getDetails() {
        return details;
    }

    // Specific exception types as static inner classes
    public static class LocationNotFoundException extends CustomException {
        public LocationNotFoundException(String details) {
            super("Location not found", "LOCATION_001", details);
        }
    }

    public static class PoliceStationNotFoundException extends CustomException {
        public PoliceStationNotFoundException(String area) {
            super("No police station found in area: " + area, "POLICE_001");
        }
    }

    public static class CallInitiationFailedException extends CustomException {
        public CallInitiationFailedException(String reason) {
            super("Failed to initiate emergency call", "CALL_001", reason);
        }
    }
}