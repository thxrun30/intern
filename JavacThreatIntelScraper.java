import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class JavacThreatIntelScraper {
   static Scanner sc;
   static HttpClient client;
   static ArrayList<String[]> history;
   static LinkedHashMap<String, List<String>> threatDatabase;

   public JavacThreatIntelScraper() {
   }

   public static void main(String[] var0) {
      int var1 = 0;
      System.out.println("\n==============================================");
      System.out.println("       THREAT INTELLIGENCE WEB SCRAPER");
      System.out.println("==============================================");

      do {
         System.out.println("\n1. Scan Website");
         System.out.println("2. View Threat Database");
         System.out.println("3. View Scan History");
         System.out.println("4. Export CSV Report");
         System.out.println("5. View Project Information");
         System.out.println("6. Exit");
         System.out.print("\nEnter your choice: ");

         try {
            var1 = Integer.parseInt(sc.nextLine());
         } catch (NumberFormatException var3) {
            System.out.println("Enter a valid number.");
            continue;
         }

         switch (var1) {
            case 1:
               scanWebsite();
               break;
            case 2:
               displayThreatDatabase();
               break;
            case 3:
               displayHistory();
               break;
            case 4:
               exportReport();
               break;
            case 5:
               projectInformation();
               break;
            case 6:
               System.out.println("Thank you for using Threat Intel!");
               break;
            default:
               System.out.println("Invalid choice.");
         }
      } while(var1 != 6);

      sc.close();
   }

   static void scanWebsite() {
      System.out.println("\n========== WEBSITE SCANNER ==========");
      System.out.print("Enter website URL: ");
      String var0 = sc.nextLine().trim();

      try {
         URI var1 = URI.create(var0);
         String var2 = var1.getScheme();
         if (var1.getHost() == null || !"http".equalsIgnoreCase(var2) && !"https".equalsIgnoreCase(var2)) {
            System.out.println("Invalid HTTP/HTTPS URL.");
            return;
         }

         System.out.println("\nConnecting to website...");
         HttpRequest var3 = HttpRequest.newBuilder().uri(var1).timeout(Duration.ofSeconds(15L)).header("User-Agent", "EducationalThreatIntelScanner/1.0").GET().build();
         HttpResponse var4 = client.send(var3, BodyHandlers.ofString());
         System.out.println("HTTP Status: " + var4.statusCode());
         if (var4.statusCode() < 200 || var4.statusCode() >= 300) {
            System.out.println("Website request failed.");
            return;
         }

         String var5 = (String)var4.body();
         var5 = cleanHTML(var5);
         System.out.println("\nWebsite successfully scanned!");
         analyzeThreats(var0, var5);
      } catch (Exception var6) {
         System.out.println("Scanning Error: " + var6.getMessage());
      }

   }

   static String cleanHTML(String var0) {
      String var1 = var0.replaceAll("(?is)<script[^>]*>.*?</script>", " ");
      var1 = var1.replaceAll("(?is)<style[^>]*>.*?</style>", " ");
      var1 = var1.replaceAll("(?is)<[^>]+>", " ");
      var1 = var1.replaceAll("&nbsp;|&#160;", " ");
      var1 = var1.replaceAll("&amp;", "&");
      var1 = var1.replaceAll("&lt;", "<");
      var1 = var1.replaceAll("&gt;", ">");
      var1 = var1.replaceAll("&quot;", "\"");
      var1 = var1.replaceAll("\\s+", " ");
      return var1.toLowerCase();
   }

   static void analyzeThreats(String var0, String var1) {
      System.out.println("\n========== THREAT ANALYSIS ==========");
      int var2 = 0;
      ArrayList var3 = new ArrayList();

      for(Map.Entry var5 : threatDatabase.entrySet()) {
         String var6 = (String)var5.getKey();

         for(object var8 : (List)var5.getValue()) {
            int var9 = countOccurrences(var1, var8);
            if (var9 > 0) {
               var2 += var9;
               String var10 = var6 + " | " + var8 + " | " + var9;
               var3.add(var10);
               System.out.println("[DETECTED] " + var10);
            }
         }
      }

      String var11;
      if (var2 == 0) {
         var11 = "LOW";
      } else if (var2 <= 5) {
         var11 = "MEDIUM";
      } else {
         var11 = "HIGH";
      }

      System.out.println("\n========== SCAN SUMMARY ==========");
      System.out.println("Website: " + var0);
      System.out.println("Total Matches: " + var2);
      System.out.println("Detected Categories: " + var3.size());
      System.out.println("Risk Level: " + var11);
      System.out.println("Scan Date: " + LocalDateTime.now());
      if (var2 == 0) {
         System.out.println("No matching threat keywords found.");
      }

      history.add(new String[]{var0, String.valueOf(var2), var11, LocalDateTime.now().toString(), String.join("; ", var3)});
      System.out.println("\nScan report saved in session history.");
      System.out.println("Note: Keyword matches do not prove malicious activity.");
   }

   static int countOccurrences(String var0, String var1) {
      int var2 = 0;

      int var4;
      for(var4 = 0; (var4 = var0.indexOf(var1, var4)) != -1; var4 += var1.length()) {
         ++var2;
      }

      return var2;
   }

   /**
    * 
    */
   static void displayThreatDatabase() {
      System.out.println("\n========== THREAT DATABASE ==========");

      for(Map.Entry var1 : threatDatabase.entrySet()) {
         System.out.println("\nCategory: " + (String)var1.getKey());

         for(object var3 : (List)var1.getValue()) {
            System.out.println("  - " + var3);
         }
      }

   }

   static void displayHistory() {
      System.out.println("\n========== SCAN HISTORY ==========");
      if (history.isEmpty()) {
         System.out.println("No scan history available.");
      } else {
         for(int var0 = 0; var0 < history.size(); ++var0) {
            String[] var1 = (String[])history.get(var0);
            System.out.println("\nScan Number: " + (var0 + 1));
            System.out.println("URL: " + var1[0]);
            System.out.println("Threat Matches: " + var1[1]);
            System.out.println("Risk: " + var1[2]);
            System.out.println("Date: " + var1[3]);
            System.out.println("Findings: " + var1[4]);
         }

      }
   }

   static void exportReport() {
      if (history.isEmpty()) {
         System.out.println("No data available to export.");
      } else {
         try {
            FileWriter var0 = new FileWriter("ThreatIntel_Report.csv");
            var0.write("Website,Threat Matches,Risk,Date,Findings\n");

            for(String[] var2 : history) {
               String var10001 = csv(var2[0]);
               var0.write(var10001 + "," + csv(var2[1]) + "," + csv(var2[2]) + "," + csv(var2[3]) + "," + csv(var2[4]) + "\n");
            }

            var0.close();
            System.out.println("\nCSV report exported successfully!");
            System.out.println("File: ThreatIntel_Report.csv");
         } catch (IOException var3) {
            System.out.println("Export Error: " + var3.getMessage());
         }

      }
   }

   static String csv(String var0) {
      return "\"" + var0.replace("\"", "\"\"") + "\"";
   }

   static void projectInformation() {
      System.out.println("\n========== PROJECT INFORMATION ==========");
      System.out.println("Project: Threat Intelligence Web Scraper");
      System.out.println("Language: Java");
      System.out.println("Purpose: Educational Cyber Threat Analysis");
      System.out.println("Technology: Java HTTP Client");
      System.out.println("Analysis: Keyword-Based Detection");
      System.out.println("Reporting: CSV Export");
      System.out.println("Storage: In-Memory Scan History");
   }

   static {
      sc = new Scanner(System.in);
      client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).followRedirects(Redirect.NORMAL).build();
      history = new ArrayList();
      threatDatabase = new LinkedHashMap();
      threatDatabase.put("MALWARE", Arrays.asList("malware", "trojan", "ransomware", "spyware", "rootkit", "virus"));
      threatDatabase.put("PHISHING", Arrays.asList("phishing", "fake login", "credential theft", "suspicious email", "password theft"));
      threatDatabase.put("DATA BREACH", Arrays.asList("data breach", "data leak", "exposed database", "stolen data"));
      threatDatabase.put("CYBER ATTACK", Arrays.asList("cyber attack", "ddos", "botnet", "cybercrime"));
      threatDatabase.put("SECURITY THREATS", Arrays.asList("unauthorized access", "vulnerability", "security incident", "compromised account"));
   }
}
