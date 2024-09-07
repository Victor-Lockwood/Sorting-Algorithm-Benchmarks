import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.List.of;

public class Main {

    static final String FORBES_ID = "forbes2000";
    static final String FORBES_PATH = "stock_market_data//" + FORBES_ID + "//csv//";

    static final String NASDAQ_ID = "nasdaq";
    static final String NASDAQ_PATH = "stock_market_data//" + NASDAQ_ID + "//csv//";

    static final String NYSE_ID = "nyse";
    static final String NYSE_PATH = "stock_market_data//" + NYSE_ID + "//csv//";

    static final String SP500_ID = "sp500";
    static final String SP500_PATH = "stock_market_data//" + SP500_ID + "//csv//";

    // Loads data from CSVs into their appropriate objects
    public static void loadData() throws IOException {
        List<StockRecord> stockRecords = new ArrayList<>();

        System.out.println("*** LOADING FORBES DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(FORBES_PATH), FORBES_PATH, FORBES_ID));

        System.out.println("*** LOADING NASDAQ DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(NASDAQ_PATH), NASDAQ_PATH, NASDAQ_ID));

        System.out.println("*** LOADING NYSE DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(NYSE_PATH), NYSE_PATH, NYSE_ID));

        System.out.println("*** LOADING SP500 DATA ***");
        stockRecords.addAll(loadCsvs(getCsvNames(SP500_PATH), SP500_PATH, SP500_ID));
    }

    public static List<StockRecord> loadCsvs(List<String> csvList, String directory, String marketId) throws IOException {
        List<StockRecord> stockRecords = new ArrayList<>();

        for(String csv: csvList) {
            String ticker = csv.substring(0, csv.indexOf("."));
            List<List<String>> records;
            try(BufferedReader reader = Files.newBufferedReader(Paths.get(directory +csv))) {
                records = reader.lines()
                        .map(line -> Arrays.asList(line.split(",")))
                        .collect(Collectors.toList());
            }

            //Get rid of header line
            records.remove(0);

            int i = 0;
            for(List<String> record: records) {
                if(record.size() < 7) continue;
                StockRecord stockRecord;

                //System.out.println("Record " + i + ": " + record);
                i++;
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

                    //Someone put something stupid in the sheet and we don't care about it.
                    System.out.println("Failed on " + ticker + " record in " + directory);
                    System.out.println(record);
                    System.out.println(csv);
                    System.out.println("Throwing record out.");
                    //e.printStackTrace();

                    continue;
                }

                stockRecords.add(stockRecord);
            }
        }

        return stockRecords;
    }


    /**
     * Get this list of CSV names in the given directory.
     * @param directory Directory to list the files for.
     * @return
     */
    //Code from here: https://www.baeldung.com/java-list-directory-files
    public static List<String> getCsvNames(String directory) {
        return Stream.of(Objects.requireNonNull(new File(directory).listFiles()))
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toList());
    }
    public static void main(String[] args) throws IOException {
        loadData();
    }
}