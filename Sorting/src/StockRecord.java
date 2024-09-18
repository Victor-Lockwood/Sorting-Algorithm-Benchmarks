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
    private String  firstSeenDate;
    public String getFirstSeenDate() { return this.firstSeenDate; }

    private String lastSeenDate;
    public String getLastSeenDate() { return this.lastSeenDate; }

    /**
     * Take a date candidate and see if we have to update the first and last seen dates, then increment totalDaysSeen.
     * @param dateCandidate New date to check.
     */
    private void updateFirstAndLastSeenDates(String dateCandidate) {
        int firstSeenDateInt = StockLine.intDateFromDateString(this.firstSeenDate);
        int lastSeenDateInt = StockLine.intDateFromDateString(this.lastSeenDate);
        int dateCandidateInt = StockLine.intDateFromDateString(dateCandidate);

        if(firstSeenDateInt == -1 || dateCandidateInt < firstSeenDateInt) {
            this.firstSeenDate = dateCandidate;
        }

        //This isn't an else in case the dates happen to be the same or in the case of an empty string on the first pass.
        if(lastSeenDateInt == -1 || dateCandidateInt > lastSeenDateInt) {
            this.lastSeenDate = dateCandidate;
        }

        incrementTotalDaysSeen();
    }

    /**
     * Stock record's low for the day.
     */
    private double minLow = -1;

    public double getMinLow() { return this.minLow; }

    /**
     * See if a suggested new low is less than the current min low and set it if so.
     * @param minLowCandidate The new suggested minimum low.
     */
    private void compareAndUpdateMinLow(double minLowCandidate) {
        if(this.minLow == -1 || minLowCandidate < this.minLow) {
            this.minLow = minLowCandidate;
        }
    }

    /**
     * Stock record's high value during the day.
     */
    private double maxHigh;
    public double getMaxHigh() { return this.maxHigh; }

    /**
     * See if a suggested max high is greater than the current and set it if so.
     * @param maxHighCandidate The new suggested max high.
     */
    private void compareAndUpdateMaxHigh(double maxHighCandidate) {
        if(this.maxHigh == -1 || maxHighCandidate > this.maxHigh) {
            this.maxHigh = maxHighCandidate;
        }
    }

    /**
     * Total times this stock was seen.
     */
    private int totalDaysSeen;
    public int getTotalDaysSeen() { return this.totalDaysSeen; }


    private void incrementTotalDaysSeen() {
        this.totalDaysSeen++;
    }

    /**
     * Aggregation of volume across the stock's lifetime.
     */
    private double volumeAggregate = 0;

    /**
     * Add to the volumeAggregate.
     * @param volume Amount to add.
     */
    private void addToVolumeAggregate(double volume) {
        this.volumeAggregate += volume;
    }

    /**
     * Average number of shares traded for the day.
     */
    private double averageVolume;

    public double getAverageVolume() { return this.averageVolume; }

    private void updateAverageVolume(double newVolume) {
        addToVolumeAggregate(newVolume);
        this.averageVolume = (double) (this.volumeAggregate / this.totalDaysSeen);
    }

    /**
     * The name of the market the stock was traded under.
     */
    private String marketId;
    public String getMarketId() { return this.marketId; }

    /**
     * Includes ticker, marketId and the date.  Used to check for duplicate records.
     */
    public String getHashKey() { return this.ticker + this.marketId; }

    public StockRecord(){}

    public StockRecord(String ticker, String marketId) {
        this.ticker = ticker;
        this.marketId = marketId;
    }

    /**
     * Update aggregates based off a given StockLine.
     * @param stockLine StockLine to use to update.
     */
    public void updateAggregates(StockLine stockLine) {
        this.updateFirstAndLastSeenDates(stockLine.getStringDate());
        this.updateAverageVolume(stockLine.volume);
        this.compareAndUpdateMinLow(stockLine.low);
        this.compareAndUpdateMaxHigh(stockLine.high);
    }
}
