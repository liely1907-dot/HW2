package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible[] collArr;
	private int count;

	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored

	public NaiveInventory() {
		this.collArr = new Collectible[INITIAL_CAPACITY];
		this.count = 0;
	}

	@Override
	public void collect(Collectible item) {
		if (item != null) {
			if (count == collArr.length){
				Collectible[] newArr = new Collectible[count*2];
				for (int i = 0; i < count; i++){
					newArr[i] = this.collArr[i];
				}
				this.collArr = newArr;
			}
			collArr[count] = item;
			count++;
		}
	}

	@Override
	public float getTotalWeight() {
		float res = 0;
		for (int i = 0; i < count; i++){
			res += this.collArr[i].getWeight();
		}
		return res;
	}

	@Override
	public int getCurrentCount() {
		return this.count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.collArr;
	}
}
