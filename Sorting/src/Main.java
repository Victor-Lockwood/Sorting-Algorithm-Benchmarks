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
     * Loads data from CSVs into StockRecord objects.
     */
    public static List<StockRecord> loadData() throws IOException {
        List<StockRecord> stockRecords = new ArrayList<>();

        System.out.println("*** LOADING FORBES DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(FORBES_PATH), FORBES_PATH, FORBES_ID));

        System.out.println("*** LOADING NASDAQ DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(NASDAQ_PATH), NASDAQ_PATH, NASDAQ_ID));

        System.out.println("*** LOADING NYSE DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(NYSE_PATH), NYSE_PATH, NYSE_ID));

        System.out.println("*** LOADING SP500 DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(SP500_PATH), SP500_PATH, SP500_ID));

        return stockRecords;
    }

    /**
     * Load the data from the CSV of a given market into StockRecord objects, ignoring duplicates and errors due to formatting.
     * @param csvList The list of the names of CSVs for the given market.
     * @param directoryPath The path to the directory holding the CSVs.
     * @param marketId The market of the stocks being processed.
     * @return A list of the loaded StockRecord objects for the given market loaded from the CSV.
     */
    public static List<StockRecord> loadCsvs(List<String> csvList, String directoryPath, String marketId) throws IOException {
        List<StockRecord> stockRecords = new ArrayList<>();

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
                } catch (Exception e) {

                    //Someone put something stupid in the sheet, and we don't care about it.
                    System.out.println("Failed on " + ticker + " record in " + directoryPath);
                    System.out.println(record);
                    System.out.println(csv);
                    System.out.println("Throwing record out.");

                    continue;
                }


                //Check for duplicate and add to list if none
                if(!stockRecordHashSet.contains(stockRecord.getHashKey())) {
                    stockRecords.add(stockRecord);
                    stockRecordHashSet.add(stockRecord.getHashKey());
                    counter++;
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

            System.out.println("Ticker: " + ticker + "\n" +
                    "Date range: " + lowestDate + " - " + highestDate + "\n" +
                    "Lowest value: " + lowestVal + "\n" +
                    "Highest value: " + highestVal + "\n" +
                    "Average volume: " + averageVolume + "\n");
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
        List<StockRecord> stockRecords = loadData();

        System.out.println("Data load completed.  Loaded " + stockRecords.size() + " records.");
    }
}