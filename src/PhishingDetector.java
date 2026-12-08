import java.util.*;
import java.io.*;
import java.nio.file.*;

public class PhishingDetector {

    // Read CSV records, including quoted and multiline fields
    static List<Milestone2Demo.Email> loadCSV(String path)
            throws IOException {

        List<Milestone2Demo.Email> emails = new ArrayList<>();

        try (PushbackReader reader = new PushbackReader(
                Files.newBufferedReader(Path.of(path)), 1)) {

            List<String> row = new ArrayList<>();
            StringBuilder field = new StringBuilder();

            boolean quoted = false;
            boolean header = true;
            int ch;

            while ((ch = reader.read()) != -1) {

                if (ch == '"') {
                    if (quoted) {
                        int next = reader.read();

                        if (next == '"') {
                            field.append('"');
                        } else {
                            quoted = false;
                            if (next != -1) reader.unread(next);
                        }
                    } else {
                        quoted = true;
                    }

                } else if (ch == ',' && !quoted) {
                    row.add(field.toString());
                    field.setLength(0);

                } else if (ch == '\n' && !quoted) {
                    row.add(field.toString());

                    if (!header) addEmail(row, emails);
                    header = false;

                    row.clear();
                    field.setLength(0);

                } else if (ch != '\r' || quoted) {
                    field.append((char) ch);
                }
            }

            if (quoted) {
                throw new IOException("Unclosed CSV quotation");
            }

            if (!row.isEmpty() || field.length() > 0) {
                row.add(field.toString());
                if (!header) addEmail(row, emails);
            }
        }

        return emails;
    }

    static void addEmail(List<String> row,
                         List<Milestone2Demo.Email> emails)
            throws IOException {

        if (row.size() != 3) {
            throw new IOException("Invalid CSV record");
        }

        String text = row.get(0) + " " + row.get(1);
        String label = row.get(2).trim();

        if (!label.equals("0") && !label.equals("1")) {
            throw new IOException("Invalid email label");
        }

        emails.add(new Milestone2Demo.Email(
                label.equals("1"), text));
    }

    public static void main(String[] args)
            throws IOException {

        System.out.println("Loading training dataset...");
        List<Milestone2Demo.Email> train =
                loadCSV("data/train.csv");

        System.out.println("Loading testing dataset...");
        List<Milestone2Demo.Email> test =
                loadCSV("data/test.csv");

        System.out.println("Training emails: " + train.size());
        System.out.println("Testing emails: " + test.size());

        System.out.println("\nTraining Naive Bayes model...");

        long start = System.nanoTime();

        Milestone2Demo.Model model =
                new Milestone2Demo.Model(train);

        long end = System.nanoTime();

        System.out.println("Training completed!");

        System.out.printf("Training time: %.3f ms%n",
                (end - start) / 1_000_000.0);

        System.out.println("Vocabulary size: "
                + model.weights.get(0).size());

        System.out.println("\nEvaluating classifiers...");

        int bayesCorrect = 0;
        int keywordCorrect = 0;

        int bayesFP = 0;
        int keywordFP = 0;
        int legitimateCount = 0;

        for (Milestone2Demo.Email email : test) {

            String[] words = Milestone2Demo.tokens(email.text());

            boolean actual = email.phishing();
            boolean bayes = model.predictsPhishing(words);
            boolean keyword = Milestone2Demo.keywordPhishing(words);

            if (bayes == actual) bayesCorrect++;
            if (keyword == actual) keywordCorrect++;

            if (!actual) {
                legitimateCount++;

                if (bayes) bayesFP++;
                if (keyword) keywordFP++;
            }
        }

        System.out.println("\n--- Naive Bayes Results ---");

        System.out.printf("Accuracy: %.2f%%%n",
                100.0 * bayesCorrect / test.size());

        System.out.println("Correct predictions: " + bayesCorrect);
        System.out.println("False positives: " + bayesFP);

        System.out.printf("False positive rate: %.2f%%%n",
                100.0 * bayesFP / legitimateCount);

        System.out.println("\n--- Keyword Detection Results ---");

        System.out.printf("Accuracy: %.2f%%%n",
                100.0 * keywordCorrect / test.size());

        System.out.println("Correct predictions: " + keywordCorrect);
        System.out.println("False positives: " + keywordFP);

        System.out.printf("False positive rate: %.2f%%%n",
                100.0 * keywordFP / legitimateCount);

        System.out.println("\n--- Runtime Comparison ---");

    String[] pattern = {
        "team", "meeting", "agenda", "project"
    };

    for (int n : new int[]{100, 1000, 10000}) {

        String[] words = new String[n];

        Arrays.setAll(words,
                i -> pattern[i % pattern.length]);

        int repetitions = Math.max(1000, 1_000_000 / n);

        double bayes = Milestone2Demo.medianTiming(
                model::predictsPhishing, words, repetitions);

        double keyword = Milestone2Demo.medianTiming(
                Milestone2Demo::keywordPhishing,
                words, repetitions);

        System.out.println("\nInput size: " + n + " words");

        System.out.printf("Naive Bayes: %.3f microseconds%n",
                bayes);

        System.out.printf("Keyword Detection: %.3f microseconds%n",
                keyword);
    }
    }
}
