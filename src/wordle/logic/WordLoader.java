package wordle.logic;

import java.io.*;
import java.util.*;

public class WordLoader {

    private static BufferedReader openResource(String path) throws IOException {
        // When running from a JAR the words are embedded as classpath resources
        InputStream is = WordLoader.class.getClassLoader().getResourceAsStream(path);
        if (is != null) {
            return new BufferedReader(new InputStreamReader(is));
        }

        // Fallback: plain file path (works when running from IntelliJ)
        return new BufferedReader(new FileReader(path));
    }

    public static Set<String> loadWords(String path) throws IOException {
        Set<String> words = new HashSet<>();
        try (BufferedReader reader = openResource(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim().toLowerCase();
                if (line.length() == 5 && line.matches("[a-z]+")) words.add(line);
            }
        }
        return words;
    }

    public static List<String> loadWordList(String path) throws IOException {
        List<String> words = new ArrayList<>();
        try (BufferedReader reader = openResource(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim().toLowerCase();
                if (line.length() == 5 && line.matches("[a-z]+")) words.add(line);
            }
        }
        return words;
    }
}
