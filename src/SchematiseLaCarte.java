import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Scanner;

public class SchematiseLaCarte extends JFrame {

    public SchematiseLaCarte() {
        this.setTitle("Fenêtre à tester");
        this.setSize(1000, 1000);
        this.setContentPane(jPanel1);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Load data once during initialization
        list_point = LoadDataFromFile(path);
        if (list_point.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Failed to load data from file: " + path + "\nPlease check if the file exists and is readable.\n\nSearched locations:\n" + getSearchedPaths(), 
                "File Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    static String separateur = ",";
    static LinkedList list_point;
    static int limitor_valu=-1;
    static int norm_valu=20;
    // Try multiple possible paths
    public static String path = findCoordFile();

    JPanel jPanel1 = new JPanel(){
        public void paintComponent(Graphics g){
            super.paintComponent(g);
            present_map(g);
        }
    };

    // Method to find the coord.txt file in different possible locations
    private static String findCoordFile() {
        String[] possiblePaths = {
            "coord.txt",                                // Current directory
            "src/coord.txt",                            // From project root
            "TpSig01/src/coord.txt",                    // From parent of project
            "../src/coord.txt",                         // From out directory
            "../TpSig01/src/coord.txt",                 // From sibling directory
            "../../TpSig01/src/coord.txt",              // From deep in out directory
            "../../../TpSig01/src/coord.txt",           // Another possible location
            "./out/production/TpSig01/coord.txt",       // If copied to output
            System.getProperty("user.dir") + "/src/coord.txt",              // Using system property
            System.getProperty("user.dir") + "/TpSig01/src/coord.txt"       // Using system property
        };
    
        System.out.println("Current working directory: " + System.getProperty("user.dir"));
        
        for (String testPath : possiblePaths) {
            File file = new File(testPath);
            System.out.println("Trying: " + file.getAbsolutePath() + " - Exists: " + file.exists());
            if (file.exists() && file.canRead()) {
                System.out.println("✓ Found coord.txt at: " + testPath);
                return testPath;
            }
        }
    
        // If not found, return a default and let error handling deal with it
        System.err.println("ERROR: coord.txt not found in any expected location!");
        System.err.println("Please ensure coord.txt exists in one of the searched paths.");
        return "src/coord.txt"; // Return default for error message
    }

    private static String getSearchedPaths() {
        String[] possiblePaths = {
            "coord.txt",
            "src/coord.txt",
            "TpSig01/src/coord.txt",
            "../src/coord.txt",
            "../TpSig01/src/coord.txt",
            "../../TpSig01/src/coord.txt"
        };
        
        StringBuilder sb = new StringBuilder();
        for (String p : possiblePaths) {
            sb.append("- ").append(new File(p).getAbsolutePath()).append("\n");
        }
        return sb.toString();
    }

    int ReadInt(String name) {
        System.out.println("Please enter value of "+name );
        Scanner sc = new Scanner(System.in);
        int value = sc.nextInt();
        sc.close();
        return value;
    }

    static LinkedList LoadDataFromFile(String filename) {
        LinkedList linkedList = new LinkedList();

        try{
            File file = new File(filename);
            System.out.println("Attempting to read file from: " + file.getAbsolutePath());
            
            if (!file.exists()) {
                System.err.println("ERROR: File does not exist: " + file.getAbsolutePath());
                return linkedList;
            }
            
            if (!file.canRead()) {
                System.err.println("ERROR: File exists but cannot be read: " + file.getAbsolutePath());
                return linkedList;
            }
        
            BufferedReader br= new BufferedReader (new FileReader(file));
            String line ="";

            while((line=br.readLine())!= null){
                line = line.trim();
                if (line.isEmpty()) continue; // Skip empty lines
                
                String[] tab_point_st= line.split(separateur);
                double[] tab_point= new double[tab_point_st.length];
                for(int i =0; i<tab_point.length;i++){
                    tab_point[i]=Double.parseDouble(tab_point_st[i].trim());
                }
                linkedList.add(tab_point);
            }
            br.close();
            System.out.println("✓ Successfully loaded " + linkedList.size() + " points from file");
        }
        catch(Exception e){
            System.err.println("ERROR: Problem reading the text file: "+e.getMessage());
            e.printStackTrace();
        }
        return linkedList;
    }


    public static int[] nomaliser_table(double[] table){
        int[] tab_int= new int[table.length];
        for(int i =0; i<table.length;i++){
            if(table[i]!=limitor_valu)
                tab_int[i]= (int)(table[i]*norm_valu);
            else
                tab_int[i]= limitor_valu;
        }
        return tab_int;
    }
    
    public void present_map(Graphics G) {
        // Check if list is empty
        if (this.list_point == null || this.list_point.isEmpty()) {
            G.drawString("No data to display. Please check the file: " + path, 50, 50);
            return;
        }
        
        double[] tab_point1 = (double[]) list_point.get(0);
        int[] tab_int1 = nomaliser_table(tab_point1);
        
        for (int i = 1; i < this.list_point.size(); i++) {
            double[] tab_point2 = (double[]) list_point.get(i);
            int[] tab_int2 = nomaliser_table(tab_point2);
            if (tab_point2[0] != limitor_valu) {
                G.drawLine(tab_int1[0], tab_int1[1], tab_int2[0], tab_int2[1]);
                tab_int1 = tab_int2;
            } else {
                // Reset to next point after separator
                if (i + 1 < this.list_point.size()) {
                    double[] next_point = (double[]) list_point.get(i + 1);
                    tab_int1 = nomaliser_table(next_point);
                    i++; // Skip the next point since we already processed it
                }
            }
        }
    }

    public static void affich_list(LinkedList<double[]> list_point) {
        System.out.println("Affichage de la liste des éléments du fichier sans doublons");
        int size_list = list_point.size();
        int counter = 0;
        HashSet<String> seen = new HashSet<>();
        
        for (int i = 0; i < size_list; i++) {
            StringBuilder t = new StringBuilder();
            double[] tab_double = list_point.get(i);
            int tail_table = tab_double.length;

            for (int j = 0; j < tail_table; j++) {
                if (j > 0) {
                    t.append(",");
                }
                t.append(tab_double[j]);
            }
            String tStr = t.toString();

            if (seen.add(tStr)) {
                System.out.println(tStr);
                counter++;
            }
        }
        System.out.println("Total unique points: " + counter);
    }
    
    public static double CalculateDistance(double[] TabPoint1, double[] TabPoint2) {
        double Carre1 = Math.pow((TabPoint1[0]- TabPoint2[0]),2);
        double Carre2 = Math.pow((TabPoint1[1]- TabPoint2[1]),2);
        double Resultat = Math.sqrt(Carre1+Carre2);
        return Resultat;
    }
    
    public static double CalculateGlobalPerimeter(LinkedList listpoint) {
        HashSet<String> uniqueSegments = new HashSet<>();
        double perimeter = 0;
        
        for (int i = 0; i < listpoint.size() - 1; i++) {
            double[] tab_point1 = (double[]) listpoint.get(i);
            double[] tab_point2 = (double[]) listpoint.get(i + 1);
            
            // Skip if either point is a separator
            if (tab_point1[0] == limitor_valu || tab_point2[0] == limitor_valu) {
                continue;
            }
            
          
            String segmentKey;
            if (tab_point1[0] < tab_point2[0] || 
                (tab_point1[0] == tab_point2[0] && tab_point1[1] < tab_point2[1])) {
                segmentKey = tab_point1[0] + "," + tab_point1[1] + "-" + tab_point2[0] + "," + tab_point2[1];
            } else {
                segmentKey = tab_point2[0] + "," + tab_point2[1] + "-" + tab_point1[0] + "," + tab_point1[1];
            }
            
       
            if (uniqueSegments.add(segmentKey)) {
                double distance = CalculateDistance(tab_point1, tab_point2);
                perimeter += distance;
            }
        }
        
        return perimeter;
    }
    
    public static int CountUniqueSegments(LinkedList listpoint) {
        HashSet<String> uniqueSegments = new HashSet<>();
        
        for (int i = 0; i < listpoint.size() - 1; i++) {
            double[] tab_point1 = (double[]) listpoint.get(i);
            double[] tab_point2 = (double[]) listpoint.get(i + 1);
            
           
            if (tab_point1[0] == limitor_valu || tab_point2[0] == limitor_valu) {
                continue;
            }
            
            String segmentKey;
            if (tab_point1[0] < tab_point2[0] || 
                (tab_point1[0] == tab_point2[0] && tab_point1[1] < tab_point2[1])) {
                segmentKey = tab_point1[0] + "," + tab_point1[1] + "-" + tab_point2[0] + "," + tab_point2[1];
            } else {
                segmentKey = tab_point2[0] + "," + tab_point2[1] + "-" + tab_point1[0] + "," + tab_point1[1];
            }
            
            uniqueSegments.add(segmentKey);
        }
        
        return uniqueSegments.size();
    }
    
   public static void CalculatePerimiter(LinkedList listpoint) {
        double distanceGlobale = 0;
        for (int i = 0; i < listpoint.size()-1; i++) {
            double[] tab_point1 = (double[]) listpoint.get(i);
            double[] tab_point2 = (double[]) listpoint.get(i-1);
            if(tab_point2[0] != -1) {
                distanceGlobale += CalculateDistance(tab_point1,tab_point2);
            } else {
                System.out.println("Perimeter: " + distanceGlobale);
                distanceGlobale=0;
            }
        }
        if(distanceGlobale > 0) {
            System.out.println("Perimeter: " + distanceGlobale);
        }
    }
    
    public static boolean IsEqual(double[] tab_point1, double[] tab_point2) {
        if(tab_point1[0] == tab_point2[0] && tab_point1[1] == tab_point2[1]){
            return true;
        }
        return false;
    }

    public static double CalculerLesSommets(LinkedList listpoint) {
        HashSet<String> uniquePoints = new HashSet<>();
        for (int i = 0; i < listpoint.size(); i++) {
            double[] tab_point = (double[]) listpoint.get(i);
            String point = tab_point[0] + "," + tab_point[1];
            uniquePoints.add(point);
        }
        return uniquePoints.size();
    }
    
   public static void CalculateAndDisplaySegments(LinkedList listpoint) {
    HashSet<String> uniqueSegments = new HashSet<>();
    int segmentNumber = 1;
    
    System.out.println("\n=== Segment Details ===");
    
    for (int i = 0; i < listpoint.size() - 1; i++) {
        double[] tab_point1 = (double[]) listpoint.get(i);
        double[] tab_point2 = (double[]) listpoint.get(i + 1);
        

        String segmentKey;
        if (tab_point1[0] < tab_point2[0] || 
            (tab_point1[0] == tab_point2[0] && tab_point1[1] < tab_point2[1])) {
            segmentKey = tab_point1[0] + "," + tab_point1[1] + "-" + tab_point2[0] + "," + tab_point2[1];
        } else {
            segmentKey = tab_point2[0] + "," + tab_point2[1] + "-" + tab_point1[0] + "," + tab_point1[1];
        }

        if (uniqueSegments.add(segmentKey)) {
            double distance = CalculateDistance(tab_point1, tab_point2);
            System.out.printf("Segment %d: (%.1f, %.1f) -> (%.1f, %.1f) | Length: %.2f%n",
                segmentNumber++, tab_point1[0], tab_point1[1], tab_point2[0], tab_point2[1], distance);
        }
    }
    
    System.out.println("Total unique segments: " + uniqueSegments.size());
}
    
    public static void main(String[] args) {
        double[] tabl1 = new double[2];
        double[] tabl2 = new double[2];
        tabl1[0] = 0;
        tabl1[1] = 0;
        tabl2[0] = 5;
        tabl2[1] = 5;


        list_point = new LinkedList<>();


        list_point.add(new double[]{10, 30});
        list_point.add(new double[]{20, 35});
        list_point.add(new double[]{25, 5});
        list_point.add(new double[]{10, 10});
        list_point.add(new double[]{10, 30});


        list_point.add(new double[]{-1, -1});
        list_point.add(new double[]{30, 20});
        list_point.add(new double[]{35, 25});
        list_point.add(new double[]{30, 20});

        double v = CalculateGlobalPerimeter(list_point);
        System.out.println("Global perimeter: " + v);
        System.out.println("Number of vertices: " + (list_point));

        if (!list_point.isEmpty()) {
            CalculatePerimiter(list_point);
            System.out.println("Number of vertices: " + CalculerLesSommets(list_point));
        } else {
            System.out.println("No data loaded from file.");
        }
    }

    }



