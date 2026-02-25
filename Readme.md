# 🧬 BioInformatics Graph Analysis v1.0

This project is a Java-based graph data analysis tool developed to analyze Protein-Protein Interaction (PPI) networks. By processing large-scale protein data retrieved from the STRING database, it constructs a dynamic graph structure and performs various bioinformatics analyses on this network.

## 🌟 Features

* **Dynamic Threshold Loading:** Filters and loads interaction data based on a user-defined confidence score (threshold).
* **Protein Search:** Provides quick access to name, size, and description information via Protein ID.
* **Interaction Check:** Reports whether there is a direct link between two proteins and the confidence score of this link.
* **Most Confident Path:** Finds the path with the highest total weight (most confident) between two proteins using a customized version of Dijkstra's algorithm.
* **Graph Metrics:** Calculates the number of nodes/edges, average degree, reciprocity, and the full diameter of the graph.
* **Traversal:** Performs network scanning using BFS (Breadth-First Search) and DFS (Depth-First Search) algorithms starting from a specific protein.

## 🛠️ Tech Stack & Architecture

The project is built on object-oriented programming principles and consists of the following components:

* **Graph.java:** The central class that manages the main logic of the graph, data loading processes, and analysis algorithms.
* **Vertex.java:** The node structure representing each protein in the graph; optimized for fast access.
* **Edge.java:** Represents the interactions and confidence scores between proteins.
* **Protein.java:** The data model holding the fundamental biological data of the protein.
* **Main.java:** Manages the console interface and program flow, providing user interaction.

## ⚙️ Installation & Execution

### Requirements
* **Java JDK 23** or higher.
* Data files (Must be located in the root directory of the project):
  * `9606.protein.info.v12.0.txt`
  * `9606.protein.links.v12.0.txt`

### Execution
1. Open the terminal or command prompt and navigate to the `src` directory.
2. Compile the project:
   ```bash
   javac Main.java
3.Run the program:
    ```bash
    java Main


## 📊 Algorithmic Notes
Pathfinding: When calculating the "Most Confident Path", the cost function is formulated as 1000.0 + (1.0 - weight) to prioritize both the minimum number of edges and the highest confidence score.

Speed Optimization: HashMap structures are used for instant access to protein data, and adjIndex structures are used for adjacency lists.

# Developer : Ömür Burak Şeker
