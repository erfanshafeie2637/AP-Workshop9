import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

public class Main {

    static class FileStats {
        Set<String> uniqueWords = new HashSet<>();
        String longestWord = "";
        String shortestWord = "";
        long totalWords = 0;
        long totalCharacters = 0;

        void addWord(String word) {
            if (word == null || word.isEmpty()) {
                return;
            }

            uniqueWords.add(word.toLowerCase(Locale.ROOT));
            totalWords++;
            totalCharacters += word.length();

            if (longestWord.isEmpty() ||
                    word.length() > longestWord.length()) {
                longestWord = word;
            }

            if (shortestWord.isEmpty() ||
                    word.length() < shortestWord.length()) {
                shortestWord = word;
            }
        }

        void merge(FileStats other) {
            uniqueWords.addAll(other.uniqueWords);
            totalWords += other.totalWords;
            totalCharacters += other.totalCharacters;

            if (!other.longestWord.isEmpty() &&
                    (longestWord.isEmpty() ||
                    other.longestWord.length() > longestWord.length())) {
                longestWord = other.longestWord;
            }

            if (!other.shortestWord.isEmpty() &&
                    (shortestWord.isEmpty() ||
                    other.shortestWord.length() < shortestWord.length())) {
                shortestWord = other.shortestWord;
            }
        }
    }

    static FileStats analyzeFile(Path file) throws IOException {
        FileStats stats = new FileStats();

        List<String> lines = Files.readAllLines(
                file, StandardCharsets.UTF_8
        );

        for (String line : lines) {
            String word = line.trim();

            if (!word.isEmpty()) {
                stats.addWord(word);
            }
        }

        System.out.println(
                Thread.currentThread().getName()
                        + " file ra barrasi kard: "
                        + file.getFileName()
        );

        return stats;
    }

    static void printMenu() {
        System.out.println();
        System.out.println("======================================");
        System.out.println("          WORD ANALYZER");
        System.out.println("       AP Workshop 9 - Chand Resmani");
        System.out.println("======================================");
        System.out.println("1) Tedad kalamate gheyr tekrar");
        System.out.println("2) Toolani tarin kalame va tool an");
        System.out.println("3) Kootah tarin kalame va tool an");
        System.out.println("4) Miangin tool kalamat");
        System.out.println("5) Namayesh hame natayej");
        System.out.println("0) Khorooj");
        System.out.print("Entekhab shoma: ");
    }

    public static void main(String[] args) {
        Path assetsFolder = Paths.get("assets");

        if (!Files.isDirectory(assetsFolder)) {
            System.out.println("Khata: folder assets peyda nashod.");
            System.out.println("Folder assets ra kenar src gharar dahid.");
            return;
        }

        List<Path> files = new ArrayList<>();

        try (Stream<Path> stream = Files.list(assetsFolder)) {
            stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString()
                            .toLowerCase(Locale.ROOT).endsWith(".txt"))
                    .sorted(Comparator.comparing(path ->
                            path.getFileName().toString()))
                    .forEach(files::add);
        } catch (IOException e) {
            System.out.println("Khata dar kh undan folder assets: "
                    + e.getMessage());
            return;
        }

        if (files.isEmpty()) {
            System.out.println("Hich file txt peyda nashod.");
            return;
        }

        System.out.println("Tedad file haye peyda shode: " + files.size());
        System.out.println("Tahlil chand resmani shoroo shod...\n");

        FileStats total = new FileStats();
        ExecutorService executor =
                Executors.newFixedThreadPool(files.size());

        try {
            List<Future<FileStats>> results = new ArrayList<>();

            for (Path file : files) {
                results.add(executor.submit(() -> analyzeFile(file)));
            }

            for (Future<FileStats> result : results) {
                total.merge(result.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Amaliyat motevaghef shod.");
            return;
        } catch (ExecutionException e) {
            System.out.println("Khata dar tahlil file: " + e.getCause());
            return;
        } finally {
            executor.shutdown();
        }

        System.out.println("\nTahlil hame file ha ba movafaghiat tamam shod.");

        if (total.totalWords == 0) {
            System.out.println("Hich kalamei peyda nashod.");
            return;
        }

        double averageLength =
                (double) total.totalCharacters / total.totalWords;

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                printMenu();

                if (!scanner.hasNextInt()) {
                    System.out.println("Lotfan yek adad entekhab konid.");
                    scanner.next();
                    continue;
                }

                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        System.out.println("Tedad kalamate gheyr tekrar: "
                                + total.uniqueWords.size());
                        break;

                    case 2:
                        System.out.println("Toolani tarin kalame: "
                                + total.longestWord);
                        System.out.println("Tool kalame: "
                                + total.longestWord.length());
                        break;

                    case 3:
                        System.out.println("Kootah tarin kalame: "
                                + total.shortestWord);
                        System.out.println("Tool kalame: "
                                + total.shortestWord.length());
                        break;

                    case 4:
                        System.out.printf(Locale.US,
                                "Miangin tool kalamat: %.2f%n",
                                averageLength);
                        break;

                    case 5:
                        System.out.println("Tedad kalamate gheyr tekrar: "
                                + total.uniqueWords.size());
                        System.out.println("Toolani tarin kalame: "
                                + total.longestWord + " ("
                                + total.longestWord.length() + ")");
                        System.out.println("Kootah tarin kalame: "
                                + total.shortestWord + " ("
                                + total.shortestWord.length() + ")");
                        System.out.printf(Locale.US,
                                "Miangin tool kalamat: %.2f%n",
                                averageLength);
                        break;

                    case 0:
                        running = false;
                        System.out.println("Khorooj az barname.");
                        break;

                    default:
                        System.out.println("Entekhab namotabar ast.");
                }
            }
        }
    }
}
