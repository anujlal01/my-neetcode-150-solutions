package org.example.snowflake;

/*
LeetCode 588: Design In-Memory File System
You need to scheduler.txt an in-memory file system that supports basic file and directory operations,
similar to how a Unix/Linux file system works.
You need to implement the FileSystem class with four methods:
ls(String path) — If path is a file, return a list with just that file's name. If path is a directory,
return a list of
 all files and directories directly inside it. The result must be sorted lexicographically.
mkdir(String path) — Creates a directory at the given path. If intermediate directories don't exist,
create them too (like mkdir -p in Unix).
addContentToFile(String filePath, String content) — If the file doesn't exist, create it and add the
content. If it already exists, append the content to it.
readContentFromFile(String filePath) — Returns the content of the file at the given path.

You need to implement the FileSystem class with four methods:

ls(String path) — If path is a file, return a list with just that file's name.
If path is a directory, return a list of all files and directories directly inside it.
The result must be sorted lexicographically.

mkdir(String path) — Creates a directory at the given path. If intermediate directories don't exist,
create them too (like mkdir -p in Unix).

addContentToFile(String filePath, String content) — If the file doesn't exist, create it and add the content.
If it already exists, append the content to it.
readContentFromFile(String filePath) — Returns the content of the file at the given path.

A few important details:

All paths are absolute and start with /.
The root directory / always exists.
Directory and file names only contain lowercase letters and digits.
You will not create a file and directory with the same name under the same path.

Example:
FileSystem fs = new FileSystem();

fs.ls("/")                        // returns []  (root is empty)
fs.mkdir("/a/b/c")                // creates dirs a, a/b, a/b/c
fs.addContentToFile("/a/b/c/d", "hello")  // creates file d with "hello"
fs.ls("/")                        // returns ["a"]
fs.readContentFromFile("/a/b/c/d")        // returns "hello"
fs.addContentToFile("/a/b/c/d", " world") // appends to file d
fs.readContentFromFile("/a/b/c/d")        // returns "hello world"
The core data structure: A Trie (prefix tree) where each node represents either a directory or a file, stores its children as a map, and optionally stores file content if it's a file node.
That's the problem statement. Want me to walk through the Trie scheduler.txt with an example, then write the runnable Java code?
 */


import java.util.*;

public class Imp_FileSystem {
    /*
    The Data Structure: Trie (Prefix Tree)
    A file system path like /a/b/c/d is naturally hierarchical — each / separated part is one level deeper.
    This maps perfectly to a Trie, where:

    Each node represents one directory or file
    Each node has a map of children (name → child node)
    Each node optionally stores file content (empty string if it's a directory)
    Each node has a flag indicating if it's a file or directory

    Node {
       Map<String, Node> children   // "a" → Node, "b" → Node, etc.
        String content               // "" for directories, actual text for files
       boolean isFile               // true if file, false if directory
    }
     */


    // Each node represents either a file or a directory
    static class Node {
        Map<String, Node> children = new HashMap<>();
        String content = "";    // empty for directories, text for files
        boolean isFile = false; // false = directory, true = file
    }

    // Root node — always exists, represents "/"
    private Node root;

    public Imp_FileSystem() {
        root = new Node();
    }

    // ----------------------------------------------------------------
    // ls: list contents of a directory, or name of a file
    // ----------------------------------------------------------------
    public List<String> ls(String path) {
        Node node = walkTo(path);
        List<String> result = new ArrayList<>();

        if (node.isFile) {
            // path points to a file → return just the file's name
            result.add(lastSegment(path));
        } else {
            // path points to a directory → return sorted children names
            result.addAll(node.children.keySet());
            Collections.sort(result);
        }

        return result;
    }

    private String lastSegment(String path) {
        String[] parts = path.split("/");
        if (parts.length == 0) {
            return "";
        }
        return parts[parts.length - 1];
    }

    // ----------------------------------------------------------------
    // mkdir: create directories along the path, including intermediates
    // ----------------------------------------------------------------
    public void mkdir(String path) {
        // walkTo already creates missing nodes as directories
        walkTo(path);
    }

    // ----------------------------------------------------------------
    // addContentToFile: create file if needed, then append content
    // ----------------------------------------------------------------
    public void addContentToFile(String filePath, String content) {
        String[] parts = splitPath(filePath);
        Node current = root;

        // Walk through all parts except the last (those are directories)
        for (int i = 0; i < parts.length - 1; i++) {
            String part = parts[i];
            if (!current.children.containsKey(part)) {
                current.children.put(part, new Node()); // create missing dir
            }
            current = current.children.get(part);
        }

        // Last part is the file name
        String fileName = parts[parts.length - 1];
        if (!current.children.containsKey(fileName)) {
            // File doesn't exist yet → create it
            Node fileNode = new Node();
            fileNode.isFile = true;
            current.children.put(fileName, fileNode);
        }

        // Append content (works for both new and existing files)
        current.children.get(fileName).content += content;
    }

    // ----------------------------------------------------------------
    // readContentFromFile: return the file's content
    // ----------------------------------------------------------------
    public String readContentFromFile(String filePath) {
        Node node = walkTo(filePath);
        return node.content;
    }

    // ----------------------------------------------------------------
    // Helper: walk the trie from root to the node at the given path
    // Creates missing directory nodes along the way
    // ----------------------------------------------------------------
    private Node walkTo(String path) {
        String[] parts = path.split("/");
        Node current = root;

        for (String part : parts) {
            if (!current.children.containsKey(part)) {
                // Node doesn't exist → create as directory
                current.children.put(part, new Node());
            }
            current = current.children.get(part);
        }

        return current; // returns root if path was "/"
    }

    // ----------------------------------------------------------------
    // Helper: split path by "/" and filter out empty strings
    // "/a/b/c" → ["a", "b", "c"]
    // "/"      → []
    // ----------------------------------------------------------------
    private String[] splitPath(String path) {
        // split by "/" gives ["", "a", "b", "c"] for "/a/b/c"
        // filter empty strings using stream
        return java.util.Arrays.stream(path.split("/"))
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    // ----------------------------------------------------------------
    // Main: test all operations
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        Imp_FileSystem fs = new Imp_FileSystem();

        // Test 1: ls on empty root
        System.out.println("ls('/')             : " + fs.ls("/"));           // []

        // Test 2: mkdir creates intermediate directories
        fs.mkdir("/a/b/c");
        System.out.println("ls('/')  after mkdir: " + fs.ls("/"));           // [a]
        System.out.println("ls('/a')            : " + fs.ls("/a"));          // [b]
        System.out.println("ls('/a/b')          : " + fs.ls("/a/b"));        // [c]
        System.out.println("ls('/a/b/c')        : " + fs.ls("/a/b/c"));      // []

        // Test 3: addContentToFile creates file and adds content
        fs.addContentToFile("/a/b/c/d", "hello");
        System.out.println("ls('/a/b/c')        : " + fs.ls("/a/b/c"));      // [d]
        System.out.println("read '/a/b/c/d'     : " + fs.readContentFromFile("/a/b/c/d")); // hello

        // Test 4: addContentToFile appends to existing file
        fs.addContentToFile("/a/b/c/d", " world");
        System.out.println("read '/a/b/c/d'     : " + fs.readContentFromFile("/a/b/c/d")); // hello world

        // Test 5: ls on a file path returns just the file name
        System.out.println("ls('/a/b/c/d')      : " + fs.ls("/a/b/c/d"));   // [d]

        // Test 6: multiple files in same directory, ls returns sorted
        fs.addContentToFile("/a/b/c/z", "last");
        fs.addContentToFile("/a/b/c/e", "middle");
        System.out.println("ls('/a/b/c')        : " + fs.ls("/a/b/c"));      // [d, e, z]

        // Test 7: mkdir creates file alongside existing structure
        fs.mkdir("/x/y");
        fs.addContentToFile("/x/y/file", "data");
        System.out.println("ls('/')             : " + fs.ls("/"));           // [a, x]
        System.out.println("read '/x/y/file'    : " + fs.readContentFromFile("/x/y/file")); // data
    }
}

