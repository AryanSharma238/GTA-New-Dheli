import java.util.ArrayList;

public class TileMap {
    // Each character is a tile. Dots are empty, and matching letters make one solid block.
    // The edge arrays keep the original platform sizes, including the narrow ledges.

    public static void loadLava(ArrayList<Block> blocks) {
        int[] x = {0, 400, 500, 670, 780, 960, 1050, 1250, 1350, 1550, 1650, 1920, 2030, 2210, 2320, 2500, 2600, 2800, 2900, 3150, 3250, 3650};
        int[] y = {380, 410, 420, 425, 445, 450, 460, 465, 470, 480, 485, 490, 510, 520, 530, 640};
        char[][] tiles = {
            "..............H......".toCharArray(),
            "....C.........H......".toCharArray(),
            "....C.............J..".toCharArray(),
            "....C...E.........J..".toCharArray(),
            "....C...E...G.....J..".toCharArray(),
            "........E...G.....J..".toCharArray(),
            "........E...G........".toCharArray(),
            "............G........".toCharArray(),
            "............G...I....".toCharArray(),
            "..B.........G...I....".toCharArray(),
            "..B.............I....".toCharArray(),
            "..B...D.........I....".toCharArray(),
            "..B...D..............".toCharArray(),
            "A.....D...F.........K".toCharArray(),
            "A.........F.........K".toCharArray()
        };
        addBlocks(blocks, tiles, x, y);
    }

    public static void loadStreets(ArrayList<Block> blocks) {
        int[] x = {0, 410, 580, 650, 830, 1000, 1120, 1140, 1330, 1420, 1600, 1750, 1920, 2020, 2140, 2260, 2440, 2510, 2720, 2860, 3040, 3160, 3350, 3540, 3660, 3840, 4400};
        int[] y = {310, 334, 390, 400, 420, 450, 460, 470, 480, 490, 495, 550, 640};
        char[][] tiles = {
            ".........H................".toCharArray(),
            "..........................".toCharArray(),
            ".................K........".toCharArray(),
            ".................K......N.".toCharArray(),
            "...F.............K......N.".toCharArray(),
            "...F.......I.....K......N.".toCharArray(),
            "...F...G...I.....K.L....N.".toCharArray(),
            "...F...G...I.....K.L..M.N.".toCharArray(),
            "...F...G...I...J.K.L..M.N.".toCharArray(),
            ".E.F...G...I...J.K.L..M.N.".toCharArray(),
            ".E.F.......I...J.K.L..M.N.".toCharArray(),
            "AAAAA.BBBBBBB.CCCCCC.DDDDD".toCharArray()
        };
        addBlocks(blocks, tiles, x, y);
    }

    public static void loadRooftops(ArrayList<Block> blocks) {
        int[] x = {0, 440, 535, 745, 850, 1050, 1155, 1360, 1470, 1780, 1890, 2070, 2180, 2430, 2540, 2750, 2850, 3120, 3230, 3740};
        int[] y = {320, 355, 395, 440, 460, 465, 470, 510, 540, 550, 560, 570, 640};
        char[][] tiles = {
            "......D............".toCharArray(),
            "......D.......H....".toCharArray(),
            "....C.........H....".toCharArray(),
            "....C...E...G.H....".toCharArray(),
            "....C...E...G.H.I..".toCharArray(),
            "....C...E...G...I..".toCharArray(),
            "..B.....E...G...I..".toCharArray(),
            "..B.....E.F.G...I..".toCharArray(),
            "..B.....E.F.....I..".toCharArray(),
            "A.B.......F.....I.J".toCharArray(),
            "A.........F.....I.J".toCharArray(),
            "A.........F.......J".toCharArray()
        };
        addBlocks(blocks, tiles, x, y);
    }

    private static void addBlocks(ArrayList<Block> blocks, char[][] tiles, int[] x, int[] y) {
        Block[] placed = new Block[26];
        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                char tile = tiles[row][col];
                if (tile == '.' || placed[tile - 'A'] != null) {
                    continue;
                }

                // Join the tiles with this letter so they collide as one platform.
                int right = col + 1;
                while (right < tiles[row].length && tiles[row][right] == tile) {
                    right++;
                }
                int bottom = row + 1;
                while (bottom < tiles.length && tiles[bottom][col] == tile) {
                    bottom++;
                }
                placed[tile - 'A'] = new Block(x[col], y[row], x[right] - x[col], y[bottom] - y[row]);
            }
        }

        for (Block block : placed) {
            if (block != null) {
                blocks.add(block);
            }
        }
    }
}
