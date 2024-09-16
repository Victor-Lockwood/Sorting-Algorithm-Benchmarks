import java.util.Arrays;
import java.util.Collections;
import java.util.List;

//Need insertion sort, quick sort, and some other sort
public class Sorting {

    /**
     * The one and only insertion sort!
     * @param records
     */
    public static void InsertionSort(StockRecord[] records) {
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
        Sorting.InsertionSort(records);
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
        Sorting.InsertionSort(records);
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
        Sorting.InsertionSort(records);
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
