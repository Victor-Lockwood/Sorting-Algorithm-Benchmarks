/**
 * Holds record information for a given stock.
 */
public class StockRecord {
    /**
     * Ticker for the stock record.
     */
    private String ticker;

    /**
     * Date of the stock record collected.  Expects a clean version after CSV load.
     */
    private int date;

    /**
     * Stock record's low for the day.
     */
    private double low;

    /**
     * Stock record's opening value.
     */
    private double open;

    /**
     * Number of shares traded for the day.
     */
    private int volume;

    /**
     * Stock record's high value during the day.
     */
    private double high;

    /**
     * Stock record's closing value.
     */
    private double close;

    /**
     * Stock record's adjusted closing value for the day.
     */
    private double adjustedClose;

    public StockRecord(String ticker, String dateString, double low, double open, int volume, double high, double close, double adjClose) {
        this.ticker = ticker;
        this.date = intDateFromDateString(dateString);
        this.low = low;
        this.open = open;
        this.volume = volume;
        this.high = high;
        this.close = close;
        this.adjustedClose = adjClose;
    }

    /**
     * Reformat the date to an integer for easier comparison.
     * @param dateString Date string to be reformatted.  Expects DD-MM-YYYY
     * @return Integer representation of the date.
     */
    public static int intDateFromDateString(String dateString) {

        String[] dateParts = dateString.split("-");
        int date = -1;
        String reformattedDate = "";
        if(dateParts[2].length() == 4) {
            //DD-MM-YYYY
            reformattedDate = dateParts[2] + dateParts[1] + dateParts[0];
            date = Integer.parseInt(reformattedDate);
        } else {
            System.out.println("New date format to cover: " + dateString);
        }

        return date;
    }
}
