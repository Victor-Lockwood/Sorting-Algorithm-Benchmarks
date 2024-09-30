import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class OutputHandler {

    public static void dumpImportedOutput(StockRecord[] records) throws IOException {
        String timestamp = String.valueOf(java.time.LocalDateTime.now()).replaceAll(":","");
        String fileName = "aggregatedStockData" + "-" + records.length + "-" + timestamp + ".txt";
        File f = new File( fileName);
        BufferedWriter writer = new BufferedWriter(new FileWriter(f));

        for(StockRecord record: records) {
            writer.write("Ticker: " + record.getTicker() + ", " +
                    "Date range: " + record.getFirstSeenDate() + " - " + record.getLastSeenDate() + ", " +
                    "Times seen: " + record.getTotalDaysSeen() + ", " +
                    "Lowest value: " + record.getMinLow() + ", " +
                    "Highest value: " + record.getMaxHigh() + ", " +
                    "Average volume: " + record.getAverageVolume() + "\n");
        }

        writer.close();
    }

    public static void dumpSortedOutput(DateRecord[] records, String sortName, String trialName, double timeElapsed) throws IOException {
        // Thanks, past me!
        // https://github.com/Victor-Lockwood/CSC445-Assignment1/blob/main/NetworkingMeasurement/src/Client/TcpClientMain.java
        String timestamp = String.valueOf(java.time.LocalDateTime.now()).replaceAll(":","");
        String fileName = sortName+ "-" + records.length + "-" + trialName +  "-" + timestamp + ".txt";
        File f = new File( fileName);
        BufferedWriter writer = new BufferedWriter(new FileWriter(f));

        double inSeconds = timeElapsed / (Math.pow(10,9));
        String output = "Time elapsed: " + timeElapsed + "ns, " + inSeconds + "s\n";
        System.out.println(output);
        writer.write(output);

        for(DateRecord record: records) {
            writer.write(record.getStringDate());
            int size = record.stockRecords.size();

            for(int i = 0; i < size; i++) {
                StockRecord stockRecord = record.stockRecords.get(i);
                writer.write(" (" + stockRecord.getTicker() + ", " + stockRecord.getMarketId() + ")");

                if(i+1 != size) writer.write(", ");
            }

            writer.write("\n");
        }

        writer.close();

        System.out.println("File written to " + fileName);
    }
}
