package dev.sobervisuals;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Modules {
    public static final class Option {
        public final String name;
        public final String[] values;
        public int index;

        Option(String name, int index, String... values) {
            this.name = name;
            this.index = index;
            this.values = values;
        }

        public String value() { return values[index]; }
        public int number() { return Integer.parseInt(value()); }
        public void cycle(int step) { index = Math.floorMod(index + step, values.length); }
    }

    public static final class Module {
        public final String name;
        public final Option[] options;
        public boolean on, open;

        Module(String name, Option... options) {
            this.name = name;
            this.options = options;
        }
    }

    private static final String[] COLORS = {"Purple", "Mint", "Cyan", "Pink", "Orange", "Red", "White"};
    private static final int[] RGB = {0x8B6CFF, 0x7CF7C5, 0x4FE6FF, 0xFF7AD9, 0xFF7A1F, 0xFF4050, 0xFFFFFF};
    public static final String[] COLOR_NAMES = COLORS;
    public static final int[] RGB_VALUES = RGB;

    public static final Module FULLBRIGHT = new Module("Fullbright");
    public static final Module ZOOM = new Module("Zoom",
            new Option("FOV", 1, "30", "40", "50"));
    public static final Module CROSSHAIR = new Module("Custom Crosshair",
            new Option("Style", 0, "Sober Bottle", "Island Sun", "Wave", "SoberClient Y", "Cross", "Ring", "Brackets", "Dot",
                    "Orbit", "Diamond", "Chevron", "Triad", "Corners", "Micro Dot", "Thin Plus", "Tee"),
            new Option("Size", 2, "3", "4", "5", "7", "9", "12"),
            new Option("Thickness", 0, "1", "1.5", "2", "3"),
            new Option("Gap", 2, "0", "1", "2", "3", "5"),
            new Option("Color", 2, "Purple", "Mint", "Cyan", "Pink", "Orange", "Red", "White", "Rainbow"),
            new Option("Opacity %", 4, "20", "40", "60", "80", "100"),
            new Option("Outline", 1, "Off", "On"));
    public static final Module BLOCK_OVERLAY = new Module("Block Overlay",
            new Option("Style", 0, "Classic", "Galaxy", "Palm", "Target", "Hologram", "Opal", "Molten", "Grid", "Lattice", "Stripes"),
            new Option("Color", 1, COLORS),
            new Option("Rainbow", 0, "Off", "On"),
            new Option("Width", 2, "1", "2", "3", "5", "7", "10"),
            new Option("Fill %", 2, "0", "10", "18", "30", "45", "60"),
            new Option("Pulse %", 2, "0", "50", "100", "200", "300"));

    public static final Module SWING = new Module("Swing Animations",
            new Option("Style", 1, "Vanilla", "Smooth", "Slide", "Stab", "Spin", "Swirl", "Chop"),
            new Option("Speed %", 2, "25", "50", "70", "100", "150", "200"),
            new Option("Strength %", 2, "20", "50", "100", "150", "200"),
            new Option("No Equip Dip", 1, "Off", "On"),
            new Option("Scale %", 3, "40", "60", "80", "100", "120", "140", "160"),
            new Option("Offset X", 4, "-60", "-40", "-20", "-10", "0", "10", "20", "40", "60"),
            new Option("Offset Y", 4, "-60", "-40", "-20", "-10", "0", "10", "20", "40", "60"),
            new Option("Offset Z", 4, "-60", "-40", "-20", "-10", "0", "10", "20", "40", "60"));

    public static final Module KNIFE = new Module("CS Knife",
            new Option("Knife", 0, "Karambit", "Butterfly", "Katana"),
            new Option("Deploy Anim", 1, "Off", "On"),
            new Option("Speed %", 1, "50", "100", "150", "200"),
            new Option("Sparkle", 0, "Off", "On"),
            new Option("Slash Trail", 0, "Off", "On"));

    public static final Module GLINT = new Module("Custom Glint",
            new Option("Glint", 1, "Vanilla", "Palm", "Galaxy", "Rainbow", "Ice", "Summer", "Lagoon", "Inferno", "Velvet", "Aurum"),
            new Option("Speed %", 3, "0", "25", "50", "75", "100"),
            new Option("Strength %", 3, "25", "50", "75", "100"));

    public static final Module HIT = new Module("Hit Effects",
            new Option("Effect", 1, "Sparks", "Crit", "Flame", "Hearts", "Notes", "Cloud"),
            new Option("Amount", 2, "4", "8", "12", "20", "30"));
    public static final Module JUMP = new Module("Jump Circles",
            new Option("Effect", 0, "Sparks", "Crit", "Flame", "Hearts", "Notes", "Cloud"),
            new Option("Radius", 2, "4", "6", "8", "12", "16"));
    public static final Module TRAILS = new Module("Trails",
            new Option("Effect", 0, "Sparks", "Crit", "Flame", "Hearts", "Notes", "Cloud"),
            new Option("Amount", 0, "1", "2", "3", "5"));
    public static final Module FIREFLIES = new Module("Fireflies",
            new Option("Amount", 1, "16", "32", "64", "96"));
    public static final Module WEATHER = new Module("Weather Notifier");
    public static final Module TARGET = new Module("Target HUD",
            new Option("Show Health Number", 1, "Off", "On"));

    public static final Module ITEM_PACK = new Module("Item Pack");

    public static final Module TYPING = new Module("Animated Typing",
            new Option("Speed ms", 1, "100", "180", "300", "500"),
            new Option("Slide px", 2, "0", "2", "4", "6", "10"),
            new Option("Hide Cursor", 0, "Off", "On"));

    public static final List<Module> ALL = List.of(FULLBRIGHT, ZOOM, CROSSHAIR, BLOCK_OVERLAY, SWING, KNIFE, GLINT, HIT, JUMP, TRAILS, FIREFLIES, WEATHER, TARGET, ITEM_PACK, TYPING);

    public static int rgb(Option color) { return RGB[color.index]; }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("sobervisuals.properties");
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : ALL) {
            p.setProperty(m.name, String.valueOf(m.on));
            for (Option o : m.options) p.setProperty(m.name + "." + o.name, o.value());
        }
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Sober Visuals");
        } catch (Exception e) {
            System.err.println("Sober Visuals could not save: " + e);
        }
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
        } catch (Exception e) {
            System.err.println("Sober Visuals could not load: " + e);
            return;
        }
        for (Module m : ALL) {
            m.on = Boolean.parseBoolean(p.getProperty(m.name));
            for (Option o : m.options) {
                o.index = Math.max(0, Math.min(o.index, o.values.length - 1));
                String saved = p.getProperty(m.name + "." + o.name);
                for (int i = 0; i < o.values.length; i++) if (o.values[i].equals(saved)) o.index = i;
            }
        }
    }
}
