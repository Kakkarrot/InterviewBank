package circle;


import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.fail;


public class TestCase {

    @Test
    public void testPart1() {
        System.out.println("\n====================");
        System.out.println("Part 1 Tests");
        System.out.println("====================");

        BankingSystem bank = new BankingSystemImpl();

        assertEquals("create alice", true, bank.createAccountPart1(1, "alice"));
        assertEquals("duplicate alice rejected", false, bank.createAccountPart1(2, "alice"));
        assertEquals("create bob", true, bank.createAccountPart1(3, "bob"));

        assertEquals("deposit 100 into alice", Optional.of(100), bank.depositPart1(4, "alice", 100));
        assertEquals("deposit into nonexistent charlie fails", Optional.empty(), bank.depositPart1(5, "charlie", 50));

        assertEquals("transfer 30 alice -> bob", Optional.of(70), bank.transferPart1(6, "alice", "bob", 30));
        assertEquals("transfer too much from alice fails", Optional.empty(), bank.transferPart1(7, "alice", "bob", 100));
        assertEquals("self-transfer alice -> alice fails", Optional.empty(), bank.transferPart1(8, "alice", "alice", 10));
        assertEquals("transfer to missing account fails", Optional.empty(), bank.transferPart1(9, "alice", "charlie", 10));

        assertEquals("deposit 0 confirms alice final balance", Optional.of(70), bank.depositPart1(10, "alice", 0));
        assertEquals("deposit 0 confirms bob final balance", Optional.of(30), bank.depositPart1(11, "bob", 0));

        System.out.println("\n✅ Part 1 passed.");
    }

    @Test
    public void testPart2() {
        System.out.println("\n====================");
        System.out.println("Part 2 Tests");
        System.out.println("====================");

        BankingSystem bank = new BankingSystemImpl();

        assertEquals("create alice", true, bank.createAccountPart1(1, "alice"));
        assertEquals("create bob", true, bank.createAccountPart1(2, "bob"));
        assertEquals("create charlie", true, bank.createAccountPart1(3, "charlie"));

        assertEquals("deposit 200 into alice", Optional.of(200), bank.depositPart1(4, "alice", 200));
        assertEquals("deposit 100 into bob", Optional.of(100), bank.depositPart1(5, "bob", 100));
        assertEquals("deposit 100 into charlie", Optional.of(100), bank.depositPart1(6, "charlie", 100));

        assertEquals("transfer 50 alice -> bob", Optional.of(150), bank.transferPart1(7, "alice", "bob", 50));
        assertEquals("transfer 30 alice -> charlie", Optional.of(120), bank.transferPart1(8, "alice", "charlie", 30));
        assertEquals("transfer 40 bob -> charlie", Optional.of(110), bank.transferPart1(9, "bob", "charlie", 40));

        assertEquals(
                "top 3 activity sorted by outgoing amount",
                List.of("alice(80)", "bob(40)", "charlie(0)"),
                bank.topActivityPart2(10, 3)
        );

        System.out.println("\n--- Tie-break test ---");

        BankingSystem tieBank = new BankingSystemImpl();

        assertEquals("create c", true, tieBank.createAccountPart1(1, "c"));
        assertEquals("create a", true, tieBank.createAccountPart1(2, "a"));
        assertEquals("create b", true, tieBank.createAccountPart1(3, "b"));

        assertEquals("deposit 100 into a", Optional.of(100), tieBank.depositPart1(4, "a", 100));
        assertEquals("deposit 100 into b", Optional.of(100), tieBank.depositPart1(5, "b", 100));
        assertEquals("deposit 100 into c", Optional.of(100), tieBank.depositPart1(6, "c", 100));

        assertEquals("transfer 20 a -> c", Optional.of(80), tieBank.transferPart1(7, "a", "c", 20));
        assertEquals("transfer 20 b -> c", Optional.of(80), tieBank.transferPart1(8, "b", "c", 20));

        assertEquals(
                "activity tie breaks by account ID ascending",
                List.of("a(20)", "b(20)", "c(0)"),
                tieBank.topActivityPart2(9, 3)
        );

        System.out.println("\n✅ Part 2 passed.");
    }

    @Test
    public void testPart3() {
        System.out.println("\n====================");
        System.out.println("Part 3 Tests");
        System.out.println("====================");

        BankingSystem bank = new BankingSystemImpl();

        assertEquals("create alice", true, bank.createAccountPart1(1, "alice"));
        assertEquals("deposit 100 into alice", Optional.of(100), bank.depositPart1(2, "alice", 100));

        assertEquals(
                "schedule payment1 for alice: 40 due at t=8",
                "payment1",
                bank.schedulePaymentPart3(3, "alice", 40, 5)
        );

        assertEquals(
                "schedule payment2 for alice: 80 due at t=8",
                "payment2",
                bank.schedulePaymentPart3(4, "alice", 80, 4)
        );

        // At timestamp 8:
        // payment1 succeeds: 100 -> 60
        // payment2 fails: insufficient funds
        // then deposit runs: 60 -> 70
        assertEquals(
                "at t=8 scheduled payments execute before deposit 10",
                Optional.of(70),
                bank.depositPart1(8, "alice", 10)
        );

        assertEquals(
                "executed payment1 cannot be canceled later",
                false,
                bank.cancelPaymentPart3(9, "alice", "payment1")
        );

        assertEquals(
                "failed-but-processed payment2 cannot be canceled later",
                false,
                bank.cancelPaymentPart3(10, "alice", "payment2")
        );

        assertEquals(
                "successful scheduled payment counts toward activity",
                List.of("alice(40)"),
                bank.topActivityPart2(11, 1)
        );

        assertEquals(
                "schedule payment3 for alice: 20 due at t=17",
                "payment3",
                bank.schedulePaymentPart3(12, "alice", 20, 5)
        );

        assertEquals(
                "cancel pending payment3",
                true,
                bank.cancelPaymentPart3(13, "alice", "payment3")
        );

        assertEquals(
                "canceling payment3 again fails",
                false,
                bank.cancelPaymentPart3(14, "alice", "payment3")
        );

        assertEquals(
                "canceled payment3 does not execute at t=17",
                Optional.of(70),
                bank.depositPart1(17, "alice", 0)
        );

        assertEquals("create bob", true, bank.createAccountPart1(18, "bob"));

        assertEquals(
                "schedule payment4 for alice: 10 due at t=24",
                "payment4",
                bank.schedulePaymentPart3(19, "alice", 10, 5)
        );

        assertEquals(
                "bob cannot cancel alice's payment4",
                false,
                bank.cancelPaymentPart3(20, "bob", "payment4")
        );

        assertEquals(
                "nonexistent charlie cannot schedule payment",
                "",
                bank.schedulePaymentPart3(21, "charlie", 50, 3)
        );

        assertEquals(
                "payment4 executes before deposit 0 at t=24",
                Optional.of(60),
                bank.depositPart1(24, "alice", 0)
        );

        assertEquals(
                "executed payment4 cannot be canceled after execution",
                false,
                bank.cancelPaymentPart3(25, "alice", "payment4")
        );

        assertEquals(
                "activity includes payment1 and payment4",
                List.of("alice(50)", "bob(0)"),
                bank.topActivityPart2(26, 2)
        );

        assertEquals(
                "historical lookup before account creation returns empty",
                Optional.empty(),
                bank.getHistoricalBalancePart4(27, "alice", 0)
        );

        System.out.println("\n--- Scheduled payment historical timestamp test ---");

        BankingSystem historyBank = new BankingSystemImpl();

        assertEquals("create hist", true, historyBank.createAccountPart1(1, "hist"));
        assertEquals("deposit 100 into hist", Optional.of(100), historyBank.depositPart1(2, "hist", 100));

        assertEquals(
                "schedule payment1 for hist: 30 due at t=10",
                "payment1",
                historyBank.schedulePaymentPart3(3, "hist", 30, 7)
        );

// Do not call anything at t=10.
// Trigger the scheduled payment late at t=15.
        assertEquals(
                "late trigger at t=15 executes payment due at t=10",
                Optional.of(70),
                historyBank.depositPart1(15, "hist", 0)
        );

        assertEquals(
                "historical balance at due time t=10 includes scheduled payment",
                Optional.of(70),
                historyBank.getHistoricalBalancePart4(16, "hist", 10)
        );

        assertEquals(
                "historical balance before due time t=9 does not include scheduled payment",
                Optional.of(100),
                historyBank.getHistoricalBalancePart4(17, "hist", 9)
        );

        System.out.println("\n✅ Part 3 passed.");
    }

    @Test
    public void testPart4() {
        System.out.println("\n====================");
        System.out.println("Part 4 Tests");
        System.out.println("====================");

        BankingSystem bank = new BankingSystemImpl();

        assertEquals("create A", true, bank.createAccountPart1(1, "A"));
        assertEquals("create B", true, bank.createAccountPart1(2, "B"));
        assertEquals("create C", true, bank.createAccountPart1(3, "C"));

        assertEquals("deposit 100 into A", Optional.of(100), bank.depositPart1(4, "A", 100));
        assertEquals("deposit 50 into B", Optional.of(50), bank.depositPart1(5, "B", 50));
        assertEquals("deposit 200 into C", Optional.of(200), bank.depositPart1(6, "C", 200));

        assertEquals(
                "transfer 30 A -> B",
                Optional.of(70),
                bank.transferPart1(7, "A", "B", 30)
        );
        // A = 70, B = 80, C = 200
        // A activity = 30

        assertEquals(
                "schedule payment1 for B: 20 due at t=18",
                "payment1",
                bank.schedulePaymentPart3(8, "B", 20, 10)
        );

        assertEquals(
                "merge B into A at t=9",
                true,
                bank.mergeAccountsPart4(9, "A", "B")
        );
        // A = 150
        // B inactive
        // pending payment1 should now belong to A

        assertEquals(
                "merge using already-merged B as source fails",
                false,
                bank.mergeAccountsPart4(10, "C", "B")
        );

        assertEquals(
                "merge using already-merged B as target fails",
                false,
                bank.mergeAccountsPart4(11, "B", "C")
        );

        assertEquals(
                "A historical balance at t=5 before transfer and merge",
                Optional.of(100),
                bank.getHistoricalBalancePart4(12, "A", 5)
        );

        assertEquals(
                "B historical balance at t=5 before merge",
                Optional.of(50),
                bank.getHistoricalBalancePart4(13, "B", 5)
        );

        assertEquals(
                "A balance at exact merge timestamp t=9",
                Optional.of(150),
                bank.getHistoricalBalancePart4(14, "A", 9)
        );

        assertEquals(
                "B is unavailable at exact merge timestamp t=9",
                Optional.empty(),
                bank.getHistoricalBalancePart4(15, "B", 9)
        );

        assertEquals(
                "deposit into merged-away B fails",
                Optional.empty(),
                bank.depositPart1(16, "B", 10)
        );

        assertEquals(
                "transfer from merged-away B fails",
                Optional.empty(),
                bank.transferPart1(17, "B", "A", 10)
        );

        assertEquals(
                "transfer to merged-away B fails",
                Optional.empty(),
                bank.transferPart1(18, "C", "B", 50)
        );

        assertEquals(
                "C balance unchanged after failed transfer to merged B",
                Optional.of(200),
                bank.depositPart1(19, "C", 0)
        );

        assertEquals(
                "scheduling payment for merged-away B fails",
                "",
                bank.schedulePaymentPart3(20, "B", 10, 5)
        );

        // payment1 was originally B's payment.
        // It should now withdraw from A at t=18: 150 -> 130.
        // This deposit at t=21 triggers that overdue scheduled payment.
        assertEquals(
                "pending payment from B executes against A after merge",
                Optional.of(130),
                bank.depositPart1(21, "A", 0)
        );

        assertEquals(
                "A historical balance reflects scheduled payment at its due time t=18",
                Optional.of(130),
                bank.getHistoricalBalancePart4(22, "A", 18)
        );

        assertEquals(
                "A historical balance after merge but before scheduled payment remains 150",
                Optional.of(150),
                bank.getHistoricalBalancePart4(23, "A", 17)
        );

        assertEquals(
                "merged-away account ID B cannot be recreated",
                false,
                bank.createAccountPart1(24, "B")
        );

        assertEquals(
                "cannot merge an account into itself",
                false,
                bank.mergeAccountsPart4(25, "A", "A")
        );

        assertEquals(
                "cannot merge with missing account",
                false,
                bank.mergeAccountsPart4(26, "A", "missing")
        );

        assertEquals(
                "top activity excludes merged-away B",
                List.of("A(50)", "C(0)"),
                bank.topActivityPart2(27, 3)
        );

        assertEquals(
                "historical balance before account creation returns empty",
                Optional.empty(),
                bank.getHistoricalBalancePart4(28, "A", 0)
        );

        System.out.println("\n--- Merge outgoing activity test ---");

        BankingSystem activityBank = new BankingSystemImpl();

        assertEquals("create parent", true, activityBank.createAccountPart1(1, "parent"));
        assertEquals("create child", true, activityBank.createAccountPart1(2, "child"));
        assertEquals("create sink", true, activityBank.createAccountPart1(3, "sink"));

        assertEquals("deposit 100 into parent", Optional.of(100), activityBank.depositPart1(4, "parent", 100));
        assertEquals("deposit 100 into child", Optional.of(100), activityBank.depositPart1(5, "child", 100));

        assertEquals(
                "child transfers 40 to sink before merge",
                Optional.of(60),
                activityBank.transferPart1(6, "child", "sink", 40)
        );

        assertEquals(
                "merge child into parent",
                true,
                activityBank.mergeAccountsPart4(7, "parent", "child")
        );

        assertEquals(
                "parent activity includes child's outgoing activity after merge",
                List.of("parent(40)", "sink(0)"),
                activityBank.topActivityPart2(8, 2)
        );

        System.out.println("\n--- Failed merge must not reassign pending payments test ---");

        BankingSystem failedMergeBank = new BankingSystemImpl();

        assertEquals("create A", true, failedMergeBank.createAccountPart1(1, "A"));
        assertEquals("create B", true, failedMergeBank.createAccountPart1(2, "B"));
        assertEquals("create C", true, failedMergeBank.createAccountPart1(3, "C"));

        assertEquals("deposit 100 into A", Optional.of(100), failedMergeBank.depositPart1(4, "A", 100));
        assertEquals("deposit 100 into B", Optional.of(100), failedMergeBank.depositPart1(5, "B", 100));
        assertEquals("deposit 100 into C", Optional.of(100), failedMergeBank.depositPart1(6, "C", 100));

        assertEquals(
                "merge B into A",
                true,
                failedMergeBank.mergeAccountsPart4(7, "A", "B")
        );

        assertEquals(
                "schedule payment1 for C: 40 due at t=15",
                "payment1",
                failedMergeBank.schedulePaymentPart3(8, "C", 40, 7)
        );

// This merge should fail because B is already merged.
// The important thing: C's pending payment must NOT be reassigned to B.
        assertEquals(
                "failed merge using already-merged B as parent does not mutate pending payments",
                false,
                failedMergeBank.mergeAccountsPart4(9, "B", "C")
        );

// If the bug exists, payment1 may have been reassigned from C to B.
// Since B is merged, the payment would be skipped and C would incorrectly stay at 100.
// Correct behavior: payment1 remains on C and executes at t=15, so C becomes 60.
        assertEquals(
                "C payment still executes on C after failed merge",
                Optional.of(60),
                failedMergeBank.depositPart1(15, "C", 0)
        );

        assertEquals(
                "C activity includes its scheduled payment after failed merge",
                List.of("C(40)", "A(0)"),
                failedMergeBank.topActivityPart2(16, 2)
        );

        System.out.println("\n✅ Part 4 passed.");
    }

    private static void assertEquals(String label, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            fail(
                    "\n❌ Assertion failed: " + label
                            + "\n   Expected: " + expected
                            + "\n   Actual:   " + actual
            );
        }

        System.out.println("✅ " + label + " -> " + actual);
    }
}