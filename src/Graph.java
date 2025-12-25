import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Graph implements GraphADT {
    // harita yapisi kullanmam lazim cunku id ile vertexlere hizli erismek istiyorum
    private Map<String, Vertex> vertices; // burda sadece baglantisi olan aktif proteinler duracak
    private Map<String, List<Edge>> adjIndex; // komsuluk listesi, hangi protein kime bagli burdan bakcam

    // butun proteinlerin listesini veritabani gibi burda tutuyoruz ki her seferinde dosyadan okumayalim
    private Map<String, Protein> proteinDatabase;

    public Graph() {
        this.vertices = new HashMap<>();
        this.adjIndex = new HashMap<>();
        this.proteinDatabase = new HashMap<>();
    }

    private void loadProteins(String infoFilePath) {
        System.out.println("Protein bilgileri veritabanına yükleniyor...");
        try (BufferedReader br = new BufferedReader(new FileReader(infoFilePath))) {
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }

                // satiri tab karakterine gore boluyorum
                String[] parts = line.split("\t");
                if (parts.length >= 4) {
                    // protein nesnesini olusturup veritabanina atiyorum
                    Protein p = new Protein(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3]);
                    // vertex olusturmadan once sadece listeye atiyoruz, lazim olunca cekeriz
                    proteinDatabase.put(p.getId(), p);
                }
            }
            // burda henuz grafi kurmadik sadece veriyi hafizaya aldik
        } catch (IOException | NumberFormatException e) {
            System.err.println("Info dosyası hatası: " + e.getMessage());
        }
    }

    @Override
    public void loadGraph(String infoFilePath, String linksFilePath, double threshold) {
        // eger veritabani bossa once proteinleri yuklemem lazim yoksa hata alirim
        if (proteinDatabase.isEmpty()) {
            loadProteins("9606.protein.info.v12.0.txt");
        }

        System.out.println("Etkileşimler yükleniyor ve Graf oluşturuluyor (Eşik: " + threshold + ")...");

        // eski grafi temizle ki threshold degisince sayilar karismasin, sifirdan kuruyoz
        vertices.clear();
        adjIndex.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(linksFilePath))) {
            String line;
            br.readLine(); // basligi gec

            while ((line = br.readLine()) != null) {
                // bosluklara gore parcaliyorum satiri
                String[] parts = line.split("\\s+");
                if (parts.length < 3) continue;

                double score = Double.parseDouble(parts[2]);
                // bazi skorlar 1000 uzerinden geliyo onlari 0-1 arasina cekiyorum
                if (score > 1.0) score = score / 1000.0;

                if (score >= threshold) {
                    String id1 = parts[0];
                    String id2 = parts[1];

                    // eger bu proteinler grafta yoksa ekle, varsa zaten elleme
                    addVertexToGraph(id1);
                    addVertexToGraph(id2);

                    // vertexleri mapten cekip kenar olusturcam
                    Vertex v1 = vertices.get(id1);
                    Vertex v2 = vertices.get(id2);

                    Edge newEdge = new Edge(v1, v2, score);

                    // kenari listeye ekle, bu sayede kim kime bagli
                    adjIndex.get(id1).add(newEdge);
                }
            }

            int E = 0;
            for (List<Edge> edges : adjIndex.values()) E += edges.size();
            System.out.println("Graf Kuruldu! Toplam Vertex: " + vertices.size() + ", Edge: " + E);

        } catch (IOException | NumberFormatException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
    }

    // veritabanindan bilgiyi alip grafa vertex olarak ekleyen metod
    private void addVertexToGraph(String id) {
        if (!vertices.containsKey(id)) {

            Protein p = proteinDatabase.get(id);
            if (p == null) {
                // eger info dosyasinda yoksa ama linkte varsa unknown yapiyoruz
                p = new Protein(id, id, 0, "Unknown");
            }
            Vertex v = new Vertex(p);
            // hem vertex listesine hem komsuluk listesine ekliyorum
            vertices.put(id, v);
            adjIndex.put(id, new ArrayList<>());
        }
    }

    @Override
    public void searchProtein(String id) {
        if (vertices.containsKey(id)) {
            Vertex v = vertices.get(id);
            Protein p = v.getData();
            System.out.println("Protein: " + p.getPreferredName() + " (" + p.getId() + ")");
            System.out.println("Detay: " + p.getAnnotation());
        } else {
            System.out.println("Vertex bulunamadı: " + id);
        }
    }

    @Override
    public void checkInteraction(String id1, String id2) {
        // tum listeyi gezmek yerine sadece komsularina bakiyoruz daha hizli calisiyo
        if (adjIndex.containsKey(id1)) {
            for (Edge edge : adjIndex.get(id1)) {
                if (edge.getDestination().getId().equals(id2)) {
                    System.out.println("Etkileşim MEVCUT! Skor: " + edge.getWeight());
                    return;
                }
            }
        }
        System.out.println("Etkileşim bulunamadı.");
    }

    // disari giden baglantilari getirir
    private List<Edge> getOutgoingEdges(Vertex v) {
        if (v == null || !adjIndex.containsKey(v.getId())) return Collections.emptyList();
        return adjIndex.get(v.getId());
    }


    @Override
    public void findMostConfidentPath(String startId, String endId) {
        Vertex start = vertices.get(startId);
        Vertex end = vertices.get(endId);

        if (start == null || end == null) {
            System.out.println("Protein bulunamadı (Vertex null).");
            return;
        }


        // once en az kenar sayisi sonra en yuksek agirlik

        // dijkstra icin gerekli mapler
        Map<Vertex, Double> minCosts = new HashMap<>();
        Map<Vertex, Vertex> prev = new HashMap<>();
        // priority queue skora gore siralicak
        PriorityQueue<Entry> pq = new PriorityQueue<>((a, b) -> Double.compare(a.score, b.score));

        // baslangic degerlerini atiyorum, hepsi sonsuz, baslangic 0
        for (Vertex v : vertices.values()) minCosts.put(v, Double.MAX_VALUE);
        minCosts.put(start, 0.0);
        pq.add(new Entry(start, 0.0));

        while (!pq.isEmpty()) {
            Entry current = pq.poll(); // en kucuk maliyetli olani al
            Vertex u = current.v;

            // eger daha iyi bir yol bulduysak buna bakmaya gerek yok
            if (current.score > minCosts.get(u)) continue;
            // hedefe ulastiysak
            if (u.equals(end)) break;

            // komsulari geziyoruz
            for (Edge edge : getOutgoingEdges(u)) {
                Vertex v = edge.getDestination();
                double weight = edge.getWeight(); // 0.0 ile 1.0 arasi skor

                // 1.0 - weight diyerek de puani yuksek olani seciyoruz (cunku min cost ariyoruz)
                double newCost = current.score + 1000.0 + (1.0 - weight);

                // eger yeni buldugum yol daha kisaysa guncelle
                if (newCost < minCosts.get(v)) {
                    minCosts.put(v, newCost);
                    prev.put(v, u); // yolu geri takip etmek icin kaydet
                    pq.add(new Entry(v, newCost));
                }
            }
        }

        if (minCosts.get(end) == Double.MAX_VALUE) {
            System.out.println("Yol bulunamadı.");
        } else {

            LinkedList<String> pathNames = new LinkedList<>();
            LinkedList<String> pathIds = new LinkedList<>();
            double totalSumScore = 0.0;

            Vertex curr = end;
            // sondan basa dogru giderek yolu olusturuyoruz
            while (curr != null) {
                pathNames.addFirst(curr.getData().getPreferredName());
                pathIds.addFirst(curr.getId());

                Vertex parent = prev.get(curr);
                // geriye giderken gercek kenar agirligini bulup toplama ekliyorum
                if (parent != null) {
                    for (Edge e : getOutgoingEdges(parent)) {
                        if (e.getDestination().equals(curr)) {
                            totalSumScore += e.getWeight(); // gercek skorlari topla
                            break;
                        }
                    }
                }
                curr = parent; // bir onceki dugume gec
            }

            System.out.println("Most Confident path (The shortest path with the maximum of total edge weight)");

            System.out.printf("Cost=%.1f\n", totalSumScore * 1000.0);

            for (int i = 0; i < pathIds.size(); i++) {
                System.out.println((i + 1) + "-" + pathIds.get(i));
            }
        }
    }

    // priority queue icin yardimci sinif, vertex ve o anki maliyeti tutuyor
    private static class Entry {
        Vertex v; double score;
        public Entry(Vertex v, double s) { this.v = v; this.score = s; }
    }

    @Override
    public void calculateMetrics() {
        int V = vertices.size(); // toplam dugum

        // edge sayisini burdan hesapliyoruz, mapteki listelerin sizeini toplucam
        int E = 0;
        for (List<Edge> edges : adjIndex.values()) {
            E += edges.size();
        }

        System.out.println("Vertex Count: " + V);
        System.out.println("Edge Count: " + E);
        if (V > 0) System.out.printf("Average Degree: %.4f\n", (double)E/V);


        int totalRelations = 0;
        int mutualRelations = 0;

        // ayni iliskiyi iki kere saymamak icin set kullaniyoruz a-b b-a aynidir
        Set<String> processedPairs = new HashSet<>();

        for (String uId : adjIndex.keySet()) {
            for (Edge e : adjIndex.get(uId)) {
                String vId = e.getDestination().getId();

                // kendi kendine donenleri saymiyoruz
                if (uId.equals(vId)) continue;

                // iki idyi alfabetik siraya koyup key yapiyoruz ki benzersiz olsun
                String pairKey = (uId.compareTo(vId) < 0) ? uId + "|" + vId : vId + "|" + uId;

                // eger daha once saydiysak bu cifti gec
                if (processedPairs.contains(pairKey)) continue;

                // yeni iliski bulduk, listeye atalim
                processedPairs.add(pairKey);
                totalRelations++;

                // simdi karsilikli iliski var mi diye bakiyoz
                // u -> v var peki v -> u var mi?
                boolean isMutual = false;

                // karsi tarafin komsuluk listesine bak
                if (adjIndex.containsKey(vId)) {
                    for (Edge backEdge : adjIndex.get(vId)) {
                        if (backEdge.getDestination().getId().equals(uId)) {
                            isMutual = true; // geri donus yolu da var demek ki
                            break;
                        }
                    }
                }

                if (isMutual) {
                    mutualRelations++;
                }
            }
        }

        double reciprocity = (totalRelations == 0) ? 0.0 : (double) mutualRelations / totalRelations;
        System.out.printf("Reciprocity: %.4f\n", reciprocity);

        System.out.println("Tam Çap (Diameter) hesaplanıyor...");
        System.out.println("Diameter: " + calculateExactDiameter());
    }

    // en uzak mesafeyi bulmak icin butun dugumlerden bfs yapiyoruz
    private int calculateExactDiameter() {
        int maxDist = 0;
        int count = 0;
        int total = vertices.size();

        for (Vertex startNode : vertices.values()) {
            // kac tane kaldigini gormek icin progress bar
            count++;
            if (count % 1000 == 0) System.out.println("Analiz: " + count + "/" + total + " tamamlandı.");

            int localMax = 0;
            Queue<Vertex> q = new LinkedList<>();
            Map<Vertex, Integer> dist = new HashMap<>(); // mesafeleri tuttugum map

            q.add(startNode);
            dist.put(startNode, 0);

            while(!q.isEmpty()) {
                Vertex u = q.poll();
                int d = dist.get(u);
                if (d > localMax) localMax = d; // en uzagi guncelle

                for(Edge e : getOutgoingEdges(u)) {
                    Vertex v = e.getDestination();
                    if(!dist.containsKey(v)) { // daha once gidilmediyse
                        dist.put(v, d + 1);  // mesafeyi bir artirip kuyruga at
                        q.add(v);
                    }
                }
            }
            // global max'i guncelle
            if (localMax > maxDist) maxDist = localMax;
        }
        return maxDist;
    }

    @Override
    public void bfs(String startId) {
        Vertex s = vertices.get(startId);
        if (s == null) { System.out.println("Vertex yok."); return; }

        Queue<Vertex> q = new LinkedList<>();
        Set<Vertex> visited = new HashSet<>();
        q.add(s); visited.add(s);

        System.out.print("BFS: ");
        int c = 0;
        // klasik bfs algoritmasi
        while(!q.isEmpty()) {
            Vertex u = q.poll();
            // ismini ve idsini yazdiriyorum
            System.out.print(u.getData().getPreferredName() + " (" + u.getId() + ") -> ");
            // cok uzun surmesin diye 50 tane yazdirip kesiyorum
            if(++c > 50) { System.out.print("..."); break; }

            for(Edge e : getOutgoingEdges(u)) {
                if(!visited.contains(e.getDestination())) {
                    visited.add(e.getDestination());
                    q.add(e.getDestination());
                }
            }
        }
        System.out.println();
    }

    @Override
    public void dfs(String startId) {
        Vertex s = vertices.get(startId);
        if (s == null) { System.out.println("Vertex yok."); return; }

        // dfs icin stack kullaniyorum
        Stack<Vertex> stack = new Stack<>();
        Set<Vertex> visited = new HashSet<>();
        stack.push(s);

        System.out.print("DFS: ");
        int c = 0;
        while(!stack.isEmpty()) {
            Vertex u = stack.pop();
            // daha once ziyaret edilmediyse isleme al
            if(!visited.contains(u)) {
                visited.add(u);
                System.out.print(u.getData().getPreferredName() + " (" + u.getId() + ") -> ");
                if(++c > 50) { System.out.print("..."); break; }

                for(Edge e : getOutgoingEdges(u)) {
                    if(!visited.contains(e.getDestination())) stack.push(e.getDestination());
                }
            }
        }
        System.out.println();// bosluk birak
    }
}