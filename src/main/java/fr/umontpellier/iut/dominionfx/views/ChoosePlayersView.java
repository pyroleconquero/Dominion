package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.mechanics.Game;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.util.Duration;

/**
 * Cette classe correspond à une nouvelle fenêtre permettant de choisir les noms des joueurs de la partie.
 * Lorsque l'utilisateur a fini de saisir les noms de joueurs, il demandera à démarrer la partie.
 */
public class ChoosePlayersView extends Stage implements Initializable {

    private final ObservableList<String> playersNames;

    @FXML private TextField player1Field;
    @FXML private TextField player2Field;
    @FXML private TextField player3Field;
    @FXML private TextField player4Field;
    @FXML private ComboBox<Integer> nbPlayersCombo;
    @FXML private Button jouerButton;

    public ChoosePlayersView() {

        playersNames = FXCollections.observableArrayList();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("fxml/choosePlayersView.fxml"));
            loader.setController(this);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1280, 720);
            this.setScene(scene);
            this.setTitle("Dominion Seaside - Inscription");
            this.setResizable(false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ObservableList<String> playersNamesProperty() {
        return playersNames;
    }

    public String[] getPlayersNames() {
        return playersNames.toArray(new String[0]);
    }

    /**
     * Définit l'action à exécuter lorsque la liste des participants est correctement initialisée
     */
    public void setPlayersNamesDefinedListener(ListChangeListener<String> whenPlayersNamesAreDefined) {
        playersNames.addListener(whenPlayersNamesAreDefined);
    }

    /**
     * Vérifie que tous les noms des participants sont renseignés
     * et affecte la liste définitive des participants
     */
    @FXML
    protected void setPlayersNamesList() {
        ArrayList<String> tempNamesList = new ArrayList<>();
        for (int i = 1; i <= getNumberOfPlayers(); i++) {
            String name = getPlayerByIndex(i);
            if (name == null || name.isEmpty()) {
                tempNamesList.clear();
                break;
            } else
                tempNamesList.add(name);
        }
        if (!tempNamesList.isEmpty()) {
            hide();
            playersNames.clear();
            playersNames.addAll(tempNamesList);
        }
    }

    /**
     * Retourne le nombre de participants à la partie que l'utilisateur a renseigné
     */
    protected int getNumberOfPlayers() {
        if (nbPlayersCombo.getValue() == null) {
            return 2;
        }
        return nbPlayersCombo.getValue();
    }

    /**
     * Retourne le nom que l'utilisateur a renseigné pour le ième participant à la partie
     *
     * @param playerNumber : le numéro du participant
     */
    protected String getPlayerByIndex(int playerNumber) {
        switch (playerNumber) {
            case 1: return player1Field.getText().trim();
            case 2: return player2Field.getText().trim();
            case 3: return player3Field.getText().trim();
            case 4: return player4Field.getText().trim();
            default: return null;
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        player1Field.setVisible(false);
        player2Field.setVisible(false);
        player3Field.setVisible(false);
        player4Field.setVisible(false);
        nbPlayersCombo.getItems().addAll(2,3,4);
        nbPlayersCombo.valueProperty().addListener(((observable, oldValue, newValue) ->{
                if (newValue==2){
                    player1Field.setVisible(true);
                    player1Field.setManaged(true);
                    player2Field.setVisible(true);
                    player2Field.setManaged(true);
                    player3Field.setVisible(false);
                    player4Field.setVisible(false);
                }
                if(newValue>=3){
                    player3Field.setVisible(true);
                    player3Field.setManaged(true);
                    player4Field.setVisible(false);
                }
                if (newValue>=4) {
                    player4Field.setVisible(true);
                    player4Field.setManaged(true);
                }

        }));

        DropShadow fond = new DropShadow();
        fond.setColor(Color.LIGHTBLUE);
        fond.setRadius(20);
        fond.setSpread(0.4);

        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), jouerButton);
        zoomIn.setToX(1.1);
        zoomIn.setToY(1.1);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), jouerButton);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        jouerButton.setOnMouseEntered(event -> {
            jouerButton.setEffect(fond);
            zoomOut.stop();
            zoomIn.play();
        });
        jouerButton.setOnMouseExited(event -> {
            jouerButton.setEffect(null);
            zoomIn.stop();
            zoomOut.play();
        });
    }
}