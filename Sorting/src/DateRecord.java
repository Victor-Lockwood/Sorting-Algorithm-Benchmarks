import java.util.ArrayList;
import java.util.List;

public class DateRecord {
    /**
     * String representation of the date.  Use this for display.
     */
    private String stringDate;
    public String getStringDate() { return this.stringDate; }

    /**
     * Numerical representation of the date.  Use this for comparison.
     */
    private int numericalDate;
    public int getNumericalDate() { return this.numericalDate; }

    /**
     * List of stock records that appear on this date.
     */
    public List<StockRecord> stockRecords;

    public DateRecord(String date) {
        this.stringDate = date;
        this.numericalDate = intDateFromDateString(date);
        this.stockRecords = new ArrayList<>();
    }

    /**
     * Reformat the date to an integer for easier comparison.  This one is specific
     * to DateRecord and updates required fields for later output so the method is private.
     * @param dateString Date string to be reformatted.  Expects DD-MM-YYYY
     * @return Integer representation of the date.
     */
    private int intDateFromDateString(String dateString) {

        String[] dateParts = dateString.split("-");

        if(dateParts.length < 3) {
            dateParts = dateString.split("/");
            this.stringDate = dateParts[0] + "/" + dateParts[1] + "/" + dateParts[2];
            System.out.println("Date format is DD/MM/YYYY.  Record changed to reflect.");
        }
        int date = -1;
        String reformattedDate = "";
        if(dateParts[2].length() == 4) {
            //DD-MM-YYYY
            reformattedDate = dateParts[2] + dateParts[1] + dateParts[0];

            //Reformat here in case we had a different than expected date format
            this.stringDate = dateParts[0] + "/" + dateParts[1] + "/" + dateParts[2];
            date = Integer.parseInt(reformattedDate);
        } else {
            //Sanity check.  Seems to be fine but you never know.
            System.out.println("New date format to cover: " + dateString);
        }

        return date;
    }
 }
