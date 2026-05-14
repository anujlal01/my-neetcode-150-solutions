package org.example.trie;

import java.util.Stack;

/*

Design a data structure that supports adding new words and finding if a string matches any previously added string.

Implement the WordDictionary class:

WordDictionary() Initializes the object.
void addWord(word) Adds word to the data structure, it can be matched later.
bool search(word) Returns true if there is any string in the data structure that matches word or false
otherwise. word may contain dots '.' where dots can be matched with any letter.

example
Explanation
WordDictionary wordDictionary = new WordDictionary();
wordDictionary.addWord("bad");
wordDictionary.addWord("dad");
wordDictionary.addWord("mad");
wordDictionary.search("pad"); // return False
wordDictionary.search("bad"); // return True
wordDictionary.search(".ad"); // return True
wordDictionary.search("b.."); // return True

 */
class AddAndSearch {

    private static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean isEndOfWord;
    }

    private TrieNode root;

    public AddAndSearch() {
        root = new TrieNode();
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

    public boolean search(String word) {
        return dfs(word, 0, root);
    }

    private boolean dfs(String word, int index, TrieNode node) {

        // base case: reached end of word
        if (index == word.length()) {
            return node.isEndOfWord;
        }

        char c = word.charAt(index);

        // Case 1: normal character
        if (c != '.') {
            int idx = c - 'a';

            if (node.children[idx] == null) {
                return false;
            }

            return dfs(word, index + 1, node.children[idx]);
        }

        // Case 2: '.' wildcard → try all paths
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                if (dfs(word, index + 1, node.children[i])) {
                    return true;
                }
            }
        }

        return false;
    }

    //Iterative search without recursion

    private static class State {
        TrieNode node;
        int index;

        State(TrieNode node, int index) {
            this.node = node;
            this.index = index;
        }
    }

    public boolean searchStack(String word) {

        Stack<State> stack = new Stack<>();
        stack.push(new State(root, 0));

        while (!stack.isEmpty()) {

            State curr = stack.pop();
            TrieNode node = curr.node;
            int index = curr.index;

            // reached end of word
            if (index == word.length()) {
                if (node.isEndOfWord) return true;
                continue;
            }

            char c = word.charAt(index);

            // CASE 1: normal character
            if (c != '.') {
                int idx = c - 'a';

                if (node.children[idx] != null) {
                    stack.push(new State(node.children[idx], index + 1));
                }

            }
            // CASE 2: wildcard '.'
            else {
                for (int i = 0; i < 26; i++) {
                    if (node.children[i] != null) {
                        stack.push(new State(node.children[i], index + 1));
                    }
                }
            }
        }

        return false;
    }
}

