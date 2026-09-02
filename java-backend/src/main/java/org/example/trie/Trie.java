package org.example.trie;

/**
 * A org.example.trie (pronounced as "try") or prefix tree is a tree data structure used to efficiently store and
 * retrieve keys in a dataset of strings. There are various applications of this data structure,
 * such as autocomplete and spellchecker.
 * <p>
 * Implement the Trie class:
 * <p>
 * Trie() Initializes the org.example.trie object.
 * void insert(String word) Inserts the string word into the org.example.trie.
 * boolean search(String word) Returns true if the string word is in the org.example.trie
 * (i.e., was inserted before), and false otherwise.
 * boolean startsWith(String prefix) Returns true if there is a previously
 * inserted string word that has the prefix prefix, and false otherwise.
 */
public class Trie {
    public TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    static class TrieNode {
        public TrieNode[] children = new TrieNode[26];
        public boolean isEndOfWord;
    }

    // Insert a word into the org.example.trie
    public void insert(String word) {
        TrieNode node = root;

        for (char c : word.toCharArray()) {
            int idx = c - 'a';

            if (node.children[idx] == null) {
                node.children[idx] = new TrieNode();
            }

            node = node.children[idx];
        }

        node.isEndOfWord = true;
    }


    // Check prefix
    public boolean startsWith(String prefix) {
        return traverse(prefix) != null;
    }

    // Helper: traverse org.example.trie for a string
    public TrieNode traverse(String s) {
        TrieNode node = root;

        for (char c : s.toCharArray()) {
            int idx = c - 'a';

            if (node.children[idx] == null) {
                return null;
            }

            node = node.children[idx];
        }

        return node;
    }
}