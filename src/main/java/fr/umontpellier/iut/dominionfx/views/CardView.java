package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.ICard;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import fr.umontpellier.iut.dominionfx.ICard;
import javafx.scene.image.ImageView;

/**
 * Cette classe représente la vue d'une carte.
 */
public class CardView extends StackPane {
    private ICard card;
    private ImageView imageView;

    public CardView(ICard card){
        this.card=card;
        this.setUserData(card);

        String imageName = card.getName().replace(" ", "") + ".jpg";
        String imagePath = "/images/cards/" + imageName;

        this.imageView = new ImageView(imagePath);
        this.imageView.setPreserveRatio(true);
        this.imageView.setFitWidth(130);

        this.getChildren().add(imageView);
    }

    public void setCardWidth(double width) {
        this.imageView.setFitWidth(width);
    }

    public ICard getCard() {
        return card;
    }

    public ImageView getImageView() {
        return imageView;
    }

}