package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.scene.layout.GridPane;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import il.cshaifasweng.OCSFMediatorExample.entities.ArenaCommand;
import il.cshaifasweng.OCSFMediatorExample.entities.ArenaSnapshot;
import il.cshaifasweng.OCSFMediatorExample.entities.ArenaNotice;

/** All scene updates stay on the JavaFX UI thread. */
public final class ArenaController {
    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private TextField nameField;
    @FXML private Button connectionButton;
    @FXML private Button replayButton;
    @FXML private Label statusLabel;
    @FXML private Label symbolLabel;
    @FXML private Label opponentLabel;
    @FXML private Label roundLabel;
    @FXML private GridPane boardGrid;
    @FXML private ImageView headerSushi;

    private final Button[] squares = new Button[9];
    private volatile ArenaClient client;
    private ArenaSnapshot lastView;
    private volatile boolean shuttingDown;
    private Image sushiImage;
    private Image chopsticksImage;
    private static final int[][] LINES = {
        {0,1,2}, {3,4,5}, {6,7,8},
        {0,3,6}, {1,4,7}, {2,5,8},
        {0,4,8}, {2,4,6}
    };

    @FXML
    private void initialize() {
        EventBus.getDefault().register(this);
        sushiImage = loadIcon("sushi_roll.png");
        chopsticksImage = loadIcon("chopsticks.png");
        if (sushiImage != null && headerSushi != null) headerSushi.setImage(sushiImage);
        for (int i = 0; i < squares.length; i++) {
            final int index = i;
            Button button = new Button("");
            button.getStyleClass().add("square");
            button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            button.setPrefSize(78, 78);
            button.setMinSize(78, 78);
            button.setMaxSize(78, 78);
            button.setOnAction(event -> play(index));
            boardGrid.add(button, i % 3, i / 3);
            squares[i] = button;
        }
        showOffline("Connect two players to begin the sushi battle.");
    }

    @FXML
    private void toggleConnection() {
        if (client != null) {
            client.disconnect();
            client = null;
            lastView = null;
            showOffline("Left the table. You can join again.");
            return;
        }
        String host = hostField.getText().trim();
        String name = nameField.getText().trim();
        int port;
        try { port = Integer.parseInt(portField.getText().trim()); }
        catch (NumberFormatException e) { statusLabel.setText("Port must be a number."); return; }
        if (host.isEmpty() || name.isEmpty() || name.length() > 24 || port < 1024 || port > 65535) {
            statusLabel.setText("Enter a host, name (1–24 chars) and valid port.");
            return;
        }
        connectionButton.setDisable(true);
        statusLabel.setText("Connecting to " + host + ":" + port + "...");
        Thread worker = new Thread(() -> {
            ArenaClient network = new ArenaClient(host, port);
            try {
                network.openConnection();
                Platform.runLater(() -> {
                    if (shuttingDown) { network.disconnect(); return; }
                    client = network;
                    connectionButton.setText("Leave table");
                    if (connectionButton.getScene().getWindow() instanceof Stage) {
                        ((Stage)connectionButton.getScene().getWindow()).setTitle("Sushi Battle - " + name);
                    }
                    connectionButton.setDisable(false);
                    hostField.setDisable(true);
                    nameField.setDisable(true);
                    portField.setDisable(true);
                    if (lastView == null) statusLabel.setText("Connected. Joining the room...");
                });
                network.sendToServer(ArenaCommand.join(name));
            } catch (Exception ex) {
                network.disconnect();
                Platform.runLater(() -> {
                    if (!shuttingDown) showOffline("Cannot connect: " + ex.getMessage());
                });
            }
        }, "arena-connect");
        worker.setDaemon(true);
        worker.start();
    }

    private void play(int square) {
        if (lastView == null || !lastView.isMyTurn() || client == null) return;
        send(ArenaCommand.play(square));
    }

    @FXML
    private void requestNewRound() {
        if (lastView != null && lastView.isFinished() && !lastView.hasRequestedRematch())
            send(ArenaCommand.rematch());
    }

    private void send(ArenaCommand command) {
        ArenaClient network = client;
        if (network == null) return;
        try { network.sendToServer(command); }
        catch (IOException ex) { showOffline("Send failed: " + ex.getMessage()); network.disconnect(); client = null; }
    }

    @Subscribe
    public void onArenaSnapshot(ArenaSnapshot view) {
        Platform.runLater(() -> {
            if (shuttingDown) return;
            lastView = view;
            statusLabel.setText(view.getHeadline());
            symbolLabel.setText(view.getMyMark() == '-' ? "Your role: waiting" :
                "Your role: " + (view.getMyMark() == 'X' ? "CHOPSTICKS (X)" : "SUSHI ROLL (O)"));
            opponentLabel.setText("Opponent: " + view.getRivalName());
            roundLabel.setText(view.getRound() == 0 ? "Waiting room" : "Round " + view.getRound());
            String board = view.getSquares();
            for (int i = 0; i < squares.length; i++) {
                char mark = board.charAt(i);
                Button button = squares[i];
                setSquareMark(button, mark);
                button.getStyleClass().remove("winning-square");
                button.setDisable(!view.isMyTurn() || mark != '.');
            }
            if (view.isFinished()) highlightWinningLine(board);
            replayButton.setVisible(view.isFinished());
            replayButton.setManaged(view.isFinished());
            replayButton.setDisable(view.hasRequestedRematch());
            replayButton.setText(view.hasRequestedRematch() ? "Waiting for other player..." : "Another Bite!");
        });
    }

    @Subscribe
    public void onArenaNotice(ArenaNotice notice) {
        Platform.runLater(() -> {
            if (shuttingDown) return;
            if (notice.isRejected()) {
                ArenaClient network = client;
                client = null;
                if (network != null) network.disconnect();
                showOffline(notice.getMessage());
            } else statusLabel.setText(notice.getMessage());
        });
    }

    @Subscribe
    public void onConnectionLost(ConnectionLostEvent event) {
        Platform.runLater(() -> {
            if (shuttingDown) return;
            ArenaClient network = client;
            client = null;
            lastView = null;
            if (network != null) network.disconnect();
            showOffline(event.getMessage());
        });
    }

    private void showOffline(String message) {
        statusLabel.setText(message);
        connectionButton.setDisable(false);
        connectionButton.setText("Join table");
        if (connectionButton.getScene() != null && connectionButton.getScene().getWindow() instanceof Stage) {
            ((Stage)connectionButton.getScene().getWindow()).setTitle("Sushi Battle | OCSF + EventBus");
        }
        hostField.setDisable(false);
        portField.setDisable(false);
        nameField.setDisable(false);
        symbolLabel.setText("Your role: waiting");
        opponentLabel.setText("Opponent: —");
        roundLabel.setText("Not connected");
        replayButton.setVisible(false);
        replayButton.setManaged(false);
        for (Button square : squares) {
            square.setText("");
            square.setGraphic(null);
            square.setDisable(true);
            square.getStyleClass().removeAll("x-mark", "o-mark", "winning-square");
        }
    }

    private Image loadIcon(String filename) {
        java.net.URL url = ArenaController.class.getResource(filename);
        return url == null ? null : new Image(url.toExternalForm());
    }

    private void setSquareMark(Button button, char mark) {
        button.getStyleClass().removeAll("x-mark", "o-mark");
        button.setText("");
        button.setGraphic(null);
        Image image = mark == 'X' ? chopsticksImage : (mark == 'O' ? sushiImage : null);
        if (image != null && !image.isError()) {
            ImageView picture = new ImageView(image);
            picture.setFitWidth(61);
            picture.setFitHeight(61);
            picture.setPreserveRatio(true);
            button.setGraphic(picture);
        } else if (mark == 'X' || mark == 'O') {
            button.setText(Character.toString(mark)); // fallback when an image is unavailable
        }
        if (mark == 'X') button.getStyleClass().add("x-mark");
        if (mark == 'O') button.getStyleClass().add("o-mark");
    }

    private void highlightWinningLine(String board) {
        if (board == null || board.length() != 9) return;
        for (int[] line : LINES) {
            char mark = board.charAt(line[0]);
            if ((mark == 'X' || mark == 'O') && board.charAt(line[1]) == mark && board.charAt(line[2]) == mark) {
                for (int squareIndex : line) squares[squareIndex].getStyleClass().add("winning-square");
                return;
            }
        }
    }

    public void shutdown() {
        shuttingDown = true;
        EventBus.getDefault().unregister(this);
        ArenaClient network = client;
        client = null;
        if (network != null) network.disconnect();
    }
}
