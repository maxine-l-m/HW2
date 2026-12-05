package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] items = new Collectible[INITIAL_CAPACITY];
	private int count = 0;

	private void ensureArraySize() {
		if (count != items.length)
			return;
		Collectible[] newArray = new Collectible[items.length * 2];
		for (int i = 0; i < items.length; i++) {
			newArray[i] = items[i];
		}
		items = newArray;
	}

	@Override
	public void collect(Collectible collectible) {
		ensureArraySize();
		items[count] = collectible;
		count++;
	}

	@Override
	public float getTotalWeight() {
		float total = 0;
		for (int i = 0; i < count; i++) {
			total += items[i].getWeight();
		}
		return total;
	}

	@Override
	public int getCurrentCount() {
		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		Collectible[] returnValue = new Collectible[count];
		for (int i = 0; i < count; i++) {
			returnValue[i] = items[i];
		}
		return returnValue;
	}
}
