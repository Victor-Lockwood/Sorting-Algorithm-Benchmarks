import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

//Need insertion sort, quick sort, and some other sort
public class Sorting {

    /**
     * The one, the only, merge sort!  Splits an array down into smaller and smaller subarrays until it's down to
     * individual elements.  Merge those two elements in sorted order, then pop back up and merges the sorted arrays
     * until everything is fully sorted.
     * @param records Array to be processed.
     * @param workingArray The array used for intermediate sorting operations.
     * @param low The beginning of the array/subarray to be processed.
     * @param high The last position of the subarray to be processed.
     */
    // Followed code here: https://www.tutorialspoint.com/data_structures_algorithms/merge_sort_algorithm.htm
    // I followed only the pseudocode originally and made copies of subarrays, but the sample code
    // seems to be more space efficient.  Hopefully mine is a little more readable than the example there.
    public static void mergeSort(DateRecord[] records, DateRecord[] workingArray, int low, int high) {

        //Hit a single element, return
        if(low >= high) return;

        // Grab the new middle
        int middle = (low + high) / 2;

        //Call mergeSort again for two halves of the given range of the array
        mergeSort(records, workingArray, low, middle);
        mergeSort(records, workingArray, middle + 1, high);

        //Now do the actual merging
        merge(records, workingArray, low, middle, high);
    }

    public static long timedMergeSort(DateRecord[] records, DateRecord[] workingArray) {
        long startTime = System.nanoTime();
        Sorting.mergeSort(records, workingArray, 0 , records.length - 1);
        return System.nanoTime() - startTime;
    }

    /**
     * The actual merging happens here.  Take our two subarrays (marked by positions "low", "middle" and "high"
     * and put them in sorted order in the result array.  Then, copy the elements of the results array
     * from low to high into the original array.
     * @param records The original array for sorting.
     * @param resultRecords Array used for intermediate sorting.
     * @param low The low array index we're working with.
     * @param middle The middle array index of the subarray we're working with.
     * @param high The highest index of the subarray we're working with.
     */
    public static void merge(DateRecord[] records, DateRecord[] resultRecords, int low, int middle, int high) {

        int half1Iterator = low;
        int half2Iterator = middle + 1;
        int combinedListIterator = low;

        //Loop through and compare the elements
        while(half1Iterator <= middle && half2Iterator <= high) {
            if(records[half1Iterator].getNumericalDate() <= records[half2Iterator].getNumericalDate()) {
                resultRecords[combinedListIterator] = records[half1Iterator];

                //Moved out half1 element, bump up the iterators for that
                half1Iterator++;
            } else {
                resultRecords[combinedListIterator] = records[half2Iterator];

                //Moved out half2 element, bump up the iterators for that
                half2Iterator++;
            }

            //No matter what we used this guy, so bump him up out here
            combinedListIterator++;
        }

        //One of the lists has been totally added, handle whichever the other is
        while(half1Iterator <= middle) {
            resultRecords[combinedListIterator] = records[half1Iterator];

            half1Iterator++;
            combinedListIterator++;
        }

        while(half2Iterator <= high) {
            resultRecords[combinedListIterator] = records[half2Iterator];

            half2Iterator++;
            combinedListIterator++;
        }

        //Copy the sorted elements into the original array
        for(combinedListIterator = low; combinedListIterator <= high; combinedListIterator++) {
            records[combinedListIterator] = resultRecords[combinedListIterator];
        }
    }

    /**
     * The one and only quick sort!  Most of the work happens over in partition(StockRecord[], int, int).  Takes an array, picks a random pivot to compare
     * elements to, then partitions around such that everything before the pivot is less than it and everything
     * after it is greater than it.  Send back the bound of the lower half of the array to the pivot then run quicksort again on the upper and lower
     * halves of the array around that pivot until everything's sorted.
     * @param records Array of StockRecord objects to sort.
     * @param startPosition The start of the portion of the array being sorted.
     * @param endPosition The last position of the portion of the array being sorted.
     */
    public static void quickSort(DateRecord[] records, int startPosition, int endPosition, Random random) {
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
     * Return the elapsed time of a quicksort run.
     * @param records
     * @param random
     * @return
     */
    public static long timedQuicksort(DateRecord[] records, Random random) {
        long startTime = System.nanoTime();
        Sorting.quickSort(records, 0, records.length - 1, random);
        return System.nanoTime() - startTime;
    }

    /**
     * Followed the pseudocode here as a base: <a href="https://www.tutorialspoint.com/quicksort-using-random-pivoting">...</a>
     * Picks a random pivot, then puts everything less than it before the pivot and everything greater than it after the pivot.
     * @param records The StockRecords to sort.
     * @param startPosition The portion of the array to start at
     * @param endPosition The portion of the array to end at,
     */
    public static int partition(DateRecord[] records, int startPosition, int endPosition, Random random) {
        // Pick a random pivot and stick it in the endPosition
        pickRandomPivot(records, startPosition, endPosition, random);

        // Grab the new pivot
        DateRecord pivot = records[endPosition];

        // This will move up every time we make a swap around the pivot.
        // This marks the boundary between everything less than the pivot and the pivot
        int lowerBoundMarker = startPosition;

        // Iterate through, checking the dates of the current StockRecord against the pivot
        // If our current record has a lower or the same date, swap the current element with the
        // one against the lower boundary and then shift the lower boundary up.
        for(int loopPosition = startPosition; loopPosition < endPosition; loopPosition++) {
            if(records[loopPosition].getNumericalDate() <= pivot.getNumericalDate()) {
                swap(records, loopPosition, lowerBoundMarker);
                ++lowerBoundMarker;
            }
        }

        // Swap the lower boundary element with the last element
        swap(records, lowerBoundMarker, endPosition);

        return lowerBoundMarker;
    }

    /**Pick a number between startPosition and endPosition.
     * @param records The array being dealt with.
     * @param startPosition The starting position of the section of the array we're dealing with.
     * @param endPosition The last position of the section of the array we're dealing with.
     * @param random The random generator, passed down all the way through so we don't keep regenerating one.
     */
    //https://stackoverflow.com/questions/5887709/getting-random-numbers-in-java
    private static void pickRandomPivot(DateRecord[] records, int startPosition, int endPosition, Random random) {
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
    private static void swap(DateRecord[] records, int pos1, int pos2) {
        DateRecord temp = records[pos1];
        records[pos1] = records[pos2];
        records[pos2] = temp;
    }

    /**
     * The one and only insertion sort!
     * @param records StockRecords to sort.
     */
    public static void insertionSort(DateRecord[] records) {
        //That way we don't call this every time in the loop
        int size = records.length;

        //Count up...
        for(int i = 1; i < size; i++) {
            //... now count down
            for(int j = i - 1; j >= 0; j--) {
                //Compare date of the record in slot j with the record in slot j + 1
                if(records[j].getNumericalDate() > records[j + 1].getNumericalDate()) {
                    //If slot j's record is greater, swap with slot j + 1's record
                    swap(records, j, j + 1);
                }
            }
        }
    }

    /**
     * Run insertion sort and get the time taken to run.
     * @param records DateRecord objects to sort.
     * @return The time elapsed.
     */
    public static long timedInsertionSort(DateRecord[] records) {
        long startTime = System.nanoTime();
        Sorting.insertionSort(records);
        return System.nanoTime() - startTime;
    }

    /**
     * Run QuickSort on randomized, sorted and reversed lists.
     * @param records DateRecord objects to be sorted.
     */
    public static void MergeSortAllCases(DateRecord[] records, String trial, int numberOfRuns) throws IOException {
        System.out.println("\n** MERGE SORT - " + trial + " **");

        // Randomized array for insertion sort

        System.out.println("Running on randomized data - full set.");

        DateRecord[] workingArray = new DateRecord[records.length];
        long aggregateTime = 0;
        int lastPosition = records.length - 1;

        for(int i = 0; i < numberOfRuns; i++) {
            Collections.shuffle(Arrays.asList(records));
            for(int j = 0; j <= lastPosition; j++) workingArray[i] = null;

            aggregateTime += timedMergeSort(records, workingArray);
        }

        System.out.println("Merge sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }
        OutputHandler.dumpSortedOutput(records, "MergeSort", "randomized-" + numberOfRuns + "runs", ((double) aggregateTime / numberOfRuns));

        // Already sorted array for merge sort
        System.out.println("\nRunning merge sort on already sorted list.");

        aggregateTime = 0;
        for(int i = 0; i< numberOfRuns; i++) {
            for(int j = 0; j <= lastPosition; j++) workingArray[i] = null;

            aggregateTime += timedMergeSort(records, workingArray);
        }

        System.out.println("Merge sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }
        OutputHandler.dumpSortedOutput(records, "MergeSort", "sorted-" + numberOfRuns + "runs", (double) (aggregateTime / numberOfRuns));

        // Reversed list


        System.out.println("\nRunning quick sort on reversed list.");

        aggregateTime = 0;

        for(int i = 0; i < numberOfRuns; i++) {
            for(int j = 0; j <= lastPosition; j++) workingArray[i] = null;

            Collections.reverse(Arrays.asList(records));
            aggregateTime += timedMergeSort(records, workingArray);
        }

        System.out.println("Merge sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }
        OutputHandler.dumpSortedOutput(records, "MergeSort", "reversed-" + numberOfRuns + "runs", (double) (aggregateTime/numberOfRuns));
    }

    /**
     * Run QuickSort on randomized, sorted and reversed lists.
     * @param records DateRecord objects to be sorted.
     */
    public static void QuickSortAllCases(DateRecord[] records, String trial, int numberOfRuns) throws IOException {
        System.out.println("\n** QUICK SORT - " + trial + " **");

        // Randomized array for insertion sort

        long startTime;
        long aggregateTime = 0;

        int lastPosition = records.length - 1;;
        Random random = new Random();

        for(int i = 0; i < numberOfRuns; i++) {
            Collections.shuffle(Arrays.asList(records));

            System.out.println("Running on randomized data - full set.");

            aggregateTime += timedQuicksort(records, random);

        }
        System.out.println("Quick sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        OutputHandler.dumpSortedOutput(records, "QuickSort", "randomized-" + numberOfRuns + "runs", ((double) aggregateTime / numberOfRuns));
        aggregateTime = 0;

        // Already sorted array for quick sort
        System.out.println("\nRunning quick sort on already sorted list.");

        for(int i = 0; i < numberOfRuns; i++) {
            aggregateTime += timedQuicksort(records, random);
        }

        System.out.println("Quick sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        OutputHandler.dumpSortedOutput(records, "QuickSort", "sorted-" + numberOfRuns + "runs", (aggregateTime / numberOfRuns));

        // Reversed list
        aggregateTime = 0;

        System.out.println("\nRunning quick sort on reversed list.");
        for(int i = 0; i<numberOfRuns; i++) {
            Collections.reverse(Arrays.asList(records));
            aggregateTime += timedQuicksort(records, random);
        }

        System.out.println("Quick sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        OutputHandler.dumpSortedOutput(records, "QuickSort", "reversed-" + numberOfRuns + "runs", ((double) aggregateTime / numberOfRuns));
    }

    /**
     * Run InsertionSort on randomized, sorted and reversed lists.
     * @param records StockRecord objects to be sorted.
     */
    public static void InsertionSortAllCases(DateRecord[] records, String trial, int numberOfRuns) throws IOException {
        System.out.println("\n** INSERTION SORT - " + trial + " **");

        // Randomized array for insertion sort

        long aggregateTime = 0;

        System.out.println("Running on randomized data - full set.");
        for(int i = 0; i < numberOfRuns; i++) {
            Collections.shuffle(Arrays.asList(records));
            aggregateTime += Sorting.timedInsertionSort(records);

        }
        System.out.println("Insertion sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        OutputHandler.dumpSortedOutput(records, "InsertionSort", "randomized-" + numberOfRuns + "runs", ((double) aggregateTime / numberOfRuns));

        // Already sorted array for insertion sort
        System.out.println("\nRunning insertion sort on already sorted list.");

        aggregateTime = 0;

        for(int i = 0; i < numberOfRuns; i++) {
            aggregateTime += timedInsertionSort(records);
        }

        System.out.println("Insertion sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        OutputHandler.dumpSortedOutput(records, "InsertionSort", "presorted-" + numberOfRuns + "runs", ((double) aggregateTime / numberOfRuns));

        // Reversed list
        aggregateTime = 0;
        System.out.println("\nRunning insertion sort on reversed list.");

        for(int i = 0; i < numberOfRuns; i++) {
            Collections.reverse(Arrays.asList(records));
            aggregateTime += timedInsertionSort(records);

        }

        System.out.println("Insertion sort complete.");

        if(Sorting.validateRecords(records)) {
            System.out.println("Sort validation successful.");
        } else {
            System.out.println("Sort validation failed.");
        }

        OutputHandler.dumpSortedOutput(records, "InsertionSort", "reversed-" + numberOfRuns + "runs", ((double) aggregateTime / numberOfRuns));
    }

    /**
     * Make sure everything's actually sorted.
     * @param records Records to validate.
     */
    public static boolean validateRecords(DateRecord[] records) {
        int size = records.length;

        for(int i = 0; i < size - 1; i++) {
            if(records[i].getNumericalDate() > records[i + 1].getNumericalDate())
                return false;
        }

        return true;
    }
}
