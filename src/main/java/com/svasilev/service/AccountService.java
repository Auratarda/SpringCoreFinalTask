package com.svasilev.service;

import com.svasilev.config.AccountProperties;
import com.svasilev.model.Account;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AccountService {
    AccountProperties accountProperties;
    private final Map<Integer, Account> accounts = new HashMap<>();

    public AccountService(AccountProperties accountProperties) {
        this.accountProperties = accountProperties;
    }

    public Account createAccount(int userId) {
        var defaultAmount = accountProperties.getDefaultAmount();
        var account = new Account(userId, defaultAmount);
        accounts.put(account.getId(), account);
        return account;
    }

    public void depositAccount(Account account, int moneyAmount) {
        account.setMoneyAmount(account.getMoneyAmount() + moneyAmount);
    }

    public void withrawAccount(Account account, int moneyAmount) {
        account.setMoneyAmount(account.getMoneyAmount() - moneyAmount);
    }

    public Account getAccountById(int accountId) {
        return accounts.get(accountId);
    }

    public void transferAccount(Account fromAccount, Account toAccount, int moneyAmount) {
        boolean isCommission = fromAccount.getUserId() != toAccount.getUserId();
        double commission = accountProperties.getTransferCommission();
        if (isCommission) {
            int moneyAmountMinusCommission = (int) (moneyAmount - moneyAmount * commission);
            toAccount.setMoneyAmount(toAccount.getMoneyAmount() + moneyAmountMinusCommission);
        } else {
            toAccount.setMoneyAmount(toAccount.getMoneyAmount() + moneyAmount);
        }
        fromAccount.setMoneyAmount(fromAccount.getMoneyAmount() - moneyAmount);
    }

    public void closeAccount(Account account) {
        accounts.remove(account.getId());
    }
}
