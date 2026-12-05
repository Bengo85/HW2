package il.ac.tau.cs.software1.inventory;

import java.util.Arrays;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible[] collArr;
	private int items;

	public NaiveInventory() {
		this.collArr = new Collectible[INITIAL_CAPACITY];
		this.items = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (this.items == this.collArr.length) {
			this.collArr = Arrays.copyOf(this.collArr, this.collArr.length * 2);
		}
		
		this.collArr[items++] = collectible;
	}

	@Override
	public float getTotalWeight() {
		float weight = 0;
		for (Collectible coll : collArr) {
			if (coll != null) weight += coll.getWeight();
		}

		return weight;
	}

	@Override
	public int getCurrentCount() {
		return this.items;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.collArr;
	}
}
