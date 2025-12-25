import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        GraphADT graph = new Graph();

        String infoFile = "9606.protein.info.v12.0.txt";
        String linksFile = "9606.protein.links.v12.0.txt";

        System.out.println("==========================================");
        System.out.println("   BIOINFORMATICS GRAPH ANALYSIS v1.0 ");
        System.out.println("==========================================");

        // basta yukleme varsılayan
        System.out.println("Varsayılan yükleme başlatılıyor (Threshold: 0.7)...");
        graph.loadGraph(infoFile, linksFile, 0.7);

        boolean running = true;
        while (running) {
            System.out.println("\n---------------- MENU ----------------");
            System.out.println("1. Load Graph (Yeni Eşik Değeri ile Yükle)");
            System.out.println("2. Search Protein (Protein Ara)");
            System.out.println("3. Interaction Check (Etkileşim Kontrolü)");
            System.out.println("4. Most Confident Path (En Güvenilir Yol)");
            System.out.println("5. Graph Metrics (Metrikleri Hesapla)");
            System.out.println("6. BFS & DFS Traversal (Gezinti)");
            System.out.println("0. Exit (Çıkış)");
            System.out.print("Seçiminiz: ");

            try {
                String input = scanner.nextLine();
                if (input.trim().isEmpty()) continue;

                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 1:
                        System.out.print("Yeni Eşik Değeri Girin (0.0 - 1.0 arası, Örn: 0.5): ");
                        double th = 0.7; // Varsayılan
                        try {
                            String thInput = scanner.nextLine();
                            th = Double.parseDouble(thInput);
                        } catch (NumberFormatException e) {
                            System.out.println("Hatalı giriş! Varsayılan (0.7) kullanılıyor.");
                        }
                        // Dosyaları bu yeni eşik değeriyle tekrar oku
                        graph.loadGraph(infoFile, linksFile, th);
                        break;

                    case 2:
                        System.out.print("Aranacak Protein ID: ");
                        graph.searchProtein(scanner.nextLine().trim());
                        break;

                    case 3:
                        System.out.print("Protein 1 ID: ");
                        String p1 = scanner.nextLine().trim();
                        System.out.print("Protein 2 ID: ");
                        String p2 = scanner.nextLine().trim();
                        graph.checkInteraction(p1, p2);
                        break;

                    case 4:
                        System.out.print("Başlangıç Protein ID: ");
                        String startId = scanner.nextLine().trim();
                        System.out.print("Bitiş Protein ID: ");
                        String endId = scanner.nextLine().trim();
                        graph.findMostConfidentPath(startId, endId);
                        break;

                    case 5:
                        System.out.println("Metrikler hesaplanıyor...");
                        graph.calculateMetrics();
                        break;

                    case 6:
                        System.out.print("Başlangıç Protein ID (Origin): ");
                        String originId = scanner.nextLine().trim();
                        // PDF Madde 68: Hem BFS hem DFS çalıştır
                        graph.bfs(originId);
                        graph.dfs(originId);
                        break;

                    case 0:
                        System.out.println("Programdan çıkılıyor. İyi günler!");
                        running = false;
                        break;

                    default:
                        System.out.println("Geçersiz seçim! Lütfen tekrar deneyin.");
                }
            } catch (Exception e) {
                System.out.println("Beklenmedik bir hata oluştu: " + e.getMessage());
            }
        }
        scanner.close();
    }
}