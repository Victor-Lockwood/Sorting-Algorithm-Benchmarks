import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

//Track memory usage: watch -n 5 free -m

public class Main {

    //Constants for market IDs and directory paths.  Make sure IDs match directory names.

    static final String FORBES_ID = "forbes2000";
    static final String FORBES_PATH = "stock_market_data//" + FORBES_ID + "//csv//";

    static final String NASDAQ_ID = "nasdaq";
    static final String NASDAQ_PATH = "stock_market_data//" + NASDAQ_ID + "//csv//";

    static final String NYSE_ID = "nyse";
    static final String NYSE_PATH = "stock_market_data//" + NYSE_ID + "//csv//";

    static final String SP500_ID = "sp500";
    static final String SP500_PATH = "stock_market_data//" + SP500_ID + "//csv//";

    /**
     * Holds the hashKey values of each StockRecord object.  Used to check for duplicates.
     */
    static HashSet<String> stockRecordHashSet = new HashSet<>();

    /**
     * Upperbound of our test array for debug purposes.
     */
    static final int DEBUG_ARRAY_SIZE = 5000;

    //** COMMANDLINE ARGS

    /**
     * Whether we're running in debug mode (load a subset of the full dataset).
     */
    static boolean isDebug = false;

    /**
     * Print extra statements.
     */
    static boolean isVerbose = false;

    /**
     * Loads data from CSVs into StockRecord objects.
     */
    public static List<StockRecord> loadData() throws IOException {
        List<StockRecord> stockRecords = new ArrayList<>();

        System.out.println("*** LOADING FORBES DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(FORBES_PATH), FORBES_PATH, FORBES_ID, isVerbose, -1));

        System.out.println("*** LOADING NASDAQ DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(NASDAQ_PATH), NASDAQ_PATH, NASDAQ_ID, isVerbose, -1));

        System.out.println("*** LOADING NYSE DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(NYSE_PATH), NYSE_PATH, NYSE_ID, isVerbose, -1));

        System.out.println("*** LOADING SP500 DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(SP500_PATH), SP500_PATH, SP500_ID, isVerbose, -1));

        System.out.println("Data load completed.  Loaded " + stockRecords.size() + " records.");

        return stockRecords;
    }

    /**
     * We don't need everything for testing.
     * @return An ArrayList of the loaded stocks.
     * @throws IOException Sometimes the data might be goofy.
     */
    public static List<StockRecord> loadSubset() throws IOException {
        return loadCsvs(getCsvNames(SP500_PATH), SP500_PATH, SP500_ID, isVerbose, DEBUG_ARRAY_SIZE);
    }

    /**
     * Load the data from the CSV of a given market into StockRecord objects, ignoring duplicates and errors due to formatting.
     * @param csvList The list of the names of CSVs for the given market.
     * @param directoryPath The path to the directory holding the CSVs.
     * @param marketId The market of the stocks being processed.
     * @return A list of the loaded StockRecord objects for the given market loaded from the CSV.
     */
    public static List<StockRecord> loadCsvs(List<String> csvList, String directoryPath, String marketId, boolean verbose, int upperBound) throws IOException {
        List<StockRecord> stockRecords = new ArrayList<>();

        int recordCounter = 0;

        for(String csv: csvList) {

            //Strip out the .csv extension to get the ticker name.
            String ticker = csv.substring(0, csv.indexOf("."));
            List<List<String>> records;

            //Grab all the lines from the CSV file
            //Snagged from here: https://www.baeldung.com/java-csv-file-array
            try(BufferedReader reader = Files.newBufferedReader(Paths.get(directoryPath +csv))) {
                records = reader.lines()
                        .map(line -> Arrays.asList(line.split(",")))
                        .collect(Collectors.toList());
            }

            String highestDate = "";
            String lowestDate = "";
            double highestVal = -1;
            double lowestVal = -1;
            double volumeAggregate = 0;
            int counter = 0;

            //Get rid of header line
            records.remove(0);

            //Turn the strings into objects
            for(List<String> record: records) {
                //Missing columns, move on.
                if(record.size() < 7) continue;
                StockRecord stockRecord;

                try {
                    stockRecord = new StockRecord(
                            ticker,
                            record.get(0),
                            Double.parseDouble(record.get(1)),
                            Double.parseDouble(record.get(2)),
                            Double.parseDouble(record.get(3)),
                            Double.parseDouble(record.get(4)),
                            Double.parseDouble(record.get(5)),
                            Double.parseDouble(record.get(6)),
                            marketId
                    );

                    if(stockRecord.getDate() == -1) {
                        throw new MalformedDateException("Date was malformed.");
                    }
                } catch (Exception e) {

                    //Someone put something stupid in the sheet, and we don't care about it.

                    if(verbose) {

                        System.out.println("Failed on " + ticker + " record in " + directoryPath);
                        System.out.println(e.getMessage());
                        System.out.println(record);
                        System.out.println(csv);
                        System.out.println("Throwing record out.");
                    }

                    continue;
                }
                
                //Check for duplicate and add to list if none
                if(!stockRecordHashSet.contains(stockRecord.getHashKey())) {
                    stockRecords.add(stockRecord);
                    stockRecordHashSet.add(stockRecord.getHashKey());
                    counter++;
                    recordCounter++;
                    if(upperBound != -1 && recordCounter >= upperBound) return stockRecords;
                } else {
                    System.out.println("Duplicate record " + stockRecord.getHashKey() + " found.  Skipping.");
                    continue;
                }

                //TODO: See if we need to process this after the fact

                //Update lowest and highest dates if applicable
                if(lowestDate.isEmpty() || stockRecord.getDate() < StockRecord.intDateFromDateString(lowestDate)) {
                    lowestDate = record.get(0);
                } else if(highestDate.isEmpty() || stockRecord.getDate() > StockRecord.intDateFromDateString(highestDate)) {
                    highestDate = record.get(0);
                }

                //Update lowest and highest vals if applicable
                if(stockRecord.getLow() < lowestVal || lowestVal == -1) {
                    lowestVal = stockRecord.getLow();
                }
                if(stockRecord.getHigh() > highestVal || highestVal == -1) {
                    highestVal = stockRecord.getHigh();
                }

                volumeAggregate += stockRecord.getVolume();
            }

            double averageVolume = volumeAggregate / counter;

            if(verbose) {
                System.out.println("Ticker: " + ticker + "\n" +
                        "Date range: " + lowestDate + " - " + highestDate + "\n" +
                        "Lowest value: " + lowestVal + "\n" +
                        "Highest value: " + highestVal + "\n" +
                        "Average volume: " + averageVolume + "\n");
            }

        }

        return stockRecords;
    }


    /**
     * Get this list of CSV names in the given directory.
     * @param directoryPath Path to directory to list the files for.
     * @return The names of the CSVs in the directory.
     */
    //Code from here: https://www.baeldung.com/java-list-directory-files
    public static List<String> getCsvNames(String directoryPath) {
        return Stream.of(Objects.requireNonNull(new File(directoryPath).listFiles()))
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toList());
    }



    public static void main(String[] args) throws IOException {
        if(args.length > 0) {
            //Debug mode
            if(Objects.equals(args[0], "debug")) {
                isDebug = true;
            }

            //Verbose
            if(args.length > 1 && Objects.equals(args[1], "v")) {
                isVerbose = true;
            }
        }

        List<StockRecord> stockRecords;
        if(isDebug) {
            System.out.println("** DEBUG MODE - LOADING FIRST " + DEBUG_ARRAY_SIZE + " OF SP500 RECORDS ONLY **");
            stockRecords = loadSubset();

            System.out.println("RANDOMIZING");
            Collections.shuffle(stockRecords);

            //No fear, we can use this later after we've already sorted:
            // Collectons.shuffle(Arrays.asList(solutionArray));
            // https://stackoverflow.com/questions/1519736/random-shuffling-of-an-array
            StockRecord[] array = stockRecords.toArray(new StockRecord[0]);

            //Make sure we're not already in order.
            if(!Sorting.validateRecords(array)) {
                System.out.println("Records not in order.  Randomization succeeded.");
            } else {
                System.out.println("Records already in order. Randomization failed.");
            }


            System.out.println("\n** INSERTION SORT **");
            // Randomized array for insertion sort
            Sorting.InsertionSort(array);
            System.out.println("Insertion sort complete.");

            if(Sorting.validateRecords(array)) {
                System.out.println("Sort validation successful.");
            } else {
                System.out.println("Sort validation failed.");
            }

            // Already sorted array for insertion sort
            System.out.println("\nRunning insertion sort on already sorted list.");
            Sorting.InsertionSort(array);
            System.out.println("Insertion sort complete.");

            if(Sorting.validateRecords(array)) {
                System.out.println("Sort validation successful.");
            } else {
                System.out.println("Sort validation failed.");
            }

            // Reversed list
            Collections.reverse(Arrays.asList(array));
            if(Sorting.validateRecordsReversed(array)) {
                System.out.println("Array is reversed.");
            } else {
                System.out.println("Array is not reversed. Failure.");
            }

            System.out.println("\nRunning insertion sort on reversed list.");
            Sorting.InsertionSort(array);
            System.out.println("Insertion sort complete.");

            if(Sorting.validateRecords(array)) {
                System.out.println("Sort validation successful.");
            } else {
                System.out.println("Sort validation failed.");
            }

        } else {
            stockRecords = loadData();
        }

    }
}