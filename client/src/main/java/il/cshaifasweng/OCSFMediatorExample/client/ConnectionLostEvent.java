package il.cshaifasweng.OCSFMediatorExample.client;

/** Event emitted by OCSF's background reader thread. */
public final class ConnectionLostEvent {
    private final String message;
    public ConnectionLostEvent(String message) { this.message = message; }
    public String getMessage() { return message; }
}
