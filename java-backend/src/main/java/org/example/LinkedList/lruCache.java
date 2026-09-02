package org.example.LinkedList;

import java.util.HashMap;
import java.util.Map;

/**
 * Design a data structure that follows the constraints of a Least Recently Used (LRU) cache.
 * <p>
 * Implement the LRUCache class:
 * <p>
 * LRUCache(int capacity) Initialize the LRU cache with positive size capacity.
 * int get(int key) Return the value of the key if the key exists, otherwise return -1.
 * void put(int key, int value) Update the value of the key if the key exists. Otherwise, add the key-value pair to the cache. If the number of keys exceeds the capacity from this operation, evict the least recently used key.
 * The functions get and put must each run in O(1) average time complexity.
 */
public class lruCache {
/*
We maintain:

map<Integer, Node> → fast lookup
Doubly linked list:
head = most recently used
tail = least recently used

Each node stores:

key, value, prev, next
Operations
1. get(key)
If key not in map → return -1
Else:
move node to front (mark as recently used)
return value
2. put(key, value)

Two cases:

Case A: key exists
update value
move node to front
Case B: new key
create node
add to front
add to map
if size > capacity:
remove node from tail
delete from map
 */


    class Node {
        int key, value;
        Node prev, next;

        Node(int k, int v) {
            key = k;
            value = v;
        }
    }

    private int capacity;
    private Map<Integer, Node> map;

    private Node head; // most recently used
    private Node tail; // least recently used

    public lruCache(int capacity) {
        this.capacity = capacity;
        this.map = new HashMap<>();

        // dummy nodes to avoid edge cases
        head = new Node(0, 0);
        tail = new Node(0, 0);

        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        if (!map.containsKey(key)) return -1;

        Node node = map.get(key);
        moveToFront(node);
        return node.value;
    }

    public void put(int key, int value) {

        if (map.containsKey(key)) {
            Node node = map.get(key);
            node.value = value;
            moveToFront(node);
        } else {
            Node node = new Node(key, value);
            map.put(key, node);
            addToFront(node);

            if (map.size() > capacity) {
                Node lru = removeLRU();
                map.remove(lru.key);
            }
        }
    }

    // -------- helper methods --------

    private void moveToFront(Node node) {
        remove(node);
        addToFront(node);
    }

    private void addToFront(Node node) {
        node.next = head.next;
        node.prev = head;

        head.next.prev = node;
        head.next = node;
    }

    private void remove(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private Node removeLRU() {
        Node lru = tail.prev;
        remove(lru);
        return lru;
    }
}

