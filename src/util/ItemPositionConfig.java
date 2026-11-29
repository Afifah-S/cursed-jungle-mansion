package util;

import model.ItemOverlay;
import model.Item;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central configuration for item overlay positions on each room background.

 * Coordinates are in the ROOM IMAGE reference space (800 x 450 pixels).
 * RoomPanel scales them automatically to the actual panel size at runtime.
 * This means if you change the panel size, positions stay correct.

 * HOW TO ADJUST POSITIONS:
 *   Each item entry is: new int[]{x, y, width, height}
 *   x, y  = top-left corner of the item image on the 800x450 room
 *   width  = display width of the item icon on the room
 *   height = display height of the item icon on the room

 *   Rule of thumb for sizes:
 *     Small items (knife, key, herb): 50 x 50
 *     Medium items (flask, antidote): 55 x 55
 *     Large items (relics, machete):  65 x 65
 *     Journal / readable items:       60 x 50
 */
public class ItemPositionConfig
{
    /**
     * Returns a map of roomId → list of {itemId, x, y, w, h}
     * defining where each item appears on that room's background.

     * Room IDs match the rooms table in MySQL:
     *   1 = The Foyer          (no items)
     *   2 = The Kitchen        → knife
     *   3 = The Greenhouse     → healing herb, jade relic
     *   4 = The Trophy Room    → machete, flask, journal
     *   5 = The Flooded Library→ antidote, crystal skull relic
     *   6 = The Ballroom       → master key
     *   7 = The Observatory    → telescope lens
     *   8 = The Spirit Gallery → bone mask relic
     *   9 = The Sealed Chamber (no items — exit room)

     * Item IDs match the items table in MySQL (from seed_data.sql):
     *   1 = Rusted Kitchen Knife
     *   2 = Hunter's Machete
     *   3 = Telescope Lens
     *   4 = Healing Herb
     *   5 = Hunter's Flask
     *   6 = Waterlogged Antidote
     *   7 = Jade Serpent Relic
     *   8 = Bone Mask Relic
     *   9 = Crystal Skull Relic
     *  10 = Mansion Master Key
     *  11 = Hunter's Journal
     */
    public static Map<Integer, List<int[]>> getRoomItemPositions()
    {
        Map<Integer, List<int[]>> config = new HashMap<>();

        // Room 2: The Kitchen
        // Rusted kitchen knife on the wooden counter, slightly left of center
        // Background: dark kitchen with counter at ~60% height
        List<int[]> kitchen = new ArrayList<>();
        kitchen.add(new int[]{
                1, // itemId = Rusted Kitchen Knife
                360, // x: center-left on counter
                310, // y: sitting on the counter surface
                50, 55 // w, h: knife icon size
        });
        config.put(2, kitchen);

        // Room 3: The Greenhouse
        // Healing herb: glowing plant area bottom-center
        // Jade Relic: hidden among the luminous plants, slightly right
        List<int[]> greenhouse = new ArrayList<>();
        greenhouse.add(new int[]{
                4, // itemId = Healing Herb
                280, // x: left of center, among the ground plants
                360, // y: near the ground level
                55, 55 // w, h
        });
        greenhouse.add(new int[]{
                7, // itemId = Jade Serpent Relic
                460, // x: right of center, inside glowing plant
                340, // y: slightly above ground
                65, 65 // w, h: relic is larger
        });
        config.put(3, greenhouse);

        // Room 4: The Trophy Room
        // Machete: on the weapon rack left side wall
        // Flask: on the stone pedestal center
        // Journal: open on the pedestal, slightly to the right of flask
        List<int[]> trophy = new ArrayList<>();
        trophy.add(new int[]{
                2, // itemId = Hunter's Machete
                95, // x: left weapon rack area
                230, // y: mid-height on the rack
                55, 65 // w, h
        });
        trophy.add(new int[]{
                5, // itemId = Hunter's Flask
                355, // x: on the pedestal, left side
                295, // y: on top of the pedestal
                50, 60 // w, h
        });
        trophy.add(new int[]{
                11, // itemId = Hunter's Journal
                420, // x: on the pedestal, right side
                300, // y: on top of the pedestal
                60, 50 // w, h
        });
        config.put(4, trophy);

        // Room 5: The Flooded Library
        // Antidote: floating near the water surface, left side
        // Crystal Skull Relic: glowing faintly deep underwater center
        List<int[]> library = new ArrayList<>();
        library.add(new int[]{
                6, // itemId = Waterlogged Antidote
                180, // x: left side, near the waterline
                285, // y: just at the water surface
                50, 55 // w, h
        });
        library.add(new int[]{
                9, // itemId = Crystal Skull Relic
                370, // x: center of the flooded floor
                350, // y: deeper underwater (lower = deeper)
                65, 65 // w, h: relic is larger
        });
        config.put(5, library);

        // Room 6: The Vine-Covered Ballroom
        // Master Key: on the ballroom floor, partially hidden under vines
        List<int[]> ballroom = new ArrayList<>();
        ballroom.add(new int[]{
                10,// itemId = Mansion Master Key
                390,// x: center of the ballroom floor
                370,// y: near the ground, among the roots
                50, 50// w, h
        });
        config.put(6, ballroom);

        // Room 7: The Overgrown Observatory
        // Telescope Lens: on the telescope mount, right side
        List<int[]> observatory = new ArrayList<>();
        observatory.add(new int[]{
                3, // itemId = Telescope Lens
                620, // x: on the telescope body (right side of image)
                220, // y: at the eyepiece end of the telescope
                55, 55 // w, h
        });
        config.put(7, observatory);

        // Room 8: The Spirit Gallery
        // Bone Mask Relic: behind the center portrait, red glow visible
        List<int[]> gallery = new ArrayList<>();
        gallery.add(new int[]{
                8, // itemId = Bone Mask Relic
                370, // x: center of the room, behind large portrait
                200, // y: at portrait mid-height
                65, 65 // w, h: relic is larger
        });
        config.put(8, gallery);
        return config;
    }
}