package x.Entt.FunkyFeather.Utils;

public enum FileType {
    CONFIG("config"),
    MESSAGES("messages"),
    DATA("data");

    private final String fileName;

    FileType(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}