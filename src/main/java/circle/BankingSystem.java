package circle;

import java.util.List;
import java.util.Optional;

public interface BankingSystem {

    /**
     * Part 1.
     *
     * Creates a new account with the given account ID.
     *
     * @param timestamp the timestamp of the operation
     * @param accountId the unique ID of the account to create
     * @return true if the account was created successfully;
     *         false if an account with the same ID already exists
     */
    boolean createAccountPart1(int timestamp, String accountId);

    /**
     * Part 1.
     *
     * Deposits the given amount of money into the specified account.
     *
     * @param timestamp the timestamp of the operation
     * @param accountId the ID of the account to deposit into
     * @param amount the amount of money to deposit
     * @return the updated account balance if the account exists;
     *         Optional.empty() if the account does not exist
     */
    Optional<Integer> depositPart1(int timestamp, String accountId, int amount);

    /**
     * Part 1.
     *
     * Transfers the given amount of money from one account to another.
     *
     * @param timestamp the timestamp of the operation
     * @param sourceAccountId the ID of the account sending money
     * @param targetAccountId the ID of the account receiving money
     * @param amount the amount of money to transfer
     * @return the updated balance of the source account if the transfer succeeds;
     *         Optional.empty() if either account does not exist, both account IDs are the same,
     *         or the source account has insufficient funds
     */
    Optional<Integer> transferPart1(int timestamp, String sourceAccountId, String targetAccountId, int amount);

    /**
     * Part 2.
     *
     * Returns the accounts with the highest total outgoing activity.
     * Outgoing activity includes money successfully sent out of an account.
     *
     * Results should be sorted by total outgoing amount in descending order.
     * Ties should be sorted by account ID in ascending lexicographical order.
     *
     * Each result should be formatted as:
     * accountId(totalOutgoing)
     *
     * @param timestamp the timestamp of the operation
     * @param n the maximum number of accounts to return
     * @return a list of up to n account activity strings
     */
    List<String> topActivityPart2(int timestamp, int n);

    /**
     * Part 3.
     *
     * Schedules a future payment from the specified account.
     *
     * The payment should be attempted at timestamp + delay.
     * Scheduled payments should have globally unique IDs in creation order,
     * such as "payment1", "payment2", and so on.
     *
     * @param timestamp the timestamp of the operation
     * @param accountId the ID of the account the payment will be withdrawn from
     * @param amount the amount of money to withdraw when the payment executes
     * @param delay the delay after which the payment should be executed
     * @return the scheduled payment ID if the payment is scheduled successfully;
     *         an empty string if the account does not exist
     */
    String schedulePaymentPart3(int timestamp, String accountId, int amount, int delay);

    /**
     * Part 3.
     *
     * Cancels a scheduled payment.
     *
     * A payment can only be canceled if it exists, has not already been executed,
     * and belongs to the specified account.
     *
     * @param timestamp the timestamp of the operation
     * @param accountId the ID of the account associated with the payment
     * @param paymentId the ID of the scheduled payment to cancel
     * @return true if the payment was canceled successfully;
     *         false otherwise
     */
    boolean cancelPaymentPart3(int timestamp, String accountId, String paymentId);

    /**
     * Part 4.
     *
     * Merges accountId2 into accountId1.
     *
     * After the merge, accountId1 should contain the combined balance and
     * combined outgoing activity of both accounts. accountId2 should no longer
     * be available for normal account operations.
     *
     * Any pending scheduled payments associated with accountId2 should become
     * associated with accountId1.
     *
     * @param timestamp the timestamp of the operation
     * @param accountId1 the ID of the account that remains after the merge
     * @param accountId2 the ID of the account to merge away
     * @return true if the accounts were merged successfully;
     *         false if the account IDs are the same or either account does not exist
     */
    boolean mergeAccountsPart4(int timestamp, String accountId1, String accountId2);

    /**
     * Part 4.
     *
     * Returns the balance of the specified account at a previous point in time.
     *
     * If the account did not exist at timeAt, the result should be Optional.empty().
     * If the account was merged away, historical balances before the merge should
     * still be available, but balances at or after the merge time should be
     * Optional.empty().
     *
     * @param timestamp the timestamp of the operation
     * @param accountId the ID of the account to query
     * @param timeAt the historical timestamp to query
     * @return the account balance at timeAt if available;
     *         Optional.empty() otherwise
     */
    Optional<Integer> getHistoricalBalancePart4(int timestamp, String accountId, int timeAt);
}