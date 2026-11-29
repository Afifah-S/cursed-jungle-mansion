package interfaces;

import model.Player;

public interface Interactable
{
    String interact(Player player);
    String getInteractLabel();
}