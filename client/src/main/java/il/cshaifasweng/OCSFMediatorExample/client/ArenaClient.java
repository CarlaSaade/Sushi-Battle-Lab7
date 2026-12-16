package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;
import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.ArenaSnapshot;
import il.cshaifasweng.OCSFMediatorExample.entities.ArenaNotice;

/** Socket adapter: publishes server updates into EventBus. */
public final class ArenaClient extends AbstractClient {
    private volatile boolean intentionalClose;

    public ArenaClient(String host, int port) { super(host, port); }

    @Override
    protected void handleMessageFromServer(Object msg) {
        if (msg instanceof ArenaSnapshot || msg instanceof ArenaNotice) EventBus.getDefault().post(msg);
    }

    @Override
    protected void connectionClosed() {
        if (!intentionalClose) EventBus.getDefault().post(new ConnectionLostEvent("Connection to the server closed."));
    }

    @Override
    protected void connectionException(Exception e) {
        if (!intentionalClose) EventBus.getDefault().post(new ConnectionLostEvent("Network error: " + e.getMessage()));
    }

    public void disconnect() {
        intentionalClose = true;
        try { closeConnection(); } catch (Exception ignored) { }
    }
}
