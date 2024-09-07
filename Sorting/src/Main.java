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

    static final String FORBES_PATH = "stock_market_data//forbes2000//csv//";

    static final String NASDAQ_PATH = "stock_market_data//nasdaq//csv//";

    static final String NYSE_PATH = "stock_market_data//nyse//csv//";

    static final String SP500_PATH = "stock_market_data//sp500//csv//";

    // Loads data from CSVs into their appropriate objects
    public static void loadData() throws IOException {
        List<StockRecord> stockRecords = new ArrayList<>();

        List<String> forbesCsvs = getCsvNames(FORBES_PATH);
        List<String> nasdaqCsvs = getCsvNames(NASDAQ_PATH);
        List<String> nyseCsvs = getCsvNames(NYSE_PATH);
        List<String> sp500Csvs = getCsvNames(SP500_PATH);

        for(String csv: forbesCsvs) {
            String ticker = csv.substring(0, csv.indexOf("."));
            List<List<String>> records;
            try(BufferedReader reader = Files.newBufferedReader(Paths.get(FORBES_PATH +csv))) {
                 records = reader.lines()
                        .map(line -> Arrays.asList(line.split(",")))
                        .collect(Collectors.toList());
            }

            //Get rid of header line
            records.remove(0);

            for(List<String> record: records) {
                stockRecords.add(new StockRecord(
                        ticker,
                        record.get(0),
                        Double.parseDouble(record.get(1)),
                        Double.parseDouble(record.get(2)),
                        (int) Double.parseDouble(record.get(3)),
                        Double.parseDouble(record.get(4)),
                        Double.parseDouble(record.get(5)),
                        Double.parseDouble(record.get(6))
                ));
            }
        }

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