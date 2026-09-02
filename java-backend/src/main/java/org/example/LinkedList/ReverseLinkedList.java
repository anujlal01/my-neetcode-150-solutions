package org.example.LinkedList;

/*
Given the head of a singly linked list, reverse the list, and return the reversed list.

Example 1:

Input: head = [1,2,3,4,5]
Output: [5,4,3,2,1]
Example 2:

Input: head = [1,2]
Output: [2,1]
 */
public class ReverseLinkedList {



    public static ListNode reverseIterative(ListNode head) {
        ListNode prv = null;
        ListNode current = head;
        while( current != null) {
           ListNode nextNode = current.next;
           current.next = prv;
           prv = current;
           current = nextNode;
       }
        return prv;
    }

    // Recursive solution

    /**
     * Given 1 → 2 → 3 → 4 → null
     *
     * Recurse down until reaching the last node (4), which becomes the newHead
     * On the way back up, reverse each link:
     *
     * head.next.next = head — makes the next node point back to current
     * head.next = null — breaks the original forward link
     * reverseRecursive(1) calls reverseRecursive(2)
     *   reverseRecursive(2) calls reverseRecursive(3)
     *     reverseRecursive(3) calls reverseRecursive(4)
     *       reverseRecursive(4) → base case, returns 4
     *
     *     back at 3: 4.next = 3,  3.next = null  →  4 → 3
     *   back at 2: 3.next = 2,  2.next = null  →  4 → 3 → 2
     * back at 1: 2.next = 1,  1.next = null  →  4 → 3 → 2 → 1
     *
     */
    public static ListNode reverseRecursive(ListNode head) {
        // Base case
        if (head == null || head.next == null) {
            return head;
        }

        ListNode newHead = reverseRecursive(head.next);

        head.next.next = head; // reverse link
        head.next = null;      // avoid cycle

        return newHead;
    }

    public static void main(String[] args) {
        int[] input = {1, 2, 3, 4, 5};

        // Build list
        ListNode head = buildList(input);

        System.out.print("Original: ");
        printList(head);

        // Iterative reverse
        ListNode reversed1 = reverseIterative(head);
        System.out.print("Iterative: ");
        printList(reversed1);

        // Rebuild since list is mutated
        head = buildList(input);

        // Recursive reverse
        ListNode reversed2 = reverseRecursive(head);
        System.out.print("Recursive: ");
        printList(reversed2);


    }    // Build list from array

    public static ListNode buildList(int[] arr) {

        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;

        for (int num : arr) {
            curr.next = new ListNode(num);
            curr = curr.next;
        }

        return dummy.next;
    }

    // Print list
    public static void printList(ListNode head) {
        ListNode curr = head;
        while (curr != null) {
            System.out.print(curr.val + " -> ");
            curr = curr.next;
        }
        System.out.println("null");
    }



}

