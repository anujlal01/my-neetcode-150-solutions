package org.example.graphs;
/*
Hard

A transformation sequence from word beginWord to word endWord using a dictionary wordList is a
sequence of words beginWord -> s1 -> s2 -> ... -> sk such that:

Every adjacent pair of words differs by a single letter.
Every si for 1 <= i <= k is in wordList. Note that beginWord does not need to be in wordList.
sk == endWord

Given two words, beginWord and endWord, and a dictionary wordList, return the number of words
in the shortest transformation sequence from beginWord to endWord, or 0 if no such sequence exists.

Example 1:

Input: beginWord = "hit", endWord = "cog", wordList = ["hot","dot","dog","lot","log","cog"]
Output: 5
Explanation: One shortest transformation sequence is "hit" -> "hot" -> "dot" -> "dog" -> cog", which is 5 words long.
Example 2:

Input: beginWord = "hit", endWord = "cog", wordList = ["hot","dot","dog","lot","log"]
Output: 0
Explanation: The endWord "cog" is not in wordList, therefore there is no valid transformation sequence.

 */

import java.util.*;

public class WordLadder {
    /*
    You have a start word and an end word. Each step you can change exactly one letter.
    Every word you land on must exist in the dictionary. Find the shortest path from start to end,
    return its length.
    hit → hot → dot → dog → cog
    1     2     3     4     5   ← answer is 5 (count of words, not steps)

This is a shortest path problem on an unweighted graph. BFS is the right tool because:
DFS → explores one full path before trying others → might find a long path first
BFS → explores level by level → GUARANTEES shortest path first
Think of it as ripples in water — BFS expands outward one step at a time.

The key insight — how to find neighbors
For each word, generate all possible one-letter changes and check if they exist in the dictionary:
"hit" → try changing each position:
  pos 0: ait, bit, cit ... hot? no   wit? no
  pos 1: hat, hbt, hct ... hot? no   hut? no
  pos 2: hia, hib, hic ... hid? yes  hot? yes ✓

Walking through Example 1
wordList = ["hot","dot","dog","lot","log","cog"]
Start: "hit"   End: "cog"

Level 1:  [hit]                         length=1
Level 2:  [hot]                         length=2
Level 3:  [dot, lot]                    length=3
Level 4:  [dog, log]                    length=4
Level 5:  [cog]  ← found! return 5     length=5

Algo steps

1. Put all words from wordList into a HashSet so we can check if a word exists in O(1) time
2. If endWord is not in the set → return 0 immediately, no solution possible
3. Create a queue and put beginWord in it
4. Create a visited set and put beginWord in it so we never revisit it
5.Set length = 1 because beginWord itself counts as the first word


6: BFS Loop — keep going until queue is empty

    Take a snapshot of how many words are currently in the queue — this is your current level size
    Process every word at the current level one by one:
    For each word at this level:
        Pull the word out of the queue
        Convert it to a character array so we can modify individual letters
        For each position in the word (pos 0, pos 1, pos 2 ...):

    Save the original letter at this position
    Try replacing it with every letter a to z:

    Skip if the new letter is the same as the original
    Build the new word with the replaced letter
    If new word == endWord → return length + 1 , shortest path found!
    If new word exists in dictionary AND has not been visited:
        Mark it as visited
        Add it to the queue for the next level
        Restore the original letter before moving to next position
    After processing all words at this level → increment length by 1


End
*/


    public static void main(String[] args) {
        // Example 1
        String beginWord1 = "hit";
        String endWord1 = "cog";
        List<String> wordList1 = Arrays.asList("hot", "dot", "dog", "lot", "log", "cog");
        System.out.println("Example 1 Output: " + ladderLength(beginWord1, endWord1, wordList1)); // 5

        // Example 2
        String beginWord2 = "hit";
        String endWord2 = "cog";
        List<String> wordList2 = Arrays.asList("hot", "dot", "dog", "lot", "log");
        System.out.println("Example 2 Output: " + ladderLength(beginWord2, endWord2, wordList2)); // 0
    }

    public static int ladderLength(String beginWord, String endWord, List<String> wordList) {

        // ─────────────────────────────────────────────
        // STEP 1: Put wordList into a HashSet
        // We do this because checking "does this word exist?"
        // on a List is O(n) every time.
        // A HashSet gives us O(1) lookup — much faster.
        // ─────────────────────────────────────────────
        Set<String> wordSet = new HashSet<>(wordList);

        // ─────────────────────────────────────────────
        // STEP 2: Early exit — if endWord is not in the
        // dictionary at all, there is no possible path.
        // No point doing any BFS work.
        // ─────────────────────────────────────────────
        if (!wordSet.contains(endWord)) return 0;

        // ─────────────────────────────────────────────
        // STEP 3: Create the BFS queue and add beginWord
        // The queue holds the "frontier" — all words
        // we need to explore at the current level.
        // ─────────────────────────────────────────────
        Queue<String> queue = new LinkedList<>();
        queue.offer(beginWord);

        // ─────────────────────────────────────────────
        // STEP 4: Create a visited set and add beginWord
        // This prevents us from going back to a word
        // we already explored — avoids infinite loops
        // and revisiting longer paths to the same word.
        // ─────────────────────────────────────────────
        Set<String> visited = new HashSet<>();
        visited.add(beginWord);

        // ─────────────────────────────────────────────
        // STEP 5: Initialize length to 1
        // beginWord itself counts as the first word
        // in the sequence, so we start counting at 1.
        // ─────────────────────────────────────────────
        int length = 1;

        // ─────────────────────────────────────────────
        // STEP 6: BFS main loop
        // Keep processing until the queue is empty.
        // If queue empties without finding endWord,
        // there is no valid transformation sequence.
        // ─────────────────────────────────────────────
        while (!queue.isEmpty()) {

            // ─────────────────────────────────────────
            // STEP 7: Capture current level size
            // All words currently in the queue belong
            // to the same BFS level (same distance from
            // beginWord). We process exactly this many
            // words before incrementing length.
            // ─────────────────────────────────────────
            int levelSize = queue.size();

            // ─────────────────────────────────────────
            // STEP 8: Process every word at this level
            // ─────────────────────────────────────────
            for (int i = 0; i < levelSize; i++) {

                // ─────────────────────────────────────
                // STEP 9: Pull the next word from queue
                // This is the word we will try to
                // transform by changing one letter.
                // ─────────────────────────────────────
                String currentWord = queue.poll();

                // ─────────────────────────────────────
                // STEP 10: Convert word to char array
                // We need to modify individual letters,
                // which is easier on a char array than
                // on an immutable String.
                // ─────────────────────────────────────
                char[] chars = currentWord.toCharArray();

                // ─────────────────────────────────────
                // STEP 11: Try changing each position
                // For a word of length L, we try
                // positions 0, 1, 2 ... L-1 one by one.
                // ─────────────────────────────────────
                for (int pos = 0; pos < chars.length; pos++) {

                    // ─────────────────────────────────
                    // STEP 12: Save the original letter
                    // We need to restore it after trying
                    // all 26 replacements at this position
                    // so the next position starts fresh.
                    // ─────────────────────────────────
                    char originalChar = chars[pos];

                    // ─────────────────────────────────
                    // STEP 13: Try all 26 letters a-z
                    // at this position
                    // ─────────────────────────────────
                    for (char c = 'a'; c <= 'z'; c++) {

                        // ─────────────────────────────
                        // STEP 14: Skip if same letter
                        // No point making a "change"
                        // that results in the same word.
                        // ─────────────────────────────
                        if (c == originalChar) continue;

                        // ─────────────────────────────
                        // STEP 15: Place the new letter
                        // and build the new word string
                        // ─────────────────────────────
                        chars[pos] = c;
                        String newWord = new String(chars);

                        // ─────────────────────────────
                        // STEP 16: Check if we reached
                        // the endWord. If yes, we are
                        // done — return length + 1
                        // (+1 because endWord is the
                        // next word after current level)
                        // ─────────────────────────────
                        if (newWord.equals(endWord)) return length + 1;

                        // ─────────────────────────────
                        // STEP 17: If newWord is in the
                        // dictionary AND not visited yet
                        // → mark visited and add to queue
                        // so we explore it next level.
                        // We mark visited HERE (not when
                        // popped) to avoid adding the
                        // same word to queue multiple times.
                        // ─────────────────────────────
                        if (wordSet.contains(newWord) && !visited.contains(newWord)) {
                            visited.add(newWord);
                            queue.offer(newWord);
                        }
                    }

                    // ─────────────────────────────────
                    // STEP 18: Restore the original letter
                    // before moving to the next position.
                    // Without this, the next position
                    // would start from a corrupted word.
                    // Example: "hit" → changed pos 0 to
                    // 'a' → "ait" → must restore to "hit"
                    // before trying pos 1.
                    // ─────────────────────────────────
                    chars[pos] = originalChar;
                }
            }

            // ─────────────────────────────────────────
            // STEP 19: All words at this level processed
            // Increment length to move to the next level.
            // Every word added to queue in this iteration
            // is one step further from beginWord.
            // ─────────────────────────────────────────
            length++;
        }

        // ─────────────────────────────────────────────
        // STEP 20: Queue is empty, endWord never found
        // No valid transformation sequence exists.
        // Return 0 as specified by the problem.
        // ─────────────────────────────────────────────
        return 0;
    }

    //if we have start word = eat   and dictionary contain hat, jat , bat, in for loop of all char
    // all three eat,hat,jat,bat will be added in the queue for first char
    // we do the same for next position
    //whenever we find word, we add in teh queue
    // we always process all nodes at same level by level
    //then we increase length++
    //
    //then we go to whil loop -  for processing this level workds

}

