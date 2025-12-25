public interface GraphADT {
    void loadGraph(String infoFilePath, String linksFilePath, double threshold);
    void searchProtein(String id);
    void checkInteraction(String id1, String id2);
    void findMostConfidentPath(String startId, String endId);
    void calculateMetrics(); // Diameter burada hesaplanacak
    void bfs(String startId);
    void dfs(String startId);
}