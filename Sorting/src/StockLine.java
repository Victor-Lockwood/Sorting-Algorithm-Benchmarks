public class StockLine {
    private String stringDate;
    public String getStringDate() { return this.stringDate; }
    private int numericalDate = -1;
    public int getNumericalDate() { return this.numericalDate; }

    public double low;
    public double open;
    public double volume;
    public double high;
    public double close;
    public double adjustedClose;

    public StockLine(){}

    public StockLine(String date, double low, double open, double volume, double high, double close, double adjustedClose) {
        this.stringDate = date;
        this.numericalDate = intDateFromDateString(this.stringDate);
        this.low = low;
        this.open = open;
        this.volume = volume;
        this.high = high;
        this.close = close;
        this.adjustedClose = adjustedClose;
    }

    /**
     * Reformat the date to an integer for easier comparison.
     * @param dateString Date string to be reformatted.  Expects DD-MM-YYYY
     * @return Integer representation of the date.
     */
    public static int intDateFromDateString(String dateString) {
        int date = -1;

        if(dateString == null || dateString.isEmpty()) return date;

        String[] dateParts = dateString.split("-");

        if(dateParts.length < 3) {
            dateParts = dateString.split("/");
            System.out.println("Date format is DD/MM/YYYY");
        }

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
