public class Vertex {
    private String id;
    private Protein data; // protein verisi burada saklanır

    public Vertex(Protein data) {
        this.data = data;
        this.id = data.getId();
    }

    public String getId() { return id; }
    public Protein getData() { return data; }

    @Override
    public String toString() {
        return data.getPreferredName();
    }

    // hash ve equals metodları vertexleri mapte doğru bulmak için şarttır
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vertex vertex = (Vertex) obj;
        return id.equals(vertex.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}