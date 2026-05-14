package org.example.LinkedList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class lruCacheSegmented {

    class SegmentedLRUCache {
        private final Segment[] segments;
        private final int numSegments;

        public SegmentedLRUCache(int capacity, int numSegments) {
            this.numSegments = numSegments;
            this.segments = new Segment[numSegments];

            int perSegmentCap = capacity / numSegments;

            for (int i = 0; i < numSegments; i++) {
                segments[i] = new Segment(perSegmentCap);
            }
        }

        private int getSegmentIndex(int key) {
            int hash = Integer.hashCode(key);
            return hash & (numSegments - 1); // assumes power of 2
        }

        public int get(int key) {
            return segments[getSegmentIndex(key)].get(key);
        }

        public void put(int key, int value) {
            segments[getSegmentIndex(key)].put(key, value);
        }
    }



    static class Segment {

        private static class Node {
            int key, value;
            Node prev, next;

            Node(int k, int v) {
                key = k;
                value = v;
            }
        }

        private final int capacity;
        private final Map<Integer, Node> map;
        private final ReentrantLock lock;

        private final Node head; // dummy head (MRU side)
        private final Node tail; // dummy tail (LRU side)

        public Segment(int capacity) {
            this.capacity = capacity;
            this.map = new HashMap<>();
            this.lock = new ReentrantLock();

            head = new Node(0, 0);
            tail = new Node(0, 0);

            head.next = tail;
            tail.prev = head;
        }

        // ---------------- GET ----------------
        public int get(int key) {
            lock.lock();
            try {
                Node node = map.get(key);
                if (node == null) {
                    return -1;
                }

                moveToFront(node);
                return node.value;

            } finally {
                lock.unlock();
            }
        }

        // ---------------- PUT ----------------
        public void put(int key, int value) {
            lock.lock();
            try {
                if (map.containsKey(key)) {
                    Node node = map.get(key);
                    node.value = value;
                    moveToFront(node);
                    return;
                }

                Node newNode = new Node(key, value);
                map.put(key, newNode);
                addToFront(newNode);

                if (map.size() > capacity) {
                    Node lru = removeLRU();
                    map.remove(lru.key);
                }

            } finally {
                lock.unlock();
            }
        }

        // ---------------- DLL HELPERS ----------------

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
}
