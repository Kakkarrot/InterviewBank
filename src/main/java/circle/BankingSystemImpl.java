package circle;

import java.util.*;

public class BankingSystemImpl implements BankingSystem {
    int sequenceNumber;
    Map<String, Account> accounts;
    PriorityQueue<ScheduledPayment> payments;

    Map<String, ScheduledPayment> pendingPayments;

    public BankingSystemImpl() {
        sequenceNumber = 1;
        accounts = new HashMap<>();
        payments = new PriorityQueue<>((a, b) -> {
            if (a.time != b.time) {
                return Integer.compare(a.time, b.time);
            }
            return Integer.compare(a.sequenceNumber, b.sequenceNumber);
        });
        pendingPayments = new HashMap<>();
    }

    @Override
    public boolean createAccountPart1(int timestamp, String accountId) {
        executePayments(timestamp);
        if (accounts.containsKey(accountId)) {
            return false;
        }
        accounts.put(accountId, new Account(timestamp, accountId));
        return true;
    }

    @Override
    public Optional<Integer> depositPart1(int timestamp, String accountId, int amount) {
        executePayments(timestamp);
        if (accounts.containsKey(accountId)) {
            return accounts.get(accountId).deposit(timestamp, amount);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Integer> transferPart1(int timestamp, String sourceAccountId, String targetAccountId, int amount) {
        executePayments(timestamp);
        if (sourceAccountId.equals(targetAccountId)) {
            return Optional.empty();
        }
        if (!accounts.containsKey(sourceAccountId) || !accounts.containsKey(targetAccountId)) {
            return Optional.empty();
        }
        Account source = accounts.get(sourceAccountId);
        Account target = accounts.get(targetAccountId);
        if (source.merged || target.merged) {
            return Optional.empty();
        }
        Optional<Integer> withdraw = source.withdraw(timestamp, amount);
        if (withdraw.isPresent()) {
            target.deposit(timestamp, amount);
        }
        return withdraw;
    }

    @Override
    public List<String> topActivityPart2(int timestamp, int n) {
        executePayments(timestamp);
        return accounts.values().stream().sorted((a, b) -> {
            if (a.totalOutgoing != b.totalOutgoing) {
                return -Integer.compare(a.totalOutgoing, b.totalOutgoing);
            }
            return a.id.compareTo(b.id);
        }).filter(a -> !a.merged).limit(n).map(x -> String.format("%s(%d)", x.id, x.totalOutgoing)).toList();
    }

    @Override
    public String schedulePaymentPart3(int timestamp, String accountId, int amount, int delay) {
        executePayments(timestamp);
        if (!accounts.containsKey(accountId)) {
            return "";
        }
        if (accounts.get(accountId).merged) {
            return "";
        }
        ScheduledPayment payment = new ScheduledPayment(sequenceNumber++, accountId, timestamp + delay, amount);
        payments.offer(payment);
        pendingPayments.put(payment.id, payment);
        return payment.id;
    }

    @Override
    public boolean cancelPaymentPart3(int timestamp, String accountId, String paymentId) {
        executePayments(timestamp);
        if (!accounts.containsKey(accountId)) {
            return false;
        }
        if (!pendingPayments.containsKey(paymentId)) {
            return false;
        }
        ScheduledPayment payment = pendingPayments.get(paymentId);
        if (!payment.accountId.equals(accountId)) {
            return false;
        }
        pendingPayments.remove(paymentId);
        return true;
    }

    private void executePayments(int timestamp) {
        while (!payments.isEmpty() && payments.peek().time <= timestamp) {
            ScheduledPayment payment = payments.poll();
            if (pendingPayments.containsKey(payment.id)) {
                accounts.get(payment.accountId).withdraw(payment.time, payment.amount);
                pendingPayments.remove(payment.id);
            }
        }
    }

    @Override
    public boolean mergeAccountsPart4(int timestamp, String accountId1, String accountId2) {
        executePayments(timestamp);
        if(!accounts.containsKey(accountId1) || !accounts.containsKey(accountId2)) {
            return false;
        }
        Account parent = accounts.get(accountId1);
        Account child = accounts.get(accountId2);
        if (child.mergeAccount(timestamp, parent)) {
            pendingPayments.values().forEach(p -> {
                if (p.accountId.equals(child.id)) {
                    p.accountId = parent.id;
                }
            });
            return true;
        }
        return false;
    }

    @Override
    public Optional<Integer> getHistoricalBalancePart4(int timestamp, String accountId, int timeAt) {
        executePayments(timestamp);
        if (!accounts.containsKey(accountId)) {
            return Optional.empty();
        }
        return accounts.get(accountId).getHistoricalBalance(timeAt);
    }

    private class Account {
        String id;
        TreeMap<Integer, Integer> balance;

        int totalOutgoing;

        boolean merged;
        int mergedAt;

        public Account(int timestamp, String id) {
            this.id = id;
            balance = new TreeMap<>();
            balance.put(timestamp, 0);
        }

        public Optional<Integer> deposit(int timestamp, int amount) {
            if (merged) {
                return Optional.empty();
            }
            balance.put(timestamp, balance.lastEntry().getValue() + amount);
            return Optional.of(balance.lastEntry().getValue());
        }

        public Optional<Integer> withdraw(int timestamp, int amount) {
            if (merged) {
                return Optional.empty();
            }
            int lastBalance = balance.lastEntry().getValue();
            if (lastBalance >= amount) {
                balance.put(timestamp, lastBalance - amount);
                totalOutgoing += amount;
                return Optional.of(balance.lastEntry().getValue());
            } else {
                return Optional.empty();
            }
        }

        public boolean mergeAccount(int timestamp, Account parent) {
            if (id.equals(parent.id)) {
                return false;
            }
            if (merged) {
                return false;
            }
            if (parent.merged) {
                return false;
            }
            this.merged = true;
            this.mergedAt = timestamp;
            parent.deposit(timestamp, balance.lastEntry().getValue());
            parent.totalOutgoing += this.totalOutgoing;
            return true;
        }

        public Optional<Integer> getHistoricalBalance(int timeAt) {
            if (merged && timeAt >= mergedAt) {
                return Optional.empty();
            }
            if (timeAt < balance.firstKey()) {
                return Optional.empty();
            }
            return Optional.of(balance.floorEntry(timeAt).getValue());
        }
    }

    private class ScheduledPayment {
        String id;
        int sequenceNumber;
        String accountId;
        int time;
        int amount;

        public ScheduledPayment(int sequenceNumber, String accountId, int time, int amount) {
            id = "payment" + sequenceNumber;
            this.sequenceNumber = sequenceNumber;
            this.accountId = accountId;
            this.time = time;
            this.amount = amount;
        }
    }
}