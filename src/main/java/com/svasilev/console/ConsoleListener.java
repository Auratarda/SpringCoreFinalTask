package com.svasilev.console;

import com.svasilev.model.Account;
import com.svasilev.model.User;
import com.svasilev.service.AccountService;
import com.svasilev.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class ConsoleListener {
    @Autowired
    private UserService userService;
    @Autowired
    private AccountService accountService;
    private boolean exit = false;
    private Scanner scanner;

    public void init() {
        System.out.println("Добро пожаловать в МиниБанк!");
        System.out.println("Для завершения работы напечатайте EXIT");
        System.out.println("Доступные команды:");
        System.out.println("USER_CREATE");
        System.out.println("SHOW_ALL_USERS");
        System.out.println("ACCOUNT_CREATE");
        System.out.println("ACCOUNT_DEPOSIT");
        System.out.println("ACCOUNT_WITHDRAW");
        System.out.println("ACCOUNT_TRANSFER");
        System.out.println("ACCOUNT_CLOSE");
        scanner = new Scanner(System.in);
        String command;
        while (!exit) {
            System.out.println("Введите команду:");
            command = scanner.next();
            runCommand(command);
        }
    }

    private void runCommand(String command) {
        switch (command) {
            case "EXIT" : exit(); break;
            case "USER_CREATE" : createUser(); break;
            case "SHOW_ALL_USERS" : showAllUsers(); break;
            case "ACCOUNT_CREATE" : createAccount(); break;
            case "ACCOUNT_DEPOSIT" : depositAccount(); break;
            case "ACCOUNT_WITHDRAW" : withdrawAccount(); break;
            case "ACCOUNT_TRANSFER" : transferAccount(); break;
            case "ACCOUNT_CLOSE" : closeAccount(); break;
            default:
                System.out.println("Неизвестная команда");
        }
    }

    private void exit() {
        exit = true;
        System.out.println("Спасибо, что воспользовались услугами МиниБанка!");
    }

    private void createUser() {
        System.out.println("Придумайте логин:");
        String login = scanner.next();
        User user = userService.createUser(login);
        if (user == null) {
            System.out.println("Пользователь с таким логином уже существует.");
            return;
        }
        System.out.println(user);
    }

    private void showAllUsers() {
        System.out.println(userService.getAllUsers());
    }

    private void createAccount() {
        System.out.println("Введите ваш логин:");
        String login = scanner.next();
        Account account = userService.createAccount(login);
        if (account == null) {
            System.out.println("Пользователя с таким логином не существует.");
            return;
        }
        System.out.printf("Создан счёт с id: %d. Текущий баланс: %d руб", account.getId(), account.getMoneyAmount());
        System.out.println();
    }

    private void depositAccount() {
        try {
            System.out.println("Введите ID счёта, который желаете пополнить:");
            int accountId = Integer.parseInt(scanner.next());
            Account account = accountService.getAccountById(accountId);
            if (account == null) {
                System.out.printf("Счёт с ID %d не найден.", accountId);
                System.out.println();
                return;
            }
            System.out.println("Введите сумму:");
            int moneyAmount = Integer.parseInt(scanner.next());
            if (moneyAmount <= 0) {
                System.out.println("Сумма должна быть больше 0.");
                return;
            }
            accountService.depositAccount(account, moneyAmount);
            System.out.printf("Счёт %d полненен на сумму %d руб. Текущий баланс: %d руб", accountId, moneyAmount, account.getMoneyAmount());
            System.out.println();
        } catch (NumberFormatException e) {
            System.out.println("Неверно введено число!");
        }
    }

    private void withdrawAccount() {
        try {
            System.out.println("Введите ID счёта, с которого желаете снять деньги:");
            int accountId = Integer.parseInt(scanner.next());
            Account account = accountService.getAccountById(accountId);
            if (account == null) {
                System.out.printf("Счёт с ID %d не найден.", accountId);
                System.out.println();
                return;
            }
            System.out.println("Введите сумму:");
            int moneyAmount = Integer.parseInt(scanner.next());
            if (moneyAmount <= 0) {
                System.out.println("Сумма должна быть больше 0.");
                return;
            }
            if (account.getMoneyAmount() < moneyAmount) {
                System.out.println("На счёте недостаточно средств");
                return;
            }
            accountService.withrawAccount(account, moneyAmount);
            System.out.printf("Со счёта %d сняты деньги на сумму %d руб. Текущий баланс: %d руб", accountId, moneyAmount, account.getMoneyAmount());
            System.out.println();
        } catch (NumberFormatException e) {
            System.out.println("Неверно введено число!");
        }
    }

    private void transferAccount() {
        try {
            System.out.println("Введите ID счёта, с которого желаете снять деньги:");
            int accountFromId = Integer.parseInt(scanner.next());
            Account accountFrom = accountService.getAccountById(accountFromId);
            if (accountFrom == null) {
                System.out.printf("Счёт с ID %d не найден.", accountFromId);
                System.out.println();
                return;
            }
            System.out.println("Введите ID счёта, который желаете пополнить:");
            int accountToId = Integer.parseInt(scanner.next());
            Account accountTo = accountService.getAccountById(accountToId);
            if (accountTo == null) {
                System.out.printf("Счёт с ID %d не найден.", accountToId);
                System.out.println();
                return;
            }
            System.out.println("Введите сумму:");
            int moneyAmount = Integer.parseInt(scanner.next());
            if (moneyAmount <= 0) {
                System.out.println("Сумма должна быть больше 0.");
                return;
            }
            if (accountFrom.getMoneyAmount() < moneyAmount) {
                System.out.println("На счёте списания недостаточно средств");
                return;
            }
            accountService.transferAccount(accountFrom, accountTo, moneyAmount);
            System.out.printf("Со счёта %d на счёт %d переведены деньги на сумму %d руб", accountFromId, accountToId, moneyAmount);
            System.out.println();
        } catch (NumberFormatException e) {
            System.out.println("Неверно введено число!");
        }
    }

    private void closeAccount() {
        try {
            System.out.println("Введите ID счёта, который собираетесь закрыть:");
            int accountId = Integer.parseInt(scanner.next());
            Account account = accountService.getAccountById(accountId);
            if (account == null) {
                System.out.printf("Счёт с ID %d не найден.", accountId);
                System.out.println();
                return;
            }
            User user = userService.getUserById(account.getUserId());
            if (user == null) {
                System.out.println("Пользователя с таким id не существует.");
                return;
            }
            if (user.getAccountList().size() == 1) {
                System.out.println("Невозможно закрыть последний аккаунт.");
                return;
            }
            Account toAccount = user.getAccountList().get(0);
            if (accountId == toAccount.getId()) {
                toAccount = user.getAccountList().get(1);
            }
            accountService.depositAccount(toAccount, account.getMoneyAmount());
            var accounts = user.getAccountList();
            accounts.remove(account);
            user.setAccountList(accounts);
            accountService.closeAccount(account);
            System.out.printf("Счёт с ID %d успешно закрыт.", accountId);
            System.out.println();
        } catch (NumberFormatException e) {
            System.out.println("Неверно введено число!");
        }
    }
}
