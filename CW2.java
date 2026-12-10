import java.io.*;
import java.util.*;

public class CW2 {

    public static void main(String[] args) throws IOException {
        // Quick checks using the examples from the brief
        System.out.println(cardCompare("4H", "4H")); // 0
        System.out.println(cardCompare("4H", "3S")); // -1
        System.out.println(cardCompare("7C", "7D")); // -1
        System.out.println(cardCompare("4H", "3H")); // 1

        System.out.println(binarySearch("sorted10a.txt", "6C")); // 4
        System.out.println(binarySearch("sorted10b.txt", "5H")); // -1

        System.out.println(bubbleSort("unsorted10.txt"));
        System.out.println(mergeSort("unsorted10.txt"));

        sortComparison(new String[]{"unsorted10.txt", "unsorted1000.txt", "unsorted10000.txt"});
    }

    // ---------- 1. cardCompare ----------
    // Suit is compared first (H < C < D < S), then rank (1 < 2 < ... < 13).
    static int cardCompare(String card1, String card2) {
        String suitOrder = "HCDS";

        // The last character is the suit, everything before it is the rank
        int suit1 = suitOrder.indexOf(card1.charAt(card1.length() - 1));
        int suit2 = suitOrder.indexOf(card2.charAt(card2.length() - 1));
        int rank1 = Integer.parseInt(card1.substring(0, card1.length() - 1));
        int rank2 = Integer.parseInt(card2.substring(0, card2.length() - 1));

        if (suit1 < suit2) {
            return -1;
        }
        if (suit1 > suit2) {
            return 1;
        }
        if (rank1 < rank2) {
            return -1;
        }
        if (rank1 > rank2) {
            return 1;
        }
        return 0;
    }

    // ---------- 2. binarySearch ----------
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
                low = mid + 1;   // middle card is smaller, search the right half
            } else {
                high = mid - 1;  // middle card is bigger, search the left half
            }
        }
        return -1;
    }

    // ---------- 3. bubbleSort ----------
    static ArrayList<String> bubbleSort(String filename) throws IOException {
        ArrayList<String> cards = readCards(filename);
        int n = cards.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                // Swap neighbours that are in the wrong order
                if (cardCompare(cards.get(j), cards.get(j + 1)) > 0) {
                    String temp = cards.get(j);
                    cards.set(j, cards.get(j + 1));
                    cards.set(j + 1, temp);
                }
            }
        }
        return cards;
    }

    // ---------- 4. mergeSort ----------
    static ArrayList<String> mergeSort(String filename) throws IOException {
        return mergeSortList(readCards(filename));
    }

    // Splits the list in half, sorts each half, then merges them
    static ArrayList<String> mergeSortList(ArrayList<String> cards) {
        if (cards.size() <= 1) {
            return cards;
        }

        int middle = cards.size() / 2;
        ArrayList<String> left = mergeSortList(new ArrayList<>(cards.subList(0, middle)));
        ArrayList<String> right = mergeSortList(new ArrayList<>(cards.subList(middle, cards.size())));

        return merge(left, right);
    }

    // Combines two sorted lists into one sorted list
    static ArrayList<String> merge(ArrayList<String> left, ArrayList<String> right) {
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

        // One list is used up; copy whatever is left of the other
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

    // ---------- 5. sortComparison ----------
    // Writes sortComparison.csv in the format shown in the brief:
    // , 10, 1000, 10000
    // bubbleSort, 0, 61, 2034
    // mergeSort, 0, 1, 39
    static void sortComparison(String[] filenames) throws IOException {
        String sizeRow = "";
        String bubbleRow = "bubbleSort";
        String mergeRow = "mergeSort";

        for (String filename : filenames) {
            int size = readCards(filename).size();

            long start = System.nanoTime();
            bubbleSort(filename);
            long bubbleTime = (System.nanoTime() - start) / 1000000;

            start = System.nanoTime();
            mergeSort(filename);
            long mergeTime = (System.nanoTime() - start) / 1000000;

            sizeRow += ", " + size;
            bubbleRow += ", " + bubbleTime;
            mergeRow += ", " + mergeTime;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter("sortComparison.csv"))) {
            writer.println(sizeRow);
            writer.println(bubbleRow);
            writer.println(mergeRow);
        }
    }

    // ---------- Helper: read one card per line ----------
    static ArrayList<String> readCards(String filename) throws IOException {
        ArrayList<String> cards = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    cards.add(line);
                }
            }
        }
        return cards;
    }
}