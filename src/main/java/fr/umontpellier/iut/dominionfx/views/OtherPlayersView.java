package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.DominionIHM;
import fr.umontpellier.iut.dominionfx.IPlayer;
import javafx.beans.property.ObjectProperty;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import javafx.scene.control.Label;

/**
 * Cette classe présente les éléments des joueurs autres que le joueur courant,
 * en cachant ceux que le joueur courant n'a pas à connaitre.
 * On y définit les bindings sur le joueur courant, ainsi que le listener à exécuter lorsque ce joueur change
 */
public class OtherPlayersView extends VBox {

    private ObjectProperty<? extends IPlayer> currentPlayer;

    public OtherPlayersView(){
        this.setSpacing(15);
        this.setMaxWidth(200);
    }

    private void miseAJourDeLaVue(IPlayer currentPlayer){
        this.getChildren().clear();
        if(currentPlayer==null) return;
        for(IPlayer opponent : DominionIHM.getGame().getPlayers()){
            if(opponent!=currentPlayer) {

                VBox box = new VBox(5);
                Label nomLabel = new Label(opponent.getName());
                Label handLabel = new Label();
                Label drawLabel = new Label();
                Label discardLabel = new Label();
                box.getChildren().addAll(nomLabel, handLabel, drawLabel, discardLabel);


                this.getChildren().add(box);

            }
        }
    }

    public void bindCurrentPlayer(){
        currentPlayer = DominionIHM.getGame().currentPlayerProperty();

        currentPlayer.addListener((observable,oldPlayer,newPlayer) ->{
            miseAJourDeLaVue(newPlayer);
        });

        miseAJourDeLaVue(currentPlayer.get());
    }

}