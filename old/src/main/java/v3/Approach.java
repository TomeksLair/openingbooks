package v3;

enum Approach {
    TO_WIN("C:\\Users\\Pro\\IdeaProjects\\database\\2win\\", -29999),
    NOT_TO_LOOSE("C:\\Users\\Pro\\IdeaProjects\\database\\not2loose\\", 29999);

    private final String databaseDirectory;
    private final int drawPoints;

    Approach(String databaseDirectory, int drawPoints) {
        this.databaseDirectory = databaseDirectory;
        this.drawPoints = drawPoints;
    }

    public String getDatabaseDirectory() {
        return databaseDirectory;
    }

    public int getDrawPoints() {
        return drawPoints;
    }
}