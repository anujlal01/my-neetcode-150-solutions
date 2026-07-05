mkdir -p ~/.claude/skills/java-repo-setup && cat > ~/.claude/skills/java-repo-setup/SKILL.md << 'SKILLEOF'
---
name: java-repo-setup
description: Full Java repo setup pipeline — write JUnit 5 tests for
             all classes, generate README.md, initialize git, commit
             and push to GitHub. Use when the user wants to set up a
             Java repo, write tests for Java files, create README for
             a Java project, or push Java code to GitHub.
disable-model-invocation: true
allowed-tools: Bash(mvn *) Bash(git *) Bash(find *) Bash(cat *) Bash(mkdir *) Bash(touch *) Bash(echo *)
---

# Java Repo Setup Pipeline

## Project constants
- Project root: /Users/anujlal/interview
- Test root: /Users/anujlal/interview/src/test/java/org/example
- Main root: /Users/anujlal/interview/src/main/java/org/example
- GitHub repo: https://github.com/anujlal01/my-neetcode-150-solutions
- GitHub user: anujlal01
- Token env var: $GITHUB_TOKEN

## Packages to process (in order)
1. ArraysAndHashing
2. twopointers
3. slidingwindow
4. stack
5. BinarySearch
6. LinkedList
7. tree
8. trie
9. heap
10. intervals
11. greedy
12. backtracking
13. graphs
14. advancegraph
15. dynamic
16. BitManipulation
17. MathOrGeometry
18. miscDSA

---

## Phase 1: Write JUnit 5 Tests — Package by Package

Process ONE package at a time. For each package:

### 1a. Read all Java files in the package
```bash
find /Users/anujlal/interview/src/main/java/org/example/<PACKAGE> -name "*.java"
```

For each file read it carefully and identify public methods.
Skip: main(), constructors, private methods, utility/data classes
(TreeNode.java, ListNode.java, Pair.java).

### 1b. Create test directory
```bash
mkdir -p /Users/anujlal/interview/src/test/java/org/example/<PACKAGE>
```

### 1c. Write test file for each class

Naming: TwoSum.java -> TwoSumTest.java (match exact casing)

Write exactly 2-3 tests per class:
- Test 1: happy path — typical valid input
- Test 2: edge case — empty, single element, zero, negative
- Test 3: boundary — null check or largest valid input

Test file template:
```java
package org.example.<PACKAGE>;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class <ClassName>Test {

    @Test
    void test_<methodName>_<scenario>() {
        // arrange
        <ClassName> solution = new <ClassName>();

        // act + assert
        assertEquals(<expected>, solution.<methodName>(<input>));
    }
}
```

Special rules:
- Tree problems: build trees with new TreeNode(val), import org.example.tree.TreeNode
- LinkedList problems: build lists with new ListNode(val), import org.example.LinkedList.ListNode
- Classes with only main() and no other public methods: skip entirely
- Fix compilation errors by fixing the TEST not the source file

### 1d. Run tests for this package only
```bash
cd /Users/anujlal/interview && mvn test -Dtest="org.example.<PACKAGE>.*Test" -q 2>&1 | tail -20
```

### 1e. Fix any failures then re-run until 100% pass

### 1f. Report package result
