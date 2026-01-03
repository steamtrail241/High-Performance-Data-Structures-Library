package Indexed_SkipList;

import java.lang.reflect.Array;
import java.util.*;

/**
 * An implementation of skiplists for searching
 *
 *
 * @param <T>
 */
public class SkipItFast<T> implements IndexedSSet<T> {
	protected Comparator<T> c;

	@SuppressWarnings("unchecked")
	protected static class Node<T> {
		T x;
		Node<T>[] next;
        int[] numSkips;
		public Node(T ix, int h) {
			x = ix;
            System.out.println("The height of this node is: " + h);
			next = (Node<T>[])Array.newInstance(Node.class, h+1);
            numSkips = new int[h+1];
            System.out.println("The property `next.length` is: "+ next.length);
		}
		public int height() {
			return next.length - 1;
		}
	}

	/**
	 * This node<T> sits on the left side of the skiplist
	 */
	protected Node<T> sentinel;

	/**
	 * The maximum height of any element
	 */
	int h;

	/**
	 * The number of elements stored in the skiplist
	 */
	int n;

	/**
	 * A source of random numbers
	 */
	Random rand;

	/**
	 * Used by add(x) method
	 */
	protected Node<T>[] stack;

    protected int[] indiciesStack;

	@SuppressWarnings("unchecked")
	public SkipItFast(Comparator<T> c) {
		this.c = c;
		n = 0;
		sentinel = new Node<T>(null, 100);
		stack = (Node<T>[])Array.newInstance(Node.class, sentinel.next.length);
        indiciesStack = new int[sentinel.next.length];
		h = 0;
		rand = new Random();
	}

    public void setRandom(Random rand){
        this.rand = rand;
    }

	public SkipItFast() {
		this(new DefaultComparator<T>());
	}

	/**
	 * Simulate repeatedly tossing a coin until it comes up tails.
	 * Note, this code will never generate a height greater than 32
	 * @return the number of coin tosses - 1
	 */
	protected int pickHeight() {
		int z = rand.nextInt();
		int k = 0;
		int m = 1;
		while ((z & m) != 0) {
			k++;
			m <<= 1;
		}
		return k;
	}

	/**
	 * Find the node<T> u that precedes the value x in the skiplist.
	 *
	 * @param x - the value to search for
	 * @return a node<T> u that maximizes u.x subject to
	 * the constraint that u.x < x --- or sentinel if u.x >= x for
	 * all node<T>s x
	 */
	protected Node<T> findPredNode(T x) {
		Node<T> u = sentinel;
		int r = h;
		while (r >= 0) {
			while (u.next[r] != null && c.compare(u.next[r].x,x) < 0)
				u = u.next[r];   // go right in list r
			r--;               // go down into list r-1
		}
		return u;
	}

	public T find(T x) {
		Node<T> u = findPredNode(x);
		return u.next[0] == null ? null : u.next[0].x;
	}

	public T findGE(T x) {
		if (x == null) {   // return first node<T>
			return sentinel.next[0] == null ? null : sentinel.next[0].x;
		}
		return find(x);
	}

	public T findLT(T x) {
		if (x == null) {  // return last node<T>
			Node<T> u = sentinel;
			int r = h;
			while (r >= 0) {
				while (u.next[r] != null)
					u = u.next[r];
				r--;
			}
			return u.x;
		}
		return findPredNode(x).x;
	}

	public boolean add(T x) {
		Node<T> u = sentinel;
		int r = h;
		int comp = 0;
        int traversed = -1;
		while (r >= 0) {
            while (u.next[r] != null && (comp = c.compare(u.next[r].x,x)) < 0) {
                traversed += u.numSkips[r];
                u = u.next[r];
            }
            if (u.next[r] != null && comp == 0) {
                return false;
            }
            indiciesStack[r] = traversed;
			stack[r--] = u;          // going down, store u
		}
		Node<T> w = new Node<T>(x, pickHeight());
//        System.out.println("Height of this node is "+ w.height());
        int prevHeight = h;
        System.out.println("Acutual i: "+w.height()+" w.next.length: "+w.next.length+" height: "+h);

        while (h < w.height()) {
            stack[++h] = sentinel;  // height increased
            indiciesStack[h] = traversed;
            sentinel.numSkips[h] = traversed + 2;
        }
        System.out.println("new height: "+h);
		for (int i = 0; i < h + 1; i++) {
            if(i<w.next.length) {
                w.next[i] = stack[i].next[i];
                stack[i].next[i] = w;
            }
            if(i > w.height()){
                stack[i].numSkips[i] += 1;
            }
            else{
                if(w.next[i] != null) {
                    w.numSkips[i] = stack[i].numSkips[i] + 1 - (traversed + 1 - indiciesStack[i]);
                }
                if(i>prevHeight){continue;}
                stack[i].numSkips[i] = traversed + 1 - indiciesStack[i];
            }
		}
		n++;
        display();
		return true;
	}

	public boolean remove(T x) {
		boolean removed = false;
		Node<T> u = sentinel;
		int r = h;
		int comp = 0;
		while (r >= 0) {
			while (u.next[r] != null && (comp = c.compare(u.next[r].x, x)) < 0) {
				u = u.next[r];
			}
            if(u.next[r] != null && comp != 0){
                u.numSkips[r] -= 1;
            }
			if (u.next[r] != null && comp == 0) {
				removed = true;
//				u.next[r] = u.next[r].next[r];
				if (u == sentinel && u.next[r].next[r] == null) {
                    h--;  // height has gone down
                }else{
                    if(u.next[r].next[r] == null){
                        u.numSkips[r] = 0;
                    }else{
                        u.numSkips[r] += u.next[r].numSkips[r];
                        u.numSkips[r] -= 1;
                    }
                }
                u.next[r] = u.next[r].next[r];

			}
			r--;
		}
		if (removed) n--;
		return removed;
	}

	public T get(int i) {
//		// This is just a copy of the slow version
//		// TODO: You need to rewrite this method so that it is faster
//		if (i < 0 || i > n-1) return null;
//		// This is too slow
//		Iterator<T> it = this.iterator();
//		for (int j = 0; j < i; j++) {
//			it.next();
//		}
//		return it.next();
        if(i >= size()){return null;}
        int traversed = -1;
        Node<T> u = sentinel;
        int r = h;
        while(r>=0){
            while(u.next[r] != null && traversed + u.numSkips[r] <= i){
                traversed += u.numSkips[r];
                u = u.next[r];
            }
            if(traversed == i){
                return u.x;
            }
            r--;
        }
        return null;
	}

	public void deleteSpan(int i, int j){
//		// This is just a copy of the slow version
//		// TODO: You need to rewrite this method so that it is faster
        if (i > j) {
            int temp = i;
            i = j;
            j = temp;
        }
        if ((i < 0 && j < 0) || (i > n-1)) return;
        if (i < 0)
            i = 0;
        if (j > n-1)
            j = n-1;
//		// This is too slow
//		List<T> buffer = new ArrayList<>();
//		for (int k = i; k <= j; k++) {
//			T item = get(k);
//			buffer.add(item);
//		}
//		for (T item : buffer)
//			remove(item);
//        Node<T>[] stackj = (Node<T>[])Array.newInstance(Node.class, sentinel.next.length);
        int traversedi = -1;
        int traversedj = -1;
        Node<T> ui = sentinel;
        Node<T> uj = sentinel;
        int r = h;
        boolean iFlag = false;
        boolean jFlag = false;
        while(r >= 0){
            boolean x = ui.next[r] != null && traversedi + ui.numSkips[r] < i;
            boolean y = uj.next[r] != null && traversedj + uj.numSkips[r] <= j;
            while(x || y){
                if(x){
                    traversedi += ui.numSkips[r];
                    stack[r] = ui;
                    ui = ui.next[r];
                }
                if(y){
                    traversedj += uj.numSkips[r];
                    uj = uj.next[r];
                }
                x = ui.next[r] != null && traversedi + ui.numSkips[r] < i;
                y = uj.next[r] != null && traversedj + uj.numSkips[r] <= j;
            }
            if(ui.next[r] == null && uj.next[r] == null && ui.equals(uj)) {

            }else{

                ui.next[r] = uj.next[r];
                if (ui.equals(sentinel) && ui.next[r] == null) {
                    h--;
                } else {
                    if (ui.next[r] == null) {
                        ui.numSkips[r] = 0;
                    }else{
                        ui.numSkips[r] = traversedj + uj.numSkips[r] - traversedi - (j-i) - 1;
                    }
                }
            }
            r -= 1;
        }
	}

	public void clear() {
		n = 0;
		h = 0;
		Arrays.fill(sentinel.next, null);
	}

	public int size() {
		return n;
	}

	public Comparator<T> comparator() {
		return c;
	}

	/**
	 * Create a new iterator in which the next value in the iteration is u.next.x
	 * @param u
	 * @return
	 */
	protected Iterator<T> iterator(Node<T> u) {
		class SkiplistIterator implements Iterator<T> {
			Node<T> u, prev;
			public SkiplistIterator(Node<T> u) {
				this.u = u;
				prev = null;
			}
			public boolean hasNext() {
				return u.next[0] != null;
			}
			public T next() {
				prev = u;
				u = u.next[0];
				return u.x;
			}
			public void remove() {
				// Not constant time
				SkipItFast.this.remove(prev.x);
			}
		}
		return new SkiplistIterator(u);
	}

	public Iterator<T> iterator() {
		return iterator(sentinel);
	}

	public Iterator<T> iterator(T x) {
		return iterator(findPredNode(x));
	}

    public void display() {
        if (n == 0) {
            System.out.println("SkipList is empty");
            return;
        }

        System.out.println("=== SkipList Structure ===");
        System.out.println("Size: " + n + ", Height: " + h);
        System.out.println();

        // Display from top level down to level 0
        for (int level = h; level >= 0; level--) {
            System.out.print("Level " + level + ": ");
            System.out.print("[SENT]");

            Node<T> current = sentinel;

            // Traverse the current level
            while (current.next[level] != null) {
                Node<T> nextNode = current.next[level];
                int skips = current.numSkips[level];

                // Show the skip count and arrow
                System.out.print(" --(" + skips + ")--> "+" -------------".repeat(skips-1));

                // Show the node value
                System.out.print("[" + nextNode.x + "]");

                current = nextNode;
            }

            System.out.println(" --> null");
        }
//        displayDetailedNodes();
    }

    private void displayDetailedNodes() {
        Node<T> current = sentinel.next[0];
        int index = 0;

        while (current != null) {
            System.out.println("\nNode " + index + ": value = " + current.x + ", height = " + current.height());

            for (int level = 0; level <= current.height(); level++) {
                String nextValue = (current.next[level] != null)
                        ? current.next[level].x.toString()
                        : "null";
                System.out.println("  Level " + level + ": next = " + nextValue
                        + ", numSkips = " + current.numSkips[level]);
            }

            current = current.next[0];
            index++;
        }
    }

    public void displayCompact() {
        if (n == 0) {
            System.out.println("SkipList is empty");
            return;
        }

        System.out.println("=== Compact SkipList View ===");
        System.out.println("Size: " + n + ", Height: " + h);
        System.out.println();

        // Collect all nodes at level 0
        List<Node<T>> allNodes = new ArrayList<>();
        Node<T> current = sentinel.next[0];
        while (current != null) {
            allNodes.add(current);
            current = current.next[0];
        }

        // Display each level
        for (int level = h; level >= 0; level--) {
            System.out.printf("L%d: SENT", level);

            current = sentinel;
            int position = 0;

            while (current.next[level] != null) {
                Node<T> nextNode = current.next[level];

                // Find position of next node
                int nextPos = allNodes.indexOf(nextNode);


                // Add spacing for skipped nodes
                for (int i = position + 1; i < nextPos; i++) {
                    System.out.print("----");
                }

                System.out.print("--> " + nextNode.x);

                current = nextNode;
                position = nextPos;
            }

            System.out.println();
        }

        // Display index numbers at the bottom
        System.out.print("Idx:     ");
        for (int i = 0; i < allNodes.size(); i++) {
            System.out.print(i);
            if (i < allNodes.size() - 1) {
                System.out.print("        ");
            }
        }
        System.out.println("\n");
    }

    public boolean verifyNumSkips() {
        boolean allGood = true;

        // Build an index map for all level-0 nodes
        Map<Node<T>, Integer> indexMap = new HashMap<>();
        Node<T> u = sentinel.next[0];
        int index = 0;
        while (u != null) {
            indexMap.put(u, index++);
            u = u.next[0];
        }

        // Check every level from top to bottom
        for (int r = h; r >= 0; r--) {
            Node<T> curr = sentinel;
            while (curr != null) {
                Node<T> next = curr.next[r];
                if (next == null) break;

                // Count how many level-0 nodes are skipped (inclusive)
                int expectedSkips = 1; // count 'next' itself
                Node<T> walker = curr.next[0];
                while (walker != null && walker != next) {
                    expectedSkips++;
                    walker = walker.next[0];
                }

                int actualSkips = curr.numSkips[r];

                if (actualSkips != expectedSkips) {
                    allGood = false;
                    System.out.printf(
                            "❌ Mismatch at level %d between %s → %s: expected %d, found %d%n",
                            r,
                            (curr == sentinel ? "SENTINEL" : curr.x),
                            next.x,
                            expectedSkips,
                            actualSkips
                    );
                }

                curr = next;
            }
        }

        if (allGood) {
            System.out.println("✅ All numSkips values are correct!");
        }

        return allGood;
    }
}
