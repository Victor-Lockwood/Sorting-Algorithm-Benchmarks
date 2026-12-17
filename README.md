# Sorting Algorithm Benchmarks

## Data Load
First, the program gets all the file names listed in the pre-specified CSV directories for Forbes, NASDAQ, NYSE and SP500.  Each CSV is processed, starting by saving the name of the CSV as the ticker.  A hashmap using a combination of ticker name and market ID is used to store aggregate records, referred to as `StockRecord` objects in the program.  When each CSV is opened, a check for an already existing `StockRecord` object is performed in the hashmap to retrieve the record if it already exists, and if not, a new one is created and added.  Should data appear for the same day for the same stock in multiple markets, there will be duplicate data created.

Each CSV line is individually processed to save on space (the whole file doesn’t need to be loaded at once).  An attempt is made to parse the data into a temporary `StockLine` object, which holds individual line information.  If this parse fails, including failing an attempt to turn the date into a number based on expected formats DD/MM/YYYY and DD-MM-YYYY, the record is thrown away and not used to update the current `StockRecord`.  If it parses, it is fed to a method in the `StockRecord` used to update aggregate data, including first seen date, last seen date, number of occurrences, max high, min low and average volume.  The date on the current `StockLine` is also checked against a hashmap holding `DateRecord` objects, which includes a String representation of the date, an integer representation of the date (YYYYMMDD), and a list of references to `StockRecord` objects.  If the `DateRecord` exists, it is retrieved, otherwise a new one is created and added to the hashmap.  The `StockRecord` is then added to the `DateRecord` object’s list of `StockRecord` objects.

Once all data is processed, the aggregate data in the `StockRecord` objects are dumped to a text file.

## Sorting
Insertion sort, quick sort and merge sort were implemented in this program, which are built to sort `DateRecord` objects by their numerical date.  Pseudocode references were used for assistance in building these sorting methods, as well as some code implementations for assistance in optimization (particularly in the case of merge sort, where I was originally using subarray methods that probably used more space than necessary).  All references to pseudocode should be linked in comments in the given functions, which all live in Sorting.java.

Insertion sort’s implementation is relatively straightforward.  It counts up in the array in the outer loop, then counts down the array in the inner loop from where the outer iterator starts, and swaps the current element with the next element if the current element’s date is smaller.

In quicksort, Most of the work happens over in the partition method, which takes an array, picks a random pivot to compare elements to, then partitions around such that everything before the pivot is less than it and everything after it is greater than it.  It returns to the caller in quicksort the bound of the lower half of the array to the pivot, then quicksort is run again on the upper and lower halves of the array around that pivot until everything's sorted.

In merge sort, it splits an array down into smaller and smaller subarrays until it's down to individual elements.  It merges those two elements in sorted order, then pops back up and merges the sorted arrays until everything is fully sorted.  The actual merging happens in the merge function.

A method is provided to call each sort using randomized, reversed and presorted data.  The caller provides the arrays to be sorted as well as the number of records to use.  The array is first randomized, the current time is stored in a variable as the start time, the sort function is called, and then a variable called elapsed stores the new current time minus the start time.  A validation function is called to make sure everything is sorted correctly, and then all the dates and the ticker/market ID pairs are dumped to a text file along with the elapsed time.  This happens again, using the already sorted array as input, and a third time after reversing the array.  Java’s Collections API was used for randomizing and reversing the array.  During development, I made sure to check for expected behavior from these functions (they do as I expect).  Each of these test runs is called on 100 records, 1k records, 10k records, and the full data set (13,356 records).  The average of 3 runs for every case is taken and recorded.



## Usage
The `main` method in `Main.java` runs the main script, it is not interactive.  Results are saved in the root directory to `.txt` files.

This program expects CSVs to be loaded into a directory path `stock_market_data/<market name>/csv` in the root directory.  These folders are not provided in the repo.

Data was provided by the professor, and I unfortunately did not include it in this repository.  I am unsure what specific datasets they correspond to.  That said, the program expects:
- A market folder for each market named `forbes2000`, `nasdaq`, `nyse` and `sp500`
- A CSV for each ticker containing that stock's history in the corresponding market's `csv` folder.  The name of the CSV should be `<ticker>.csv`.
- The CSV columns to be in the order of: date, low, open, volume, high, close, adjusted close.  The names of the columns do not matter, and the code will automatically skip the header line.
- Dates should be in the format of either DD-MM-YYYY or DD/MM/YYYY 
