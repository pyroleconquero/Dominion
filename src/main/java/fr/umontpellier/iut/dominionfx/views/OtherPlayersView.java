package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.DominionIHM;
import fr.umontpellier.iut.dominionfx.ICard;
import fr.umontpellier.iut.dominionfx.IPlayer;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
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
public class OtherPlayersView extends HBox {

    private ObjectProperty<? extends IPlayer> currentPlayer;


    public OtherPlayersView(){
        this.setSpacing(20);
        this.setAlignment(Pos.CENTER);
    }

    private void miseAJourDeLaVue(IPlayer currentPlayer){
        this.getChildren().clear();

        if(currentPlayer==null) return;

        for(IPlayer opponent : DominionIHM.getGame().getPlayers()){
            if(opponent!=currentPlayer) {
                VBox opponentBox = new VBox(5);
                opponentBox.setAlignment(javafx.geometry.Pos.CENTER);
                opponentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6); -fx-padding: 10; -fx-background-radius: 8; -fx-border-color: #5c4033; -fx-border-radius: 8; -fx-border-width: 2;");

                Label nomLabel = new Label(opponent.getName());
                nomLabel.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");

                // chevauchées avec -35
                HBox handCardsContainer = new HBox(-35);
                handCardsContainer.setAlignment(javafx.geometry.Pos.CENTER);

                for (ICard card : opponent.getHand()) {
                    Node cardNode = createCardNodeInOtherHand(card);
                    handCardsContainer.getChildren().add(cardNode);
                }

                HBox inPlayContainer = new HBox(-10);
                inPlayContainer.setAlignment(javafx.geometry.Pos.CENTER);

                for (ICard card : opponent.getInPlay()) {
                    CardView cardView = new CardView(card);
                    cardView.setCardWidth(55); // Taille normale pour bien voir l'effet actif

                    // Petite bordure pour souligner que l'effet est actif
                    cardView.setStyle("-fx-border-color: #ff8c00; -fx-border-width: 2; -fx-border-radius: 5;");
                    inPlayContainer.getChildren().add(cardView);
                }

                Label statsLabel = new Label("Deck: " + opponent.getDraw().size() + " / Déf: "+ opponent.getDiscard().size());
                statsLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #d4af37; -fx-font-family: 'Serif';");

                opponentBox.getChildren().addAll(nomLabel, handCardsContainer,inPlayContainer ,statsLabel);

                this.getChildren().add(opponentBox);


            }
        }
    }

    public Node createCardNodeInOtherHand(ICard card) {
        CardView cardView = new CardView(card);
        cardView.setCardWidth(55);
        return cardView;
    }





    public void bindCurrentPlayer(){
        currentPlayer = DominionIHM.getGame().currentPlayerProperty();

        currentPlayer.addListener((observable,oldPlayer,newPlayer) ->{
            miseAJourDeLaVue(newPlayer);
        });

        miseAJourDeLaVue(currentPlayer.get());
    }

}