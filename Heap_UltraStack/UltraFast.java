package Heap_UltraStack;

import java.util.*;

public class UltraFast implements UltraStack {
	int[] as;
   int[] al;
   int[] ao;
   int stackSize;
   int stackCapacity;

	public UltraFast() {
		as = new int[1];
       al = new int[1];
       ao = new int[1];
       stackSize = 0;
       stackCapacity = 1;
	}

	public void push(Integer x) {
		if(stackSize == stackCapacity) {
           int[] newArrSmallest =  new int[as.length * 2 + 1];
           int[] newArrLargest =  new int[as.length * 2 + 1];
           int[] newArrOdd =  new int[as.length * 2 + 1];
           newArrSmallest[0] = as[0];
           newArrLargest[0] = al[0];
           newArrOdd[0] = 0;
           int count = 1;
           int lvl = -1;
           while(count != newArrSmallest.length){
               int lvlStart = (int) Math.pow(2, lvl + 1) - 1;
               int lvlSize = (int) Math.pow(2, lvl + 2) - 1 - lvlStart;
               for(int i = lvlStart; i< lvlStart + lvlSize; i++){
                   newArrSmallest[count] = as[i];
                   newArrLargest[count] = al[i];
                   newArrOdd[count] = ao[i];
                   newArrSmallest[count + lvlSize] = Integer.MAX_VALUE;
                   newArrLargest[count + lvlSize] = Integer.MIN_VALUE;
                   newArrOdd[count + lvlSize] = 0;
                   count += 1;
               }
               lvl ++;
               count += lvlSize;
           }
           as = newArrSmallest;
           al = newArrLargest;
           ao = newArrOdd;
           stackCapacity *= 2;
       }
       as[as.length - stackCapacity + stackSize] = x;
       al[as.length - stackCapacity + stackSize] = x;
       ao[as.length - stackCapacity + stackSize] = x;
       update(stackSize);
       stackSize++;
	}

	public Integer pop() {
       if(stackSize == 0){return null; }
       int toReturn = as[as.length - stackCapacity + --stackSize];
       as[as.length - stackCapacity + stackSize] = Integer.MAX_VALUE;
       al[as.length - stackCapacity + stackSize] = Integer.MIN_VALUE;
       ao[as.length - stackCapacity + stackSize] = 0;
       if(stackSize == stackCapacity/2) {
           int[] newArrSmallest =  new int[(as.length - 1) / 2];
           int[] newArrLargest =  new int[(as.length - 1) / 2];
           int[] newArrOdd =  new int[(as.length - 1) / 2];
           int count = 3;
           int lvl = 0;
           while(count != as.length){
               int lvlStart = (int) Math.pow(2, lvl + 1) - 1;
               int lvlSize = (int) Math.pow(2, lvl + 2) - 1 - lvlStart;
               for(int i = lvlStart; i< lvlStart + lvlSize; i++){
                   newArrSmallest[i] = as[count];
                   newArrLargest[i] = al[count];
                   newArrOdd[i] = ao[count];
                   count += 1;
               }
               lvl ++;
               count += lvlSize;
           }
           as = newArrSmallest;
           al = newArrLargest;
           ao = newArrOdd;
           stackCapacity /= 2;
           update(stackSize - 1);
       }else {
           update(stackSize);
       }
       return toReturn;
	}

	public Integer get(int i) {
       if(i< 0 || i >= stackSize){return null;}
	    return as[as.length - stackCapacity + i];
   }

	public Integer set(int i, int x) {
       if(i< 0 || i >= stackSize){return null;}
       int toReturn = as[as.length - stackCapacity + i];
       as[as.length - stackCapacity + i] = x;
       al[as.length - stackCapacity + i] = x;
       ao[as.length - stackCapacity + i] = x;
       update(i);
       return toReturn;
	}

	public int topKodd(int k) {
       if(k <= 0){return 0;}
       if(k>stackSize){k = stackSize;}
       int ci = as.length - stackCapacity + stackSize - k;
       int parenti = (int) Math.floor((ci - 1) / 2.0);
       int currOdd = mod(ci) == 1 ? ao[parenti] : mod(ao[ci]);
       ci = parenti;
       parenti = (int) Math.floor((ci - 1) / 2.0);
       while(parenti >= 0){
           if(mod(ci) == 1) {
               currOdd += ao[ci + 1];
           }
           ci = parenti;
           parenti = (int) Math.floor((ci - 1) / 2.0);
       }
       return currOdd;
	}

	public Integer maxDiff() {
       if(stackSize < 2){return null;}
	    return al[0] - as[0];
   }

	public int size() {
       return stackSize;
	}

	public Iterator<Integer> iterator() {
       int start = as.length - stackCapacity;
		return Arrays.stream(Arrays.copyOfRange(as, start, as.length - stackCapacity + stackSize)).iterator();
	}

   private void update(int index){
       int ci = as.length - stackCapacity + index;
       while(ci > 0){
           int parenti = (int) Math.floor((ci-1)/2.0);
           int otheri = parenti * 2 + 1 + (parenti * 2 + 1 == ci ? 1 : 0);
           as[parenti] = Math.min(as[ci], as[otheri]);
           al[parenti] = Math.max(al[ci], al[otheri]);
           if(ci >= as.length - stackCapacity) {
               ao[parenti] = mod(ao[ci]) + mod(ao[otheri]);
           }else{
               ao[parenti] = ao[ci] + ao[otheri];
           }
           ci = parenti;
       }
   }
   private int mod(int x){
       return Math.abs(x) % 2;
   }
}