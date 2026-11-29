package model;

/**
 * Relic — cursed artefact. Collecting all 3 unlocks the Sealed Chamber.
 * When picked up, the MySQL TRIGGER after_relic_collected fires automatically
 * via InventoryDAO.addItem() — no extra Java code needed for that check.

 * Items of this type in the game:
 *   - Jade Serpent Relic   (score +100, cursed)
 *   - Bone Mask Relic      (score +100, cursed)
 *   - Crystal Skull Relic  (score +100, cursed)
 */
public class Relic extends Item
{

    private boolean cursed;   // cursed relics drain 10 energy on pickup

    public Relic(int itemId, String itemName, String description, int scoreBonus, String iconFile, int foundInRoom, boolean cursed)
    {
        super(itemId, itemName, "RELIC", description, scoreBonus, iconFile, foundInRoom);
        this.cursed = cursed;
    }

    //Collecting a relic adds score and optionally drains energy.The DB trigger updates relics_found and game_complete automatically.
    //Override methods
    @Override
    public String use(Player player)
    {
        player.addScore(getEffectValue());
        if (cursed)
        {
            player.drainEnergy(10);
            return "You hold the " + getItemName() + ".\n" + "Its curse drains 10 energy. Score +" + getEffectValue() + ".";
        }
        return "You collected the " + getItemName() + ". Score +" + getEffectValue() + ".";
    }

    @Override
    public String getDisplayLabel()
    {
        return getItemName() + (cursed ? " [CURSED RELIC]" : " [RELIC]");
    }

    //Getter
    public boolean isCursed()
    {
        return cursed;
    }

    @Override
    public String toString()
    {
        return super.toString() + (cursed ? " [CURSED]" : "");
    }
}