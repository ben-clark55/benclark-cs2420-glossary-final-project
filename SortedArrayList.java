package comprehensive;

import comprehensive.Word.Definition;

/**
 * This class represents a list with a backing array, that is always in sorted
 * order, from smallest to largest.
 * 
 * @author Ben Clark and Dylan Walker
 * @version November 29, 2026
 */
public class SortedArrayList {
	private Definition[] backingArray = new Definition[10];
	private int usedLength = 0;

	/**
	 * Creates an empty sorted list.
	 */
	public SortedArrayList() {
	}

	/**
	 * Inserts the given entry in sorted position. Duplicate entries are rejected.
	 *
	 * @param entry - the entry to add
	 * @return true if the entry was added, false if an identical entry already
	 *         exists
	 */
	public boolean insert(Definition entry) {
		int result = binarySearch(entry);
		if (result >= 0) {
			return false;
		}
		int insertIndex = -(result + 1);
		if (usedLength == backingArray.length) {
			doubleSize();
		}
		for (int i = usedLength; i > insertIndex; i--) {
			backingArray[i] = backingArray[i - 1];
		}
		backingArray[insertIndex] = entry;
		usedLength++;
		return true;
	}

	/**
	 * Returns the entry at the given position.
	 *
	 * @param index - zero-based position of the entry
	 * @return the entry at that position
	 * @throws IndexOutOfBoundsException if index is negative or not less than size
	 */
	public Definition get(int index) {
		checkIndex(index);
		return backingArray[index];
	}

	/**
	 * Returns the number of entries in this list.
	 *
	 * @return the number of entries
	 */
	public int size() {
		return usedLength;
	}

	/**
	 * Returns whether this list has no entries.
	 *
	 * @return true if the list is empty, false otherwise
	 */
	public boolean isEmpty() {
		return usedLength == 0;
	}

	/**
	 * A helper method that will double the size of the current backing array.
	 */
	private void doubleSize() {
		Definition[] tempArray = new Definition[backingArray.length * 2];
		for (int i = 0; i < usedLength; i++) {
			tempArray[i] = backingArray[i];
		}
		backingArray = tempArray;
	}

	/**
	 * Removes and returns the entry at the given position, shifting later entries
	 * down by one.
	 *
	 * @param index - zero-based position of the entry to remove
	 * @return the entry that was removed
	 * @throws IndexOutOfBoundsException if index is negative or not less than size
	 */
	public Definition remove(int index) {
		checkIndex(index);
		Definition removed = backingArray[index];
		for (int i = index; i < usedLength - 1; i++) {
			backingArray[i] = backingArray[i + 1];
		}
		backingArray[usedLength - 1] = null;
		usedLength--;
		return removed;
	}

	/**
	 * Throws an exception if the index is not a valid position in the list.
	 *
	 * @param index - the index to validate
	 * @throws IndexOutOfBoundsException if index is negative or not less than size
	 */
	private void checkIndex(int index) {
		if (index < 0 || index >= usedLength) {
			throw new IndexOutOfBoundsException("Index " + index + ", size " + usedLength);
		}
	}

	/**
	 * Performs a binary search for the target. Uses the standard convention: if the
	 * target is found, returns its index (0 or greater). If not found, returns
	 * -(insertion point) - 1, which is always negative.
	 *
	 * @param target - the entry to search for
	 * @return the index of the target, or -(insertion point) - 1 if not found
	 */
	private int binarySearch(Definition target) {
		int start = 0;
		int end = usedLength - 1;
		while (start <= end) {
			int middle = start + (end - start) / 2;
			int comparison = backingArray[middle].compareTo(target);
			if (comparison == 0) {
				return middle;
			} else if (comparison > 0) {
				end = middle - 1;
			} else {
				start = middle + 1;
			}
		}
		return -(start + 1);
	}

}
