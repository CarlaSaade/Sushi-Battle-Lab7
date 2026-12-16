package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;

/** Start with: mvn -f server/pom.xml exec:java */
public final class App {
    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 3000 : Integer.parseInt(args[0]);
        if (port < 1024 || port > 65535) throw new IllegalArgumentException("Invalid TCP port");
        new ArenaServer(port).listen();
    }
}
