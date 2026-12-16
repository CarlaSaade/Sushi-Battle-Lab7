package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** A targeted, non-game-state notification from the server. */
public final class ArenaNotice implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String message;
    private final boolean rejected;

    public ArenaNotice(String message, boolean rejected) {
        this.message = message;
        this.rejected = rejected;
    }

    public String getMessage() { return message; }
    public boolean isRejected() { return rejected; }
}
