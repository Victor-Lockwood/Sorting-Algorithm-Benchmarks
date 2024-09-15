/**
 * Holds record information for a given stock.
 */
public class StockRecord {
    /**
     * Ticker for the stock record.
     */
    private String ticker;
    public String getTicker() { return this.ticker; }

    /**
     * Date of the stock record collected.  Expects a clean version after CSV load.
     */
    private int date;
    public int getDate() { return this.date; }

    /**
     * Stock record's low for the day.
     */
    private double low;
    public double getLow() { return this.low; }

    /**
     * Stock record's opening value.
     */
    private double open;
    public double getOpen() { return this.open; }

    /**
     * Number of shares traded for the day.
     */
    private double volume;

    public double getVolume() { return volume; }

    /**
     * Stock record's high value during the day.
     */
    private double high;
    public double getHigh() { return this.high; }

    /**
     * Stock record's closing value.
     */
    private double close;
    public double getClose() { return this.close; }

    /**
     * Stock record's adjusted closing value for the day.
     */
    private double adjustedClose;
    public double getAdjustedClose() { return this.adjustedClose; }

    /**
     * The name of the market the stock was traded under.
     */
    private String marketId;
    public String getMarketId() { return this.marketId; }

    /**
     * Includes ticker, marketId and the date.  Used to check for duplicate records.
     */
    private String hashKey = "";
    public String getHashKey() { return this.hashKey; }

    public StockRecord(String ticker, String dateString, double low, double open, double volume, double high, double close, double adjClose, String marketId) {
        this.ticker = ticker;
        this.date = intDateFromDateString(dateString);
        this.low = low;
        this.open = open;
        this.volume = volume;
        this.high = high;
        this.close = close;
        this.adjustedClose = adjClose;
        this.marketId = marketId;

        this.hashKey = this.ticker + this.marketId + this.date;
    }

    /**
     * Reformat the date to an integer for easier comparison.
     * @param dateString Date string to be reformatted.  Expects DD-MM-YYYY
     * @return Integer representation of the date.
     */
    public static int intDateFromDateString(String dateString) {

        String[] dateParts = dateString.split("-");

        if(dateParts.length < 3) {
            dateParts = dateString.split("/");
            System.out.println("Date format is DD/MM/YYYY");
        }
        int date = -1;
        String reformattedDate = "";
        if(dateParts[2].length() == 4) {
            //DD-MM-YYYY
            reformattedDate = dateParts[2] + dateParts[1] + dateParts[0];
            date = Integer.parseInt(reformattedDate);
        } else {
            //Sanity check.  Seems to be fine but you never know.
            System.out.println("New date format to cover: " + dateString);
        }

        return date;
    }
}
