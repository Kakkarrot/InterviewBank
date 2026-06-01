package circle;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BankingSystemAnswer implements BankingSystem {
    AtomicInteger sequenceNumber;
    Map<String, Account> activeAccounts;
    Map<String, Account> oldAccounts;
    PriorityQueue<ScheduledPayment> scheduled;

    Map<String, ScheduledPayment> scheduledPaymentMap;


    public BankingSystemAnswer() {
        sequenceNumber = new AtomicInteger(1);
        activeAccounts = new HashMap<>();
        scheduled = new PriorityQueue<>((first, second) -> {
            if (first.scheduledTime != second.scheduledTime) {
                return Integer.compare(first.scheduledTime, second.scheduledTime);
            }
            return Integer.compare(first.sequenceNumber, second.sequenceNumber);
        });
        scheduledPaymentMap = new HashMap<>();
        oldAccounts = new HashMap<>();
    }

    @Override
    public boolean createAccountPart1(int timestamp, String accountId) {
        executeScheduled(timestamp);
        if (activeAccounts.containsKey(accountId) || oldAccounts.containsKey(accountId)) {
            return false;
        } else {
            activeAccounts.put(accountId, new Account(timestamp, accountId));
            return true;
        }
    }

    @Override
    public Optional<Integer> depositPart1(int timestamp, String accountId, int amount) {
        executeScheduled(timestamp);
        if (activeAccounts.containsKey(accountId)) {
            return Optional.of(activeAccounts.get(accountId).deposit(timestamp, amount));
        }
        return Optional.empty();
    }

    @Override
    public Optional<Integer> transferPart1(int timestamp, String sourceAccountId, String targetAccountId, int amount) {
        executeScheduled(timestamp);
        if (sourceAccountId.equals(targetAccountId)
                || !activeAccounts.containsKey(sourceAccountId)
                || !activeAccounts.containsKey(targetAccountId)) {
            return Optional.empty();
        }


        Optional<Integer> sourceBalance = activeAccounts.get(sourceAccountId).withdraw(timestamp, amount);
        if (sourceBalance.isPresent()) {
            activeAccounts.get(targetAccountId).deposit(timestamp, amount);
        }
        return sourceBalance;
    }

    @Override
    public List<String> topActivityPart2(int timestamp, int n) {
        executeScheduled(timestamp);
        return activeAccounts.values().stream()
                .sorted((first, second) -> {
                    if (first.totalTransfer == second.totalTransfer) {
                        return first.accountId.compareTo(second.accountId);
                    }
                    return -Integer.compare(first.totalTransfer, second.totalTransfer);
                })
                .map(account -> {
                    return String.format("%s(%d)", account.accountId, account.totalTransfer);
                })
                .limit(n)
                .toList();
    }

    @Override
    public String schedulePaymentPart3(int timestamp, String accountId, int amount, int delay) {
        executeScheduled(timestamp);
        if (!activeAccounts.containsKey(accountId)) {
            return "";
        }
        int idNumber = sequenceNumber.getAndAdd(1);
        String paymentId = "payment" + idNumber;
        ScheduledPayment payment = new ScheduledPayment(paymentId, idNumber, timestamp + delay, accountId, amount);
        scheduled.offer(payment);
        scheduledPaymentMap.put(paymentId, payment);
        return paymentId;
    }

    @Override
    public boolean cancelPaymentPart3(int timestamp, String accountId, String paymentId) {
        executeScheduled(timestamp);
        if (scheduledPaymentMap.containsKey(paymentId)) {
            ScheduledPayment payment = scheduledPaymentMap.get(paymentId);
            if (payment.accountId.equals(accountId)) {
                scheduledPaymentMap.remove(paymentId);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mergeAccountsPart4(int timestamp, String accountId1, String accountId2) {
        executeScheduled(timestamp);
        if (accountId1.equals(accountId2)
                || !activeAccounts.containsKey(accountId1)
                || !activeAccounts.containsKey(accountId2)) {
            return false;
        }
        Account oldAccount = activeAccounts.remove(accountId2);
        oldAccounts.put(accountId2, oldAccount);
        activeAccounts.get(accountId1).merge(timestamp, oldAccount);

        //update scheduled payments
        scheduledPaymentMap.values().forEach(v -> {
            if (v.accountId.equals(accountId2)) {
                v.accountId = accountId1;
            }
        });
        return true;
    }

    @Override
    public Optional<Integer> getHistoricalBalancePart4(int timestamp, String accountId, int timeAt) {
        executeScheduled(timestamp);
        if (activeAccounts.containsKey(accountId)) {
            return activeAccounts.get(accountId).getHistoricalBalance(timeAt);
        } else if (oldAccounts.containsKey(accountId)) {
            if (oldAccounts.get(accountId).mergeTime <= timeAt) {
                return Optional.empty();
            } else {
                return oldAccounts.get(accountId).getHistoricalBalance(timeAt);
            }
        } else {
            return Optional.empty();
        }
    }

    private void executeScheduled(int currentTime) {
        while (!scheduled.isEmpty() && scheduled.peek().scheduledTime <= currentTime) {
            ScheduledPayment payment = scheduled.poll();
            if (scheduledPaymentMap.containsKey(payment.id)) {
                if (activeAccounts.containsKey(payment.accountId)) {
                    activeAccounts.get(payment.accountId).withdraw(payment.scheduledTime, payment.amount);
                }
                scheduledPaymentMap.remove(payment.id);
            }
        }
    }


    private class Account {
        String accountId;
        TreeMap<Integer, Integer> balances;
        int totalTransfer;
        int mergeTime;

        public Account(int timestamp, String accountId) {
            this.accountId = accountId;
            balances = new TreeMap<>();
            balances.put(timestamp, 0);
        }

        public int deposit(int timestamp, int amount) {
            balances.put(timestamp, balances.lastEntry().getValue() + amount);
            return balances.lastEntry().getValue();
        }

        public Optional<Integer> withdraw(int timestamp, int amount) {
            if (balances.lastEntry().getValue() < amount) {
                return Optional.empty();
            }
            balances.put(timestamp, balances.lastEntry().getValue() - amount);
            this.totalTransfer += amount;
            return Optional.of(balances.lastEntry().getValue());
        }

        public Optional<Integer> getHistoricalBalance(int timestamp) {
            if (balances.firstKey() > timestamp) {
                return Optional.empty();
            }
            return Optional.of(balances.floorEntry(timestamp).getValue());
        }

        public void merge(int timestamp, Account account) {
            this.balances.put(timestamp, balances.lastEntry().getValue() + account.balances.lastEntry().getValue());
            this.totalTransfer += account.totalTransfer;
            account.mergeTime = timestamp;
        }
    }

    public class ScheduledPayment {
        String id;
        int sequenceNumber;
        int scheduledTime;
        String accountId;
        int amount;

        public ScheduledPayment(String id, int sequenceNumber, int scheduledTime, String accountId, int amount) {
            this.id = id;
            this.sequenceNumber = sequenceNumber;
            this.scheduledTime = scheduledTime;
            this.accountId = accountId;
            this.amount = amount;
        }
    }
}