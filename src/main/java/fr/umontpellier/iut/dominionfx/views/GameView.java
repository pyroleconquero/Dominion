package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.DominionIHM;
import fr.umontpellier.iut.dominionfx.ICard;
import fr.umontpellier.iut.dominionfx.IGame;
import fr.umontpellier.iut.dominionfx.IPlayer;
import fr.umontpellier.iut.dominionfx.mechanics.Player;
import fr.umontpellier.iut.dominionfx.mechanics.SupplyPile;
import fr.umontpellier.iut.dominionfx.mechanics.cards.Card;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Cette classe correspond à la fenêtre principale de l'application.
 * Elle est initialisée avec une référence sur la partie en cours (Game).
 * On y définit les bindings sur les éléments internes qui peuvent changer
 * ainsi que les listeners à exécuter lorsque ces éléments changent.
 */


public class GameView extends VBox {

    private IGame game;
    ObjectProperty<? extends IPlayer> currentPlayer;
    @FXML
    private Label instructions;
    @FXML
    private Button skip;
    @FXML
    private CurrentPlayerView currentPlayerPane;
    @FXML
    private FlowPane supplyPile;
    @FXML
    private OtherPlayersView otherPlayersView;
    @FXML
    private HBox yesNoBox;
    @FXML
    private Button yesButton;
    @FXML
    private Button noButton;
    @FXML
    private HBox temporaryCardsBox;



    public GameView(IGame game) {
        this.game = game;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("fxml/main.fxml"));
            loader.setRoot(this);
            loader.setController(this);
            loader.load();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public FlowPane getSupplyPile() {
        return supplyPile;
    }

    public IGame getCurrentGame() {
        return DominionIHM.getGame();
    }

    public void createBindings() {
        game.gameOverProperty().addListener((observable, gameWasInProgress, gameIsFinished) -> {
            if (gameIsFinished) {
                afficherEcranFin();
            }
        });

        instructions.textProperty().bind(game.instructionProperty());
        instructions.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); " +
                "-fx-text-fill: #ffd700; " +
                "-fx-font-size: 20px; " +
                "-fx-font-family: 'Serif'; " +
                "-fx-font-style: italic; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 10 30; " +
                "-fx-background-radius: 20; " +
                "-fx-border-color: #b8860b; " +
                "-fx-border-radius: 20; " +
                "-fx-border-width: 2;");
        currentPlayerPane.bindCurrentPlayer();
        otherPlayersView.bindCurrentPlayer();
        skip.setOnMouseClicked(defaultSkipHandler);
        // animation bouton(copié collé de la page d'inscription)
        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), skip);
        zoomIn.setToX(1.1);
        zoomIn.setToY(1.1);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), skip);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        skip.setOnMouseEntered(event -> {
            zoomOut.stop();
            zoomIn.playFromStart();
        });

        skip.setOnMouseExited(event -> {
            zoomIn.stop();
            zoomOut.playFromStart();
        });

        yesButton.setOnMouseClicked(event -> {
            Player p = (Player) game.currentPlayerProperty().get();
            p.answer("Yes");
        });

        noButton.setOnMouseClicked(event -> {
            Player p = (Player) game.currentPlayerProperty().get();
            p.answer("No");
        });

        game.currentPlayerProperty().addListener((observable, oldPlayer, newPlayer) -> {
            if (oldPlayer != null) {
                yesNoBox.visibleProperty().unbind();
                yesNoBox.managedProperty().unbind();
            }
            if (newPlayer != null) {
                Player p = (Player) newPlayer;

                yesNoBox.visibleProperty().bind(p.waitForYesOrNoProperty());
                // Le managedProperty permet de retirer complètement l'espace de la boîte quand elle est cachée
                yesNoBox.managedProperty().bind(p.waitForYesOrNoProperty());
            }
        });

        // Initialisation pour le premier joueur
        Player initialPlayer = (Player) game.currentPlayerProperty().get();
        if (initialPlayer != null) {
            yesNoBox.visibleProperty().bind(initialPlayer.waitForYesOrNoProperty());
            yesNoBox.managedProperty().bind(initialPlayer.waitForYesOrNoProperty());
        }

        game.temporaryCardsProperty().addListener((ListChangeListener<? super ICard>) change -> {
            while (change.next()) {
                // Si des cartes sont ajoutées à la zone temporaire
                if (change.wasAdded()) {
                    for (ICard card : change.getAddedSubList()) {
                        CardView cardView = new CardView(card);
                        cardView.setCardWidth(85);
                        cardView.setUserData(card);
                        cardView.setStyle("-fx-cursor: hand;");

                        cardView.setOnMouseEntered(e -> { zoomOut.stop(); zoomIn.playFromStart(); });
                        cardView.setOnMouseExited(e -> { zoomIn.stop(); zoomOut.playFromStart(); });

                        cardView.setOnMouseClicked(event -> {
                            game.temporaryCardWasChosen(card.getName());
                        });

                        temporaryCardsBox.getChildren().add(cardView);
                    }
                }
                // Si des cartes sont retirées  (cliqué dessus)
                if (change.wasRemoved()) {
                    for (ICard card : change.getRemoved()) {
                        temporaryCardsBox.getChildren().removeIf(node -> node.getUserData() == card);
                    }
                }
            }
        });

        CreateSupplyPile();

    }


    private EventHandler<? super MouseEvent> defaultSkipHandler =
            (mouseEvent -> game.skipWasChosen());

    public void CreateSupplyPile(){

        for (SupplyPile pile : game.getSupplyPiles()) {
            if (!pile.isEmpty()) {
                Card cardOnTop = pile.getLast();
                supplyPile.getChildren().add(createNodeInSupplyPile(cardOnTop));
            }
            else return;
        }
    }

    public Node createNodeInSupplyPile(ICard card) {

        CardView cardImage = new CardView(card);

        if (Objects.equals(card.getName(), "Copper") || Objects.equals(card.getName(), "Silver") || Objects.equals(card.getName(), "Gold")
                || Objects.equals(card.getName(), "Estate") || Objects.equals(card.getName(), "Province") || Objects.equals(card.getName(), "Curse")
                || Objects.equals(card.getName(), "Duchy"))
        {
            cardImage.setCardWidth(90);

        }
        else
            cardImage.setCardWidth(130);

        SupplyPile pile = game.getSupplyPiles().stream()
                .filter(p -> p.getName().equals(card.getName()))
                .findFirst()
                .orElse(null);

        if (pile != null) {
            // JETON EMBARGO
            Label embargoToken = new Label();
            embargoToken.setStyle("-fx-background-color: #8b0000; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-padding: 5 10; -fx-border-color: gold; -fx-border-radius: 15; -fx-border-width: 2;");

            embargoToken.textProperty().bind(pile.nbEmbargoTokensProperty().asString());

            // On cache le jeton s'il y en a 0
            embargoToken.visibleProperty().bind(pile.nbEmbargoTokensProperty().greaterThan(0));

            embargoToken.setTranslateX(-40);
            embargoToken.setTranslateY(-70);

            // NB SUPPLY PILE
            Label countLabel = new Label();
            countLabel.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10px; -fx-padding: 3 8; -fx-background-radius: 5; -fx-border-color: white; -fx-border-radius: 5; -fx-border-width: 1;");

            countLabel.textProperty().bind(pile.sizeProperty().asString());
            if (Objects.equals(card.getName(), "Copper") || Objects.equals(card.getName(), "Silver") || Objects.equals(card.getName(), "Gold")
                    || Objects.equals(card.getName(), "Estate") || Objects.equals(card.getName(), "Province") || Objects.equals(card.getName(), "Curse")
                    || Objects.equals(card.getName(), "Duchy"))
            {
                countLabel.setTranslateX(30);
                countLabel.setTranslateY(60);
            }
            else {
                countLabel.setTranslateX(45);
                countLabel.setTranslateY(85);
            }


            cardImage.getChildren().addAll(embargoToken, countLabel);
        }

        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), cardImage);
        zoomIn.setToX(1.5);
        zoomIn.setToY(1.5);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), cardImage);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        cardImage.setOnMouseEntered(event -> {
            cardImage.setViewOrder(-1);
            zoomOut.stop();
            zoomIn.playFromStart();
        });

        cardImage.setOnMouseExited(event -> {
            cardImage.setViewOrder(0);
            zoomIn.stop();
            zoomOut.playFromStart();
        });

        cardImage.setOnMouseClicked(event -> {
            this.getCurrentGame().supplyCardWasChosen(card.getName());
        });

        cardImage.setStyle("-fx-cursor: hand;");

        return cardImage;
    }

    private void afficherEcranFin() {

        this.getChildren().clear();
        this.setStyle("-fx-background-color: #1a1a1a; -fx-alignment: CENTER; -fx-spacing: 30; -fx-padding: 50;");


        Label titreFin = new Label("La partie est terminée !");
        titreFin.setStyle("-fx-font-size: 36px; -fx-font-family: 'Serif'; -fx-text-fill: #ffd700; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, black, 10, 0.8, 1, 1);");


        IPlayer gagnant = null;
        int maxPoints = Integer.MIN_VALUE;

        VBox classementBox = new VBox(15);
        classementBox.setStyle("-fx-alignment: CENTER; -fx-background-color: rgba(255, 255, 255, 0.05); -fx-padding: 30; -fx-background-radius: 15; -fx-border-color: #b8860b; -fx-border-width: 2; -fx-border-radius: 15;");

        Label sousTitre = new Label("Classement final :");
        sousTitre.setStyle("-fx-font-size: 20px; -fx-text-fill: #e0e0e0; -fx-font-style: italic; -fx-margin-bottom: 10;");
        classementBox.getChildren().add(sousTitre);

        for (IPlayer player : game.getPlayers()) {
            int score = player.getVictoryPoints();

            Label ligneJoueur = new Label(player.getName() + " : " + score + " points");
            ligneJoueur.setStyle("-fx-font-size: 18px; -fx-text-fill: #ffffff;");
            classementBox.getChildren().add(ligneJoueur);

            if (score > maxPoints) {
                maxPoints = score;
                gagnant = player;
            }
        }


        Label annonceGagnant = new Label();
        if (gagnant != null) {
            annonceGagnant.setText("🏆 Victoire de " + gagnant.getName() + " (" + maxPoints + " points) 🏆");
            annonceGagnant.setStyle("-fx-font-size: 26px; -fx-font-family: 'Serif'; -fx-text-fill: #ffd700; -fx-font-weight: bold;");
        }


        Button boutonQuitter = new Button("Quitter le jeu");
        boutonQuitter.setStyle("-fx-background-color: #8b0000; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        boutonQuitter.setOnAction(e -> javafx.application.Platform.exit());


        this.getChildren().addAll(titreFin, annonceGagnant, classementBox, boutonQuitter);
    }

    @FXML
    private void initialize() {
        createBindings();
    }





}