package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.DominionIHM;
import fr.umontpellier.iut.dominionfx.ICard;
import fr.umontpellier.iut.dominionfx.IPlayer;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Cette classe présente les éléments des joueurs autres que le joueur courant,
 * en cachant ceux que le joueur courant n'a pas à connaitre.
 * On y définit les bindings sur le joueur courant, ainsi que le listener à exécuter lorsque ce joueur change
 */
public class OtherPlayersView extends VBox {

    private ObjectProperty<? extends IPlayer> currentPlayer;


    public OtherPlayersView(){
        this.setSpacing(15);
        this.setMaxWidth(400);
    }

    private void miseAJourDeLaVue(IPlayer currentPlayer){
        this.getChildren().clear();

        if(currentPlayer==null) return;
        for(IPlayer opponent : DominionIHM.getGame().getPlayers()){
            if(opponent!=currentPlayer) {
                VBox vbox = new VBox(5);
                HBox box = new HBox();
                Label nomLabel = new Label(opponent.getName());
                box.setSpacing(10);
                Label label = new Label("Deck : " + opponent.getDraw().size() + " / Défausse : "+ opponent.getDiscard().size());


                HBox handCardsContainer = new HBox(5);

                for (ICard card : opponent.getHand()) {
                    Node cardNode = createCardNodeInOtherHand(card);
                    handCardsContainer.getChildren().add(cardNode);
                }

                label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #d4af37; -fx-font-family: 'Serif';");
                nomLabel.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-min-width: -Infinity;");
                box.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6); -fx-padding: 10; -fx-background-radius: 8; -fx-border-color: #5c4033; -fx-border-radius: 8; -fx-border-width: 2;");

                vbox.getChildren().addAll( handCardsContainer, label);
                box.getChildren().addAll(nomLabel,vbox);
                this.getChildren().add(box);


            }
        }
    }

    public Node createCardNodeInOtherHand(ICard card) {
        String imagePath = "/images/cards/" + card.getName().replace(" ", "") + ".jpg";
        ImageView cardImage = new ImageView(imagePath);

        cardImage.setFitWidth(55);
        cardImage.setPreserveRatio(true);
        cardImage.setUserData(card);
        return cardImage;
    }





    public void bindCurrentPlayer(){
        currentPlayer = DominionIHM.getGame().currentPlayerProperty();

        currentPlayer.addListener((observable,oldPlayer,newPlayer) ->{
            miseAJourDeLaVue(newPlayer);
        });

        miseAJourDeLaVue(currentPlayer.get());
    }

}