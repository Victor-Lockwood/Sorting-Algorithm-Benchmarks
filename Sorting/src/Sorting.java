import java.util.List;

//Need insertion sort, quick sort, and some other sort
public class Sorting {

    public static void InsertionSort(StockRecord[] records) {
        //That way we don't call this every time in the loop
        int size = records.length;

        //Count up...
        for(int i = 1; i < size; i++) {
            //... now count down
            for(int j = i - 1; j >= 0; j--) {
                //Compare date of the record in slot j with the record in slot j + 1
                if(records[j].getDate() > records[j + 1].getDate()) {
                    //If slot j's record is greater, swap with slot j + 1's record
                    StockRecord temp = records[j];
                    records[j] = records[j + 1];
                    records[j + 1] = temp;
                }
            }
        }
    }

    /**
     * Make sure everything's actually sorted.
     * @param records Records to validate.
     */
    public static boolean validateRecords(StockRecord[] records) {
        int size = records.length;

        for(int i = 0; i < size - 1; i++) {
            if(records[i].getDate() > records[i + 1].getDate())
                return false;
        }

        return true;
    }

    /**
     * Make sure everything's in reverse order
     * @param records Records to validate.
     */
    public static boolean validateRecordsReversed(StockRecord[] records) {
        int size = records.length;

        for(int i = 0; i < size - 1; i++) {
            if(records[i].getDate() < records[i + 1].getDate())
                return false;
        }

        return true;
    }
}
