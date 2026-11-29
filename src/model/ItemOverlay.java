package model;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Represents an item as a visual overlay on the room background.
 * Each ItemOverlay wraps an Item with:
 *   - its pixel position on the 800x450 canvas (x, y)
 *   - its display size (width, height)
 *   - its loaded PNG image
 *   - a visibility flag (false once picked up)
 * When a player clicks on the item image in the room,
 * RoomPanel detects the click using the item's Rectangle bounds,
 * calls GameEngine.takeItem(), and sets visible = false
 * so the item no longer renders on screen.
 */
public class ItemOverlay
{
    //The actual item data
    private final Item item;

    // Position on the 800x450 room canvas
    // These coordinates are in the ROOM IMAGE space (800x450).
    // RoomPanel scales them to the actual panel size at paint time.
    private final int roomX; // left edge of item image
    private final int roomY; // top edge of item image
    private final int roomW; // width of item image
    private final int roomH; // height of item image

    // Runtime state
    private BufferedImage image; // loaded PNG from assets/icons/
    private boolean visible; // false once player picks it up
    private boolean hovered; // true when mouse is over item

    public ItemOverlay(Item item, int roomX, int roomY, int roomW, int roomH)
    {
        this.item    = item;
        this.roomX   = roomX;
        this.roomY   = roomY;
        this.roomW   = roomW;
        this.roomH   = roomH;
        this.visible = true;
        this.hovered = false;
    }

    public Rectangle getScaledBounds(int panelW, int panelH)
    {
        double scaleX = (double) panelW / 800.0;
        double scaleY = (double) panelH / 450.0;
        return new Rectangle(
                (int) (roomX * scaleX),
                (int) (roomY * scaleY),
                (int) (roomW * scaleX),
                (int) (roomH * scaleY)
        );
    }

    public Rectangle getDrawRect(int panelW, int panelH)
    {
        return getScaledBounds(panelW, panelH);
    }

    //Getters / setters
    public Item getItem()
    { return item;    }
    public int getRoomX()
    { return roomX;   }
    public int getRoomY()
    {
        return roomY;
    }
    public int getRoomW()
    {
        return roomW;
    }
    public int getRoomH()
    {
        return roomH;
    }
    public BufferedImage getImage()
    {
        return image;
    }
    public boolean isVisible()
    {
        return visible;
    }
    public boolean isHovered()
    {
        return hovered;
    }

    public void setImage(BufferedImage img)
    {
        this.image   = img;
    }
    public void setVisible(boolean v)
    {
        this.visible = v;
    }
    public void setHovered(boolean h)
    {
        this.hovered = h;
    }
    public void pickup()
    {
        this.visible = false;
    }

    @Override
    public String toString()
    {
        return "ItemOverlay{" + item.getItemName() +
                " @(" + roomX + "," + roomY + ")" +
                (visible ? "" : " [PICKED UP]") + "}";
    }
}