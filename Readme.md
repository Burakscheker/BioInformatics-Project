# BioInformatics Graph Analysis v1.0

Bu proje, protein-protein etkileşim ağlarını (PPI) analiz etmek için Java dilinde geliştirilmiş graf tabanlı bir veri analiz aracıdır. STRING veri tabanından alınan büyük ölçekli protein verilerini işleyerek dinamik bir graf yapısı oluşturur ve bu ağ üzerinde çeşitli biyoinformatik analizler gerçekleştirir.

## 🚀 Özellikler

* **Dinamik Eşik Değerli Yükleme**: Etkileşim verilerini, kullanıcının belirlediği güven skoruna (threshold) göre filtreleyerek yükler.
* **Protein Arama**: Protein ID'si üzerinden isim, boyut ve açıklama bilgilerine hızlı erişim sağlar.
* **Etkileşim Kontrolü**: İki protein arasında doğrudan bir bağ olup olmadığını ve bu bağın güven skorunu raporlar.
* **En Güvenilir Yol (Most Confident Path)**: Dijkstra algoritmasının özelleştirilmiş bir versiyonunu kullanarak, iki protein arasındaki toplam ağırlığı en yüksek (en güvenilir) yolu bulur.
* **Graf Metrikleri**: Düğüm/kenar sayısı, ortalama derece, karşılıklılık (reciprocity) ve grafın tam çapını (diameter) hesaplar.
* **Gezinti (Traversal)**: Belirli bir proteinden başlayarak BFS (Breadth-First Search) ve DFS (Depth-First Search) algoritmalarıyla ağ taraması yapar.

## 🛠 Teknik Mimari

Proje, nesne yönelimli programlama prensipleriyle aşağıdaki bileşenlerden oluşmaktadır:

* **Graph.java**: Grafın ana mantığını, veri yükleme süreçlerini ve analiz algoritmalarını yöneten merkezi sınıftır.
* **Vertex.java**: Graftaki her bir proteini temsil eden düğüm yapısıdır; hızlı erişim için optimize edilmiştir.
* **Edge.java**: Proteinler arasındaki etkileşimleri ve güven skorlarını temsil eder.
* **Protein.java**: Proteine ait temel biyolojik verileri tutan veri modelidir.
* **Main.java**: Kullanıcı etkileşimini sağlayan konsol arayüzünü ve program akışını yönetir.

## 📦 Kurulum ve Çalıştırma

### Gereksinimler
* **Java JDK 23** veya üzeri sürüm.
* Veri dosyaları (Projenin kök dizininde bulunmalıdır):
    * `9606.protein.info.v12.0.txt`
    * `9606.protein.links.v12.0.txt`

### Çalıştırma
1. Terminal veya komut satırını açarak `src` dizinine gidin.
2. Projeyi derleyin:
    ```bash
    javac Main.java
3.Programı başlatın:
    ```bash
    java Main


## 📊 Algoritmik Notlar
Yol Bulma: "Most Confident Path" hesaplanırken maliyet fonksiyonu, hem en az kenar sayısını hem de en yüksek güven skorunu önceleyecek şekilde 1000.0 + (1.0 - weight) olarak formüle edilmiştir.

Hız Optimize: Protein verilerine anlık erişim için HashMap ve komşuluk listeleri için adjIndex yapıları kullanılmıştır.

# Geliştirici : Ömür Burak Şeker
