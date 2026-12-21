package com.example.task;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class DSA {
    public static void main(String[] args) {
        DSA dsa = new DSA();
        //dsa.stringArrays();
        //dsa.reverseOrder();
        //dsa.twoSum();
        //dsa.hasPythagoreanTriplet();
        dsa.practiceTwoSum();
    }

    public void stringArrays(){
        String[] rooms = new String[4];
        rooms[0] = "Alice";
        rooms[1] = "Bob";
        System.out.println(Arrays.stream(rooms).toList());

        int[] a = {1,3,5};
        int[] b = new int[5];
        int[] c = new int[]{2,3,4};
        System.out.println(a +" "+ b + " "+ c);

        //2d arrays
        int[][] matrix = new int[3][3];
        int[][] prefilMatrix = {{1,2},{3,4}};

        //define ArrayList
        List<Integer> a1 = new ArrayList<>();
        List<Integer> a2 = new ArrayList<>(10);
        List<Integer> a3 = List.of(3,5); //immutable list - can't add/delete items

    }
    public void reverseOrder(){
        int[] input = {67,66,65,3,2,1};
        int left = 0;
        int right = input.length - 1;
        while(left < right){
            int temp = input[left];
            input[left] = input[right];
            input[right] = temp;
            left++;
            right--;
        }
        System.out.println(Arrays.toString(input));
    }
    public void twoSum(){
        int[] input = {2,3,11,6,7,15};
        int target = 9;
        HashMap<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < input.length; i++) {
            int finder = target - input[i];
            if(map.containsKey(finder)){
                System.out.println("Pair found at indices: "+ map.get(finder) +" and "+ i);
                System.out.println("Values are "+ finder +" and "+ input[i]);
                return;
            }
            map.put(input[i], i);
        }
    }
    public void hasPythagoreanTriplet(){
        int[] input = {3,1,4,6,5};
        int n = input.length;

        //Step 1: Square every element
        for (int i = 0; i < n; i++) {
            input[i] = input[i] * input[i];
        }

        // Step 2: Sort the squared copy
        Arrays.sort(input);

        //Step 3: FIx the 'c^2' element from the back and find a^2 + b^2
        // last element is our target - {1,9,16,25,36}
        // 36 is our target - left=1 and right=25 = sum < target mean move left else move right
        for (int i = n - 1; i >= 2; i--) {
            int left = 0;
            int right = i - 1;
            //left = 1, right = 25, target 36
            int target = input[i];

            while (left < right) {
                int currentSum = input[left] + input[right];
                if (currentSum == target) {
                    System.out.println("Found the pair");
                    return; // Found a^2 + b^2 == c^2
                } else if (currentSum < target) {
                    left++;
                } else {
                    right--;
                }
            }
        }

        System.out.println("Could not find the pair");;
    }
    public boolean practiceTwoSum() {
        int[] input = {2, 3, 11, 5, 9, 15};
        Arrays.sort(input);//{2,3,6,7,11,15}
        for (int i = input.length - 1; i >= 2; i--) {
            int left = 0;
            int right = i - 1;
            int target = input[i];
            while (left < right) {
                int sum = input[left] + input[right];
                if (target == sum) {
                    System.out.println("Found sum at " + input[left] + " , " + input[right] + " For " + target);
                    return true;
                } else if (target > sum) {
                    left++;
                } else {
                    right--;
                }
            }
        }
        return false;
    }
}
