package testing;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;

import model.Account;
import service.AtmService;

/*
 * Description:
 * Demonstrates concurrent withdrawals against
 * the same bank account.
 */
public class ConcurrencyTesting {

    public static void main(String[] args)
            throws Exception {

        AtmService service = new AtmService();

        Account account = service.login(
                "1000001002", "5678"
        );

        if (account == null) {

            System.out.println("Test account not found.");
            return;
        }

        int accountId = account.getAccountId();

        BigDecimal startingBalance =
                service.getBalance(accountId);

        System.out.println(
                "Starting balance: $" + startingBalance
        );

        if (startingBalance.compareTo(
                new BigDecimal("500.00")) != 0) {

            System.out.println(
                    "Prepare a test balance of $500 first."
            );

            return;
        }

        // Allows both threads to start close together
        CountDownLatch startSignal =
                new CountDownLatch(1);

        Thread atm1 = new Thread(() -> {

            try {

                startSignal.await();

                System.out.println(
                        "ATM 1 attempting to withdraw $400"
                );

                BigDecimal balance = service.withdraw(
                        accountId,
                        new BigDecimal("400.00")
                );

                System.out.println(
                        "ATM 1 successful. Balance: $" + balance
                );

            } catch (Exception e) {

                System.out.println(
                        "ATM 1 failed: " + e.getMessage()
                );
            }

        });

        Thread atm2 = new Thread(() -> {

            try {

                startSignal.await();

                System.out.println(
                        "ATM 2 attempting to withdraw $300"
                );

                BigDecimal balance = service.withdraw(
                        accountId,
                        new BigDecimal("300.00")
                );

                System.out.println(
                        "ATM 2 successful. Balance: $" + balance
                );

            } catch (Exception e) {

                System.out.println(
                        "ATM 2 failed: " + e.getMessage()
                );
            }

        });

        atm1.start();
        atm2.start();

        // Release both threads
        startSignal.countDown();

        // Wait for both threads to finish
        atm1.join();
        atm2.join();

        System.out.println(
                "Final balance: $"
                + service.getBalance(accountId)
        );
    }
}