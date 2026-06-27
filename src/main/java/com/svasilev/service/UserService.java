package com.svasilev.service;

import com.svasilev.model.Account;
import com.svasilev.model.User;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {
    AccountService accountService;
    private final Map<String, User> users = new HashMap<>();

    public UserService(AccountService accountService) {
        this.accountService = accountService;
    }

    public User createUser(String login) {
        User user = null;
        if(!loginExists(login)) {
            user = new User(login);
            user.setAccountList(createDefaultAccountList(user.getId()));
            users.put(login, user);
        }
        return user;
    }

    public Map<String, User> getAllUsers() {
        return users;
    }

    public User getUserByLogin(String login) {
        if (!loginExists(login)) {
            return null;
        }
        return users.get(login);
    }

    public User getUserById(int userId) {
        for (User user: users.values()) {
            if (userId == user.getId()) {
                return user;
            }
        }
        return null;
    }

    public Account createAccount(String login) {
        if (!loginExists(login)) {
            return null;
        }
        User user = getUserByLogin(login);
        Account account = accountService.createAccount(user.getId());
        addUserAccount(user, account);
        return account;
    }

    private void addUserAccount(User user, Account account) {
        var userAccounts = user.getAccountList();
        userAccounts.add(account);
        user.setAccountList(userAccounts);
    }

    private boolean loginExists(String login) {
        return users.containsKey(login);
    }

    @NonNull
    private List<Account> createDefaultAccountList(int userId) {
        List<Account> accountList = new ArrayList<>();
        Account account = accountService.createAccount(userId);
        accountList.add(account);
        return accountList;
    }
}
