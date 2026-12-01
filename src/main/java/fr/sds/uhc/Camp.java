package fr.sds.uhc;

public enum Camp {
    PECHES("Péchés Capitaux", "§c"),
    COMMANDEMENTS("Dix Commandements", "§5"),
    CHEVALIERS("Chevaliers Sacrés", "§9"),
    SOLO("Solitaire", "§e"),
    MELIODAS_DEMON("Meliodas Démon", "§4"),
    QUETE_ARTHUR("Quête d'Arthur", "§b");

    private final String name;
    private final String color;

    Camp(String name, String color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public String display() {
        return color + name;
    }
}
