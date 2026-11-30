package electricityanalyzer;

public class InvalidApplianceDataException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidApplianceDataException(String message) {
        super(message);
    }
}