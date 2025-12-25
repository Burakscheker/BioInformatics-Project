public class Protein {
    private String id;
    private String preferredName;
    private int size;
    private String annotation;

    public Protein(String id, String preferredName, int size, String annotation) {
        this.id = id;
        this.preferredName = preferredName;
        this.size = size;
        this.annotation = annotation;
    }

    public String getId() { return id; }
    public String getPreferredName() { return preferredName; }
    public int getSize() { return size; }
    public String getAnnotation() { return annotation; }

    @Override
    public String toString() {
        return preferredName;
    }
}