public class Edge {
    private Vertex source;  // baglantının basladıgı dugum
    private Vertex destination;  // bittigi dügüm
    private double weight; // Confidence Score

    public Edge(Vertex source, Vertex destination, double weight) {
        this.source = source;
        this.destination = destination;
        this.weight = weight;
    }

    public Vertex getSource() { return source; }
    public Vertex getDestination() { return destination; }
    public double getWeight() { return weight; }

    @Override
    public String toString() {
        return source.getId() + " -> " + destination.getId() + " (" + weight + ")";
    }
}