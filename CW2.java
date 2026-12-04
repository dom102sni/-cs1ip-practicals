
import java.io.*;
import java.util.*;

public class CW2 {

    public static void main(String[] args) throws IOException {

        // Main method for local testing.
        // The coursework autograder calls the methods directly.

    }

    // ==========================================
    // 1. CARD COMPARE
    // ==========================================

    static int cardCompare(String card1, String card2) {

        String card1Value = card1.substring(0, card1.length() - 1);
        char card1Suit = card1.charAt(card1.length() - 1);

        String card2Value = card2.substring(0, card2.length() - 1);
        char card2Suit = card2.charAt(card2.length() - 1);

        int suit1Value = 0;
        int suit2Value = 0;

        if (card1Suit == 'H') {
            suit1Value = 1;
        } else if (card1Suit == 'C') {
            suit1Value = 2;
        } else if (card1Suit == 'D') {
            suit1Value = 3;
        } else if (card1Suit == 'S') {
            suit1Value = 4;
        }

        if (card2Suit == 'H') {
            suit2Value = 1;
        } else if (card2Suit == 'C') {
            suit2Value = 2;
        } else if (card2Suit == 'D') {
            suit2Value = 3;
        } else if (card2Suit == 'S') {
            suit2Value = 4;
        }

        if (suit1Value < suit2Value) {
            return -1;
        } else if (suit1Value > suit2Value) {
            return 1;
        }

        int rank1 = Integer.parseInt(card1Value);
        int rank2 = Integer.parseInt(card2Value);

        if (rank1 < rank2) {
            return -1;
        } else if (rank1 > rank2) {
            return 1;
        }

        return 0;
    }


    // ==========================================
    // 2. BINARY SEARCH
    // ==========================================

    static int binarySearch(String filename, String card) throws IOException {

        ArrayList<String> cards = readCards(filename);

        int low = 0;
        int high = cards.size() - 1;

        while (low <= high) {

            int mid = (low + high) / 2;

            int result = cardCompare(cards.get(mid), card);

            if (result == 0) {
                return mid;
            } else if (result < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return -1;
    }


    // ==========================================
    // 3. BUBBLE SORT
    // ==========================================

    static ArrayList<String> bubbleSort(String filename) throws IOException {

        ArrayList<String> cards = readCards(filename);

        for (int i = 0; i < cards.size() - 1; i++) {

            for (int j = 0; j < cards.size() - i - 1; j++) {

                if (cardCompare(cards.get(j), cards.get(j + 1)) > 0) {

                    String temp = cards.get(j);

                    cards.set(j, cards.get(j + 1));

                    cards.set(j + 1, temp);
                }
            }
        }

        return cards;
    }


    // ==========================================
    // 4. MERGE SORT
    // ==========================================

    static ArrayList<String> mergeSort(String filename) throws IOException {

        ArrayList<String> cards = readCards(filename);

        return mergeSortRecursive(cards);
    }


    static ArrayList<String> mergeSortRecursive(ArrayList<String> cards) {

        if (cards.size() <= 1) {
            return cards;
        }

        int middle = cards.size() / 2;

        ArrayList<String> left = new ArrayList<>(
            cards.subList(0, middle)
        );

        ArrayList<String> right = new ArrayList<>(
            cards.subList(middle, cards.size())
        );

        left = mergeSortRecursive(left);
        right = mergeSortRecursive(right);

        return merge(left, right);
    }


    static ArrayList<String> merge(
        ArrayList<String> left,
        ArrayList<String> right
    ) {

        ArrayList<String> result = new ArrayList<>();

        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {

            if (cardCompare(left.get(i), right.get(j)) <= 0) {

                result.add(left.get(i));
                i++;

            } else {

                result.add(right.get(j));
                j++;
            }
        }

        while (i < left.size()) {
            result.add(left.get(i));
            i++;
        }

        while (j < right.size()) {
            result.add(right.get(j));
            j++;
        }

        return result;
    }


    // ==========================================
    // 5. SORT COMPARISON
    // ==========================================

    static void sortComparison(String[] filenames) throws IOException {

        double[] bubbleTimes = new double[filenames.length];
        double[] mergeTimes = new double[filenames.length];

        int[] sizes = new int[filenames.length];

        for (int i = 0; i < filenames.length; i++) {

            sizes[i] = readCards(filenames[i]).size();

            long startTime = System.nanoTime();

            bubbleSort(filenames[i]);

            long endTime = System.nanoTime();

            bubbleTimes[i] = (endTime - startTime) / 1_000_000.0;


            startTime = System.nanoTime();

            mergeSort(filenames[i]);

            endTime = System.nanoTime();

            mergeTimes[i] = (endTime - startTime) / 1_000_000.0;
        }

        try (PrintWriter writer = new PrintWriter(
            new FileWriter("sortComparison.csv"))) {

            writer.print(",");

            for (int i = 0; i < sizes.length; i++) {
                writer.print(" " + sizes[i]);

                if (i < sizes.length - 1) {
                    writer.print(",");
                }
            }

            writer.println();

            writer.print("bubbleSort");

            for (double time : bubbleTimes) {
                writer.printf(Locale.US, ", %.3f", time);
            }

            writer.println();

            writer.print("mergeSort");

            for (double time : mergeTimes) {
                writer.printf(Locale.US, ", %.3f", time);
            }

            writer.println();
        }
    }


    // ==========================================
    // SUPPORTING METHOD: READ CARDS FROM FILE
    // ==========================================

    static ArrayList<String> readCards(String filename) throws IOException {

        ArrayList<String> cards = new ArrayList<>();

        BufferedReader reader = new BufferedReader(
            new FileReader(filename)
        );

        String line;

        while ((line = reader.readLine()) != null) {

            if (!line.trim().isEmpty()) {
                cards.add(line.trim());
            }
        }

        reader.close();

        return cards;
    }

}
