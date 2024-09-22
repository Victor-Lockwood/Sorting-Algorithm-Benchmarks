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

    static HashMap<String, StockRecord> stockRecordHashMap = new HashMap<>();
    static HashMap<Integer, DateRecord> dateRecordHashMap = new HashMap<>();

    /**
     * Loads data from CSVs into StockRecord and DateRecord objects.
     */
    public static void loadData() throws IOException {
        //List<StockRecord> stockRecords = new ArrayList<>();

        System.out.println("*** LOADING FORBES DATA ***");
        loadCsvs(getCsvNames(FORBES_PATH), FORBES_PATH, FORBES_ID, isVerbose, -1);

        System.out.println("*** LOADING NASDAQ DATA ***");
        loadCsvs(getCsvNames(NASDAQ_PATH), NASDAQ_PATH, NASDAQ_ID, isVerbose, -1);

        System.out.println("*** LOADING NYSE DATA ***");
        loadCsvs(getCsvNames(NYSE_PATH), NYSE_PATH, NYSE_ID, isVerbose, -1);

        System.out.println("*** LOADING SP500 DATA ***");
        loadCsvs(getCsvNames(SP500_PATH), SP500_PATH, SP500_ID, isVerbose, -1);

        System.out.println("Data load completed.  Loaded " + dateRecordHashMap.size() + " records.");

        OutputHandler.dumpImportedOutput(stockRecordHashMap.values().toArray(new StockRecord[0]));
    }

    /**
     * We don't need everything for testing.
     * @throws IOException Sometimes the data might be goofy.
     */
    public static void loadSubset() throws IOException {
        loadCsvs(getCsvNames(SP500_PATH), SP500_PATH, SP500_ID, isVerbose, DEBUG_ARRAY_SIZE);
    }

    /**
     * Load the data from the CSV of a given market into StockRecord objects, ignoring duplicates and errors due to formatting.
     * @param csvList The list of the names of CSVs for the given market.
     * @param directoryPath The path to the directory holding the CSVs.
     * @param marketId The market of the stocks being processed.
     * @return A list of the loaded StockRecord objects for the given market loaded from the CSV.
     */
    // TODO: Calculate averages after full data load and save to a file.
    public static void loadCsvs(List<String> csvList, String directoryPath, String marketId, boolean verbose, int upperBound) throws IOException {

        for(String csv: csvList) {

            //Strip out the .csv extension to get the ticker name.
            String ticker = csv.substring(0, csv.indexOf("."));

            //Make a new StockRecord object if one doesn't exist, otherwise get it from the hashmap.
            StockRecord stockRecord = new StockRecord(ticker, marketId);
            if(stockRecordHashMap.containsKey(stockRecord.getHashKey())) {
                stockRecord = stockRecordHashMap.get(stockRecord.getHashKey());
            } else {
                stockRecordHashMap.put(stockRecord.getHashKey(), stockRecord);
            }

            //Grab all the lines from the CSV file
            //Snagged from here: https://www.baeldung.com/java-csv-file-array
            try(BufferedReader reader = Files.newBufferedReader(Paths.get(directoryPath +csv))) {

                String line = "";
                int lineCount = -1;
                while((line = reader.readLine()) != null) {
                    lineCount++;
                    if(lineCount == 0) continue;

                    List<String> contents = Arrays.asList(line.split(","));
                    //Malformed line
                    if(contents.size() != 7) {
                        if(isVerbose) {
                            System.out.println("Malformed line.  Throwing out record: " + line);
                            System.out.println("Ticker: " + ticker + "\nMarket ID: " + marketId);
                        }
                        continue;
                    }


                    StockLine stockLine;

                    try {
                        stockLine = new StockLine(
                                contents.get(0),
                                Double.parseDouble(contents.get(1)),
                                Double.parseDouble(contents.get(2)),
                                Double.parseDouble(contents.get(3)),
                                Double.parseDouble(contents.get(4)),
                                Double.parseDouble(contents.get(5)),
                                Double.parseDouble(contents.get(6))
                        );

                        if(stockLine.getNumericalDate() == -1) {
                            throw new MalformedDateException("Date was malformed.");
                        }
                    } catch (Exception e) {

                        //Someone put something stupid in the sheet, and we don't care about it.

                        if(isVerbose) {
                            System.out.println("Failed on " + ticker + " record in " + directoryPath);
                            System.out.println(e.getMessage());
                            System.out.println(line);
                            System.out.println(csv);
                            System.out.println("Throwing record out.");
                        }

                        continue;
                    }

                    //Update the aggregate stock record
                    stockRecord.updateAggregates(stockLine);

                    DateRecord dateRecord = new DateRecord(stockLine.getStringDate());

                    //See if a date record already exists for this date, and if not add it to the hashmap.
                    if(dateRecordHashMap.containsKey(dateRecord.getNumericalDate())) {
                        dateRecord = dateRecordHashMap.get(dateRecord.getNumericalDate());
                    } else {
                        dateRecordHashMap.put(dateRecord.getNumericalDate(), dateRecord);
                    }

                    dateRecord.stockRecords.add(stockRecord);
                }

                reader.close();

                if(verbose) {
                    System.out.println("Ticker: " + ticker + "\n" +
                            "Date range: " + stockRecord.getFirstSeenDate() + " - " + stockRecord.getLastSeenDate() + "\n" +
                            "Times seen: " + stockRecord.getTotalDaysSeen() + "\n" +
                            "Lowest value: " + stockRecord.getMinLow() + "\n" +
                            "Highest value: " + stockRecord.getMaxHigh() + "\n" +
                            "Average volume: " + stockRecord.getAverageVolume() + "\n");
                }

            }

        }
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


        if(isDebug) {
            System.out.println("** DEBUG MODE - LOADING FIRST " + DEBUG_ARRAY_SIZE + " OF SP500 RECORDS ONLY **");
            loadSubset();
        } else {
            loadData();
        }

        DateRecord[] recordsArray = dateRecordHashMap.values().toArray(new DateRecord[0]);
        DateRecord[] recordsArray10000 = Arrays.copyOfRange(recordsArray, 0, 10000);
        DateRecord[] recordsArray1000 = Arrays.copyOfRange(recordsArray, 0, 1000);
        DateRecord[] recordsArray100 = Arrays.copyOfRange(recordsArray, 0, 100);

        Sorting.QuickSortAllCases(recordsArray, "full");
        Sorting.QuickSortAllCases(recordsArray10000, "10k");
        Sorting.QuickSortAllCases(recordsArray1000, "1k");
        Sorting.QuickSortAllCases(recordsArray100, "100");

        Sorting.MergeSortAllCases(recordsArray, "full");
        Sorting.MergeSortAllCases(recordsArray10000, "10k");
        Sorting.MergeSortAllCases(recordsArray1000, "1k");
        Sorting.MergeSortAllCases(recordsArray100, "100");

        Sorting.InsertionSortAllCases(recordsArray, "full");
        Sorting.InsertionSortAllCases(recordsArray10000, "10k");
        Sorting.InsertionSortAllCases(recordsArray1000, "1k");
        Sorting.InsertionSortAllCases(recordsArray100, "100");

        System.out.println("Finished all runs.");
    }
}