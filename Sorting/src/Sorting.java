import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

//Need insertion sort, quick sort, and some other sort
public class Sorting {

    /**
     * The one and only quick sort!  Most of the work happens over in partition(StockRecord[], int, int).
     * @param records Array of StockRecord objects to sort.
     * @param startPosition The start of the portion of the array being sorted.
     * @param endPosition The last position of the portion of the array being sorted.
     */
    public static void quickSort(StockRecord[] records, int startPosition, int endPosition, Random random) {
        if(startPosition < endPosition) {
            // Partition the array
            int boundaryPosition = partition(records, startPosition, endPosition, random);

            // Run quickSort on the lower half of the array (all values less than the pivot selected in partition)
            quickSort(records, startPosition, boundaryPosition - 1, random);

            // Run quickSort on the upper half of the array (all values greater than the pivot selected in partition)
            quickSort(records, boundaryPosition + 1, endPosition, random);
        }
    }

    /**
     * Followed the pseudocode here as a base: <a href="https://www.tutorialspoint.com/quicksort-using-random-pivoting">...</a>
     * This version picks a random pivot.
     * @param records The StockRecords to sort.
     * @param startPosition The portion of the array to start at
     * @param endPosition The portion of the array to end at,
     */
    public static int partition(StockRecord[] records, int startPosition, int endPosition, Random random) {
        // Pick a random pivot and stick it in the endPosition
        pickRandomPivot(records, startPosition, endPosition, random);

        // Grab the new pivot
        StockRecord pivot = records[endPosition];

        // This will move up every time we make a swap around the pivot.
        // This marks the boundary between everything less than the pivot and the pivot
        int lowerBoundMarker = startPosition;

        // Iterate through, checking the dates of the current StockRecord against the pivot
        // If our current record has a lower or the same date, swap the current element with the
        // one against the lower boundary and then shift the lower boundary up.
        for(int loopPosition = startPosition; loopPosition < endPosition; loopPosition++) {
            if(records[loopPosition].getDate() <= pivot.getDate()) {
                swap(records, loopPosition, lowerBoundMarker);
                ++lowerBoundMarker;
            }
        }

        // Swap the lower boundary element with the last element
        swap(records, lowerBoundMarker, endPosition);

        return lowerBoundMarker;
    }

    //Pick a number between startPosition and endPosition.
    //https://stackoverflow.com/questions/5887709/getting-random-numbers-in-java
    private static void pickRandomPivot(StockRecord[] records, int startPosition, int endPosition, Random random) {
        //int newPivotPosition = (int)(Math.random() * (startPosition + endPosition));
        int newPivotPosition = random.nextInt((endPosition - startPosition) + 1) + startPosition;

        //Swap the new pivot element with the element at endPosition
        swap(records, newPivotPosition, endPosition);
    }

    /**
     * Swap the records in the given positions.
     * @param records StockRecord array.
     * @param pos1 Position of first element to swap.
     * @param pos2 Position of second element to swap.
     */
    private static void swap(StockRecord[] records, int pos1, int pos2) {
        StockRecord temp = records[pos1];
        records[pos1] = records[pos2];
        records[pos2] = temp;
    }

    /**
     * The one and only insertion sort!
     * @param records StockRecords to sort.
     */
    public static void insertionSort(StockRecord[] records) {
        //That way we don't call this every time in the loop
        int size = records.length;

        //Count up...
        for(int i = 1; i < size; i++) {
            //... now count down
            for(int j = i - 1; j >= 0; j--) {
                //Compare date of the record in slot j with the record in slot j + 1
                if(records[j].getDate() > records[j + 1].getDate()) {
                    //If slot j's record is greater, swap with slot j + 1's record
                    StockRecord temp = records[j];
                    records[j] = records[j + 1];
                    records[j + 1] = temp;
                }
            }
        }
    }

    /**
     * Run InsertionSort on randomized, sorted and reversed lists.
     * @param records StockRecord objects to be sorted.
     */
    //TODO: Output results to file, format is DD/MM/YYYY (Ticker, MarketID), ...
    public static void InsertionSortAllCases(StockRecord[] records) {
        System.out.println("\n** INSERTION SORT **");

        // Randomized array for insertion sort
        Collections.shuffle(Arrays.asList(records));

        System.out.println("Running on randomized data.");

        long startTime = System.nanoTime();
        Sorting.insertionSort(records);
        long elapsed = System.nanoTime() - startTime;
        double inSeconds = (double) elapsed / (Math.pow(10,9));
        System.out.println("Insertion sort took " + inSeconds + " seconds (" + elapsed + " nanoseconds).");

        System.out.println("Insertion sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        // Already sorted array for insertion sort
        System.out.println("\nRunning insertion sort on already sorted list.");

        startTime = System.nanoTime();
        Sorting.insertionSort(records);
        elapsed = System.nanoTime() - startTime;
        inSeconds = (double) elapsed / (Math.pow(10,9));
        System.out.println("Insertion sort took " + inSeconds + " seconds (" + elapsed + " nanoseconds).");

        System.out.println("Insertion sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        // Reversed list
        Collections.reverse(Arrays.asList(records));

        System.out.println("\nRunning insertion sort on reversed list.");

        startTime = System.nanoTime();
        Sorting.insertionSort(records);
        elapsed = System.nanoTime() - startTime;
        inSeconds = (double) elapsed / (Math.pow(10,9));
        System.out.println("Insertion sort took " + inSeconds + " seconds (" + elapsed + " nanoseconds).");

        System.out.println("Insertion sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }
    }

    /**
     * Make sure everything's actually sorted.
     * @param records Records to validate.
     */
    public static boolean validateRecords(StockRecord[] records) {
        int size = records.length;

        for(int i = 0; i < size - 1; i++) {
            if(records[i].getDate() > records[i + 1].getDate())
                return false;
        }

        return true;
    }

    /**
     * Make sure everything's in reverse order
     * @param records Records to validate.
     */
    public static boolean validateRecordsReversed(StockRecord[] records) {
        int size = records.length;

        for(int i = 0; i < size - 1; i++) {
            if(records[i].getDate() < records[i + 1].getDate())
                return false;
        }

        return true;
    }
}
