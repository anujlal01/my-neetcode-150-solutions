package org.example.snowflake;

import java.util.*;

/**
 * RolePrivileges — computes the final allowed privilege set for every role
 * in a role-hierarchy DAG.
 *
 * PROBLEM RECAP
 * ─────────────
 * • There are n roles, numbered 0 … n-1.
 * • grants[i] = [from, to]  →  role "to" inherits from role "from".
 * • allowedList[i]           →  privileges explicitly granted to role i.
 * • disallowedList[i]        →  privileges explicitly blocked for role i.
 * • Privileges are single uppercase letters ('A' … 'Z').
 *
 * FORMULA
 * ───────
 * finalAllowed(role) =
 *     ( ownAllowed(role)  ∪  ∪{ finalAllowed(parent) | parent grants to role } )
 *     MINUS  ownDisallowed(role)
 *
 * APPROACH
 * ────────
 * Because a role must know the final allowed set of every role it inherits
 * from before it can compute its own, we process roles in TOPOLOGICAL ORDER
 * (parents before children).  Kahn's BFS algorithm is used for the sort.
 *
 * We represent privilege sets as bitmasks (int, 26 bits) for O(1) set
 * union, difference, and membership operations.
 */
public class    Imp_RolePrivileges {

    /**
     * Main entry point.
     *
     * @param n              total number of roles
     * @param grants         grants[i] = {from, to} — "to" inherits from "from"
     * @param allowedList    allowedList[i] = list of privilege chars for role i
     * @param disallowedList disallowedList[i] = list of blocked privilege chars
     * @return answer[i] = sorted list of allowed privilege chars for role i
     */
    public List<List<Character>> findPrivileges(
            int n,
            int[][] grants,
            List<List<Character>> allowedList,
            List<List<Character>> disallowedList) {

        // ── STEP 1 ──────────────────────────────────────────────────────────
        // Convert each role's own allowed / disallowed lists into bitmasks.
        //
        // Bit k (0-indexed from LSB) represents privilege ('A' + k).
        // e.g. 'A' → bit 0, 'B' → bit 1, …, 'Z' → bit 25.
        //
        // Using bitmasks lets us do set-union  with |
        //                         set-difference with & ~
        // in a single CPU instruction instead of iterating over sets.
        // ────────────────────────────────────────────────────────────────────
        int[] ownAllowed      = new int[n]; // bitmask of directly allowed privileges
        int[] ownDisallowed   = new int[n]; // bitmask of directly disallowed privileges
        int[] finalAllowedMask = new int[n]; // will hold the computed final answer

        for (int i = 0; i < n; i++) {
            for (char c : allowedList.get(i)) {
                //this mean shift 1 left by c - 'A' times
                 //so lets a allowed list contains A =0 and B=1  C=2 , D=3
                //c-A  makes 0 and 2
                //ownAllowed[0] first iteration for A and  i = 0 =   00000001
                //ownAllowed[0] first iteration for B and  i = 0 = 00000001 | 0000 0010 = 00000011
                //ownAllowed[0] first iteration for C and  i = 0 = 00000011 | 0000 0100 = 00000111
                //ownAllowed[0] first iteration for D and  i = 0 = 00000111 | 0000 1000 = 00001111
                //so basicall each char represent bit in a bitset and set to 1 if present
                ownAllowed[i] |= (1 << (c - 'A'));
            }
            for (char c : disallowedList.get(i)) {
                ownDisallowed[i] |= (1 << (c - 'A'));
            }
            // Initialise finalAllowed with the role's own allowed set.
            // We will OR-in inherited bits as we process parents in topo order.
            finalAllowedMask[i] = ownAllowed[i];
        }

        // ── STEP 2 ──────────────────────────────────────────────────────────
        // Build the adjacency list and compute in-degrees for Kahn's algorithm.
        //
        // Edge direction: from  →  to
        //   "from" is the PARENT (grants privileges)
        //   "to"   is the CHILD  (inherits privileges)
        //
        // For topological sort we need to process every parent before its
        // children, so in-degree counts the number of parents a role has.
        // ────────────────────────────────────────────────────────────────────
        List<List<Integer>> children = new ArrayList<>(); // children[i] = list of roles that inherit from i
        int[] inDegree = new int[n];                      // number of parents for each role

        for (int i = 0; i < n; i++) {
            children.add(new ArrayList<>());
        }

        for (int[] grant : grants) {
            int from = grant[0]; // parent role
            int to   = grant[1]; // child role (inherits from parent)

            children.get(from).add(to);
            inDegree[to]++;     // child has one more parent to wait for    A-> [X,Y.S]   indegre[X]= 1, similary for Y and S
        }

        // ── STEP 3 ──────────────────────────────────────────────────────────
        // Kahn's BFS topological sort.
        //
        // Seed the queue with all roles that have NO parents (in-degree == 0).
        // These roles only have their own allowedList — nothing to inherit yet.
        // ────────────────────────────────────────────────────────────────────
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
            }
        }

        // ── STEP 4 ──────────────────────────────────────────────────────────
        // Process each role in topological order.
        //we poll form queue when degree becomes zero is we have processed all its parent
        //
        // When we dequeue a role (call it "parent"), all of its own parents
        // have already been processed, so finalAllowedMask[parent] is complete.
        //
        // We then propagate parent's final allowed set to each of its children:
        //   child.finalAllowed |= parent.finalAllowed
        //
        // After decrementing the child's in-degree, if it reaches 0, all of
        // the child's parents are done → enqueue the child for processing.
        // ────────────────────────────────────────────────────────────────────
        while (!queue.isEmpty()) {
            int parent = queue.poll();

            for (int child : children.get(parent)) {
                // Inherit: child gains every privilege the parent was allowed.
                // We do NOT subtract disallowedList yet — we accumulate first,
                // then subtract at the very end so that a role's own disallow
                // can block privileges coming from ANY ancestor.
                finalAllowedMask[child] |= finalAllowedMask[parent];

                // One more parent of 'child' has been processed.
                inDegree[child]--;

                if (inDegree[child] == 0) {
                    // All parents of 'child' are done — safe to process child.
                    queue.offer(child);
                }
            }
        }

        // ── STEP 5 ──────────────────────────────────────────────────────────
        // Apply each role's own disallowedList AFTER all inheritance is done.
        //
        // finalAllowed(role) = accumulated mask  MINUS  ownDisallowed(role)
        //
        // Bitwise:  finalAllowedMask[i] &= ~ownDisallowed[i]
        //   ~ownDisallowed[i]  flips the disallowed bits to 0,
        //   AND-ing clears those bits in the final mask.
        // ────────────────────────────────────────────────────────────────────
        for (int i = 0; i < n; i++) {
            finalAllowedMask[i] &= ~ownDisallowed[i];
        }

        // ── STEP 6 ──────────────────────────────────────────────────────────
        // Convert each role's bitmask back to a sorted list of Characters.
        //
        // We iterate bits 0 → 25 (i.e. 'A' → 'Z') so the output is naturally
        // sorted in alphabetical order.
        // ────────────────────────────────────────────────────────────────────
        List<List<Character>> answer = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            List<Character> privileges = new ArrayList<>();
            for (int bit = 0; bit < 26; bit++) {
                if ((finalAllowedMask[i] & (1 << bit)) != 0) {
                    privileges.add((char) ('A' + bit));
                }
            }
            answer.add(privileges);
        }

        return answer;
    }

    // ════════════════════════════════════════════════════════════════════════
    // TESTS
    // ════════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        Imp_RolePrivileges solver = new Imp_RolePrivileges();

        // ── TEST 1: The example from the problem image ───────────────────────
        // Roles:
        //   0 = Admin          allowedList: [E]        disallowedList: []
        //   1 = Student        allowedList: [V, P]     disallowedList: []
        //   2 = ExchangeStudent allowedList: []         disallowedList: [P]
        //
        // grants: Student (1) → ExchangeStudent (2)
        //   i.e. ExchangeStudent inherits from Student
        //
        // System privileges (for context): V = View grades, E = Edit grades,
        //                                  P = Pay fees
        //
        // Expected:
        //   Admin (0)           → [E]
        //   Student (1)         → [V, P]
        //   ExchangeStudent (2) → [V]   (inherits V,P from Student; P blocked)
        // ─────────────────────────────────────────────────────────────────────
        System.out.println("=== TEST 1: Image example ===");

        int n1 = 3;
        int[][] grants1 = { {1, 2} }; // Student grants to ExchangeStudent

        List<List<Character>> allowed1 = Arrays.asList(
                Arrays.asList('E'),       // Admin
                Arrays.asList('V', 'P'),  // Student
                Collections.emptyList()   // ExchangeStudent (own = nothing)
        );
        List<List<Character>> disallowed1 = Arrays.asList(
                Collections.emptyList(),  // Admin
                Collections.emptyList(),  // Student
                Arrays.asList('P')        // ExchangeStudent blocks Pay fees
        );

        List<List<Character>> result1 = solver.findPrivileges(n1, grants1, allowed1, disallowed1);
        System.out.println("Admin (0)            : " + result1.get(0)); // [E]
        System.out.println("Student (1)          : " + result1.get(1)); // [P, V]
        System.out.println("ExchangeStudent (2)  : " + result1.get(2)); // [V]
        System.out.println();

        // ── TEST 2: Multi-level chain ─────────────────────────────────────────
        // Roles:
        //   0 = Root    allowedList: [A, B, C]   disallowedList: []
        //   1 = Mid     allowedList: [D]          disallowedList: [B]
        //   2 = Leaf    allowedList: []            disallowedList: [C]
        //
        // grants: Root(0) → Mid(1) → Leaf(2)
        //
        // Expected:
        //   Root (0) → [A, B, C]
        //   Mid  (1) → Root's {A,B,C} ∪ own {D} − disallow{B} = [A, C, D]
        //   Leaf (2) → Mid's {A,C,D} ∪ own {} − disallow{C}   = [A, D]
        // ─────────────────────────────────────────────────────────────────────
        System.out.println("=== TEST 2: Multi-level chain ===");

        int n2 = 3;
        int[][] grants2 = { {0, 1}, {1, 2} }; // Root→Mid, Mid→Leaf

        List<List<Character>> allowed2 = Arrays.asList(
                Arrays.asList('A', 'B', 'C'),
                Arrays.asList('D'),
                Collections.emptyList()
        );
        List<List<Character>> disallowed2 = Arrays.asList(
                Collections.emptyList(),
                Arrays.asList('B'),
                Arrays.asList('C')
        );

        List<List<Character>> result2 = solver.findPrivileges(n2, grants2, allowed2, disallowed2);
        System.out.println("Root (0) : " + result2.get(0)); // [A, B, C]
        System.out.println("Mid  (1) : " + result2.get(1)); // [A, C, D]  — inherits {A,B,C}, adds D, blocks B
        System.out.println("Leaf (2) : " + result2.get(2)); // [A, D]     — inherits {A,C,D} from Mid, blocks C
        System.out.println();

        // ── TEST 3: Multiple parents (diamond / fan-in) ───────────────────────
        // Roles:
        //   0 = RoleA   allowedList: [A, B]   disallowedList: []
        //   1 = RoleB   allowedList: [C, D]   disallowedList: []
        //   2 = RoleC   allowedList: []         disallowedList: [B]
        //
        // grants: RoleA(0)→RoleC(2),  RoleB(1)→RoleC(2)
        // RoleC inherits from BOTH RoleA and RoleB.
        //
        // Expected:
        //   RoleA (0) → [A, B]
        //   RoleB (1) → [C, D]
        //   RoleC (2) → {A,B} ∪ {C,D} − {B} = [A, C, D]
        // ─────────────────────────────────────────────────────────────────────
        System.out.println("=== TEST 3: Multiple parents (fan-in) ===");

        int n3 = 3;
        int[][] grants3 = { {0, 2}, {1, 2} }; // A→C, B→C

        List<List<Character>> allowed3 = Arrays.asList(
                Arrays.asList('A', 'B'),
                Arrays.asList('C', 'D'),
                Collections.emptyList()
        );
        List<List<Character>> disallowed3 = Arrays.asList(
                Collections.emptyList(),
                Collections.emptyList(),
                Arrays.asList('B')
        );

        List<List<Character>> result3 = solver.findPrivileges(n3, grants3, allowed3, disallowed3);
        System.out.println("RoleA (0) : " + result3.get(0)); // [A, B]
        System.out.println("RoleB (1) : " + result3.get(1)); // [C, D]
        System.out.println("RoleC (2) : " + result3.get(2)); // [A, C, D]
        System.out.println();

        // ── TEST 4: Disallow blocks own directly-assigned privilege ───────────
        // Roles:
        //   0 = Odd   allowedList: [A, B]   disallowedList: [A]
        //
        // No grants.
        //
        // Expected:
        //   Odd (0) → own{A,B} − disallow{A} = [B]
        // ─────────────────────────────────────────────────────────────────────
        System.out.println("=== TEST 4: Disallow blocks own privilege ===");

        int n4 = 1;
        int[][] grants4 = {};

        List<List<Character>> allowed4    = Arrays.asList(Arrays.asList('A', 'B'));
        List<List<Character>> disallowed4 = Arrays.asList(Arrays.asList('A'));

        List<List<Character>> result4 = solver.findPrivileges(n4, grants4, allowed4, disallowed4);
        System.out.println("Odd (0) : " + result4.get(0)); // [B]
    }
}
