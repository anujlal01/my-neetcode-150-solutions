package org.example.LinkedList;

/**
 * You are given two non-empty linked lists representing two non-negative integers.
 * The digits are stored in reverse order, and each of their nodes contains a single digit.
 * Add the two numbers and return the sum as a linked list.
 * <p>
 * You may assume the two numbers do not contain any leading zero, except the number 0 itself.
 * <p>
 * Example 1:
 * <p>
 * Input: l1 = [2,4,3], l2 = [5,6,4]
 * Output: [7,0,8]
 * Explanation: 342 + 465 = 807.
 * Example 2:
 * <p>
 * Input: l1 = [0], l2 = [0]
 * Output: [0]
 * Example 3:
 * <p>
 * Input: l1 = [9,9,9,9,9,9,9], l2 = [9,9,9,9]
 * l1+l2 = 10009998
 * Output: [8,9,9,9,0,0,0,1]
 */
public class AddTwoNumbersReverseOrder {

    /*
    sum = l1.val + l2.val + carry
    digit = sum % 10
    carry = sum / 10
    Create a new node with digit.
    Continue until:
    both lists are exhausted
    and no carry remains
     */

    public static ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;

        int carry = 0;

        while (l1 != null || l2 != null || carry != 0) {
            int x = (l1 != null) ? l1.val : 0;
            int y = (l2 != null) ? l2.val : 0;

            int sum = x + y + carry;

            carry = sum / 10;
            curr.next = new ListNode(sum % 10);

            curr = curr.next;

            if (l1 != null) l1 = l1.next;
            if (l2 != null) l2 = l2.next;
        }

        return dummy.next;
    }

    // Helper to print linked list
    public static void printList(ListNode head) {
        while (head != null) {
            System.out.print(head.val);
            if (head.next != null) System.out.print(" -> ");
            head = head.next;
        }
        System.out.println();
    }

    // Helper to build list from array
    public static ListNode buildList(int[] arr) {
        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;

        for (int num : arr) {
            curr.next = new ListNode(num);
            curr = curr.next;
        }

        return dummy.next;
    }

    public static void main(String[] args) {
        // Example:
        // l1 = [9,9,9,9,9,9,9]
        // l2 = [9,9,9,9]

        int[] arr1 = {9, 9, 9, 9, 9, 9, 9};
        int[] arr2 = {9, 9, 9, 9};

        ListNode l1 = buildList(arr1);
        ListNode l2 = buildList(arr2);

        System.out.print("Input l1: ");
        printList(l1);

        System.out.print("Input l2: ");
        printList(l2);

        ListNode result = addTwoNumbers(l1, l2);

        System.out.print("Output : ");
        printList(result);
    }
}


