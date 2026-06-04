package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.DominionIHM;
import fr.umontpellier.iut.dominionfx.ICard;
import fr.umontpellier.iut.dominionfx.IPlayer;
import fr.umontpellier.iut.dominionfx.mechanics.cards.Card;
import javafx.animation.ScaleTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import javax.swing.tree.DefaultTreeModel;
import java.io.IOException;


/**
 * Cette classe présente les éléments appartenant au joueur courant.
 * On y définit les bindings sur le joueur courant, ainsi que le listener à exécuter lorsque ce joueur change
 */
public class CurrentPlayerView extends VBox {

    private ObjectProperty<? extends IPlayer> currentPlayer;
    @FXML
    private Label PlayerName;
    @FXML
    private HBox handPane;
    @FXML
    private HBox inPlayPane;

    @FXML
    private Label actionsLabel;
    @FXML
    private Label buysLabel;
    @FXML
    private Label moneyLabel;

    public Label getPlayerName() {
        return PlayerName;
    }

    public HBox getHandPane() {
        return handPane;
    }
    private IPlayer currentPlayer() {
        return DominionIHM.getGame().currentPlayerProperty().get();
    }

    public CurrentPlayerView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("fxml/currentPlayerView.fxml"));
            loader.setRoot(this);
            loader.setController(this);
            loader.load();
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    private final ListChangeListener<? super ICard> handListener  = change -> {
        while (change.next()) {
            if (change.wasAdded()) {
                for (ICard card : change.getAddedSubList()) {
                    handPane.getChildren().add(createCardNodeInHand(card));

                }
            }
            if (change.wasRemoved()) {
                for (ICard card : change.getRemoved()) {
                    handPane.getChildren().removeIf(node -> node.getUserData() == card);
                }
            }
        }
        updateHandSpacing();
    };

    private final ListChangeListener<? super ICard> inPlayListener = change -> {
        while (change.next()) {
            if (change.wasAdded()) {
                for (ICard card : change.getAddedSubList()) {
                    inPlayPane.getChildren().add(createNodeInPlay(card));
                }
            }
            if (change.wasRemoved()) {
                for (ICard card : change.getRemoved()) {
                    inPlayPane.getChildren().removeIf(node -> node.getUserData() == card);
                }
            }
        }
    };

    private final ChangeListener<IPlayer> currentPlayerChangeListener = ((observable, oldPlayer, newPlayer) -> {
        if (oldPlayer != null) {
            oldPlayer.getHand().removeListener(handListener);
            oldPlayer.getInPlay().removeListener(inPlayListener);
            actionsLabel.textProperty().unbind();
            buysLabel.textProperty().unbind();
            moneyLabel.textProperty().unbind();
        }

        if (newPlayer != null) {
            PlayerName.setText(newPlayer.getName());

            actionsLabel.textProperty().bind(newPlayer.numberOfActionsProperty().asString("Actions : %d"));
            buysLabel.textProperty().bind(newPlayer.numberOfBuysProperty().asString("Achats : %d"));
            moneyLabel.textProperty().bind(newPlayer.moneyProperty().asString("Argent : %d"));

            refreshHand();
            refreshPlay();

            currentPlayer().getHand().addListener(handListener);
            currentPlayer().getInPlay().addListener(inPlayListener);
        }
    });

    public Node createCardNodeInHand(ICard card) {

        CardView cardImage = new CardView(card);
        cardImage.setCardWidth(130);

        //correction avec la meme animation que la page d'inscription
        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), cardImage);
        zoomIn.setToX(1.2);
        zoomIn.setToY(1.2);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), cardImage);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        cardImage.setOnMouseEntered(event -> {
            zoomOut.stop();
            zoomIn.playFromStart();
        });

        cardImage.setOnMouseExited(event -> {
            zoomIn.stop();
            zoomOut.playFromStart();
        });

        cardImage.setOnMouseClicked((event) -> {
            if(currentPlayer != null){
                this.currentPlayer().cardInHandWasChosen(card.getName());
            }
        });
        cardImage.setUserData(card);
        return cardImage;
    };




    public Node createNodeInPlay(ICard card){
        CardView cardView = new CardView(card);
        cardView.setCardWidth(90);
        return cardView;
    }

    public void bindCurrentPlayer() {
        currentPlayer = DominionIHM.getGame().currentPlayerProperty();
        currentPlayer.addListener(currentPlayerChangeListener);
    }

    private void refreshPlay(){
        inPlayPane.getChildren().clear();
        if (currentPlayer == null) return;
        for (ICard c : this.currentPlayer().getInPlay()) {
            inPlayPane.getChildren().add(createNodeInPlay(c));
        }
    }

    private void updateHandSpacing() {
        if (currentPlayer() != null) {
            int nbCards = currentPlayer().getHand().size();
            if (nbCards > 8) {
                handPane.setSpacing(-60);
            } else if (nbCards > 5) {
                handPane.setSpacing(-35);
            } else {
                handPane.setSpacing(5);
            }
        }
    }

    private void refreshHand() {
        handPane.getChildren().clear();
        if (currentPlayer == null) return;
        for (ICard c : this.currentPlayer().getHand()) {
            handPane.getChildren().add(createCardNodeInHand(c));
        }
        updateHandSpacing();
    }
    @FXML
    private void initialize() {

    }

}
