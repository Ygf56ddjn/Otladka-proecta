//Сделано с помощью ИИ "DeepSeek"
package org.example;

import java.util.InputMismatchException;
import java.util.Scanner;

public class RabbitAndTurtle {

    protected static final String RESET = "\u001B[0m";
    protected static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    protected static final String CYAN = "\u001B[36m";
    protected static final String PURPLE = "\u001B[35m";

    public static void main(String[] args) {
        displayWelcomeMessage();

        while (true) {
            displayMenu();

            try {
                Scanner scanner = new Scanner(System.in);
                System.out.print(CYAN + "Введите номер действия: " + RESET);
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        printColorMessage("Приоритеты равны!", BLUE);
                        startRaceWithEqualPriority();
                        break;
                    case 2:
                        printColorMessage("У кролика максимальный приоритет, у черепахи минимальный.", YELLOW);
                        startRaceWithRabbitPriority();
                        break;
                    case 3:
                        printColorMessage("У кролика минимальный приоритет, у черепахи максимальный.", GREEN);
                        startRaceWithTurtlePriority();
                        break;
                    case 0:
                        printColorMessage("Выход из программы...", BLUE);
                        return;
                    default:
                        printColorMessage("Недопустимое значение! Введите корректный номер!", RED);
                        break;
                }

                System.out.println("\n" + "═".repeat(50) + "\n");

            } catch (InputMismatchException e) {
                printColorMessage("\nОшибка: некорректный ввод! Введите число от 0 до 3.\n", RED);
                // Очищаем буфер scanner
                new Scanner(System.in).nextLine();
            }
        }
    }

    private static void displayWelcomeMessage() {
        System.out.println(PURPLE + "╔══════════════════════════════════════════════════╗");
        System.out.println("║        ГОНКА КРОЛИКА И ЧЕРЕПАХИ           ║");
        System.out.println("║           (управление потоками)           ║");
        System.out.println("╚══════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    private static void displayMenu() {
        System.out.println(CYAN + "══════════════════ МЕНЮ ═══════════════════" + RESET);
        System.out.println("  1. Приоритеты равны");
        System.out.println("  2. Кролик в приоритете");
        System.out.println("  3. Черепаха в приоритете");
        System.out.println(CYAN + "  ────────────────────────────────────────" + RESET);
        System.out.println("  0. Выход из программы");
        System.out.println(CYAN + "═══════════════════════════════════════════" + RESET);
    }

    private static void printColorMessage(String message, String color) {
        System.out.println(color + message + RESET);
    }

    private static void startRaceWithEqualPriority() {
        System.out.println("\n" + CYAN + "┌────────────────────────────────────────────┐");
        System.out.println("│        СТАРТ ГОНКИ: ПРИОРИТЕТЫ РАВНЫ      │");
        System.out.println("└────────────────────────────────────────────┘" + RESET);

        AnimalThread rabbit = new AnimalThread(YELLOW + "🐇 Кролик" + RESET, Thread.NORM_PRIORITY);
        AnimalThread turtle = new AnimalThread(GREEN + "🐢 Черепаха" + RESET, Thread.NORM_PRIORITY);

        startRace(rabbit, turtle);
    }

    private static void startRaceWithRabbitPriority() {
        System.out.println("\n" + YELLOW + "┌────────────────────────────────────────────┐");
        System.out.println("│  СТАРТ ГОНКИ: КРОЛИК В ПРИОРИТЕТЕ       │");
        System.out.println("└────────────────────────────────────────────┘" + RESET);

        AnimalThread rabbit = new AnimalThread(YELLOW + "🐇 Кролик" + RESET, Thread.MAX_PRIORITY);
        AnimalThread turtle = new AnimalThread(GREEN + "🐢 Черепаха" + RESET, Thread.MIN_PRIORITY);

        startRace(rabbit, turtle);
    }

    private static void startRaceWithTurtlePriority() {
        System.out.println("\n" + GREEN + "┌────────────────────────────────────────────┐");
        System.out.println("│  СТАРТ ГОНКИ: ЧЕРЕПАХА В ПРИОРИТЕТЕ     │");
        System.out.println("└────────────────────────────────────────────┘" + RESET);

        AnimalThread rabbit = new AnimalThread(YELLOW + "🐇 Кролик" + RESET, Thread.MIN_PRIORITY);
        AnimalThread turtle = new AnimalThread(GREEN + "🐢 Черепаха" + RESET, Thread.MAX_PRIORITY);

        startRace(rabbit, turtle);
    }

    private static void startRace(AnimalThread rabbit, AnimalThread turtle) {
        Thread rabbitThread = new Thread(rabbit);
        Thread turtleThread = new Thread(turtle);

        rabbitThread.setPriority(rabbit.getPriority());
        turtleThread.setPriority(turtle.getPriority());

        rabbitThread.start();
        turtleThread.start();

        System.out.println("\n" + PURPLE + "══════════════ ГОНКА НАЧАЛАСЬ! ══════════════" + RESET);

        // Ждем пока оба потока получат дистанции
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Основной цикл гонки
        while (rabbitThread.isAlive() && turtleThread.isAlive()) {
            int rabbitDistance = rabbit.getDistance();
            int turtleDistance = turtle.getDistance();
            int rabbitTotal = rabbit.getTotalDistance();
            int turtleTotal = turtle.getTotalDistance();

            if (rabbitTotal > 0 && turtleTotal > 0) {
                displayProgressBar(rabbitDistance, turtleDistance, rabbitTotal, turtleTotal);
            }

            // Динамическое изменение приоритетов
            if (rabbitThread.isAlive() && turtleThread.isAlive()) {
                if (rabbitDistance < turtleDistance) {
                    System.out.println(YELLOW + "⚡ Кролик отстаёт! Увеличиваем его приоритет..." + RESET);
                    rabbitThread.setPriority(Thread.MAX_PRIORITY);
                    turtleThread.setPriority(Thread.MIN_PRIORITY);
                } else if (turtleDistance < rabbitDistance) {
                    System.out.println(GREEN + "⚡ Черепаха отстаёт! Увеличиваем её приоритет..." + RESET);
                    turtleThread.setPriority(Thread.MAX_PRIORITY);
                    rabbitThread.setPriority(Thread.MIN_PRIORITY);
                } else if (rabbitDistance == turtleDistance && rabbitDistance > 0) {
                    System.out.println(BLUE + "📏 Дистанция одинакова! Приоритеты не меняем." + RESET);
                }
            }

            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        // Ожидаем завершения потоков
        try {
            rabbitThread.join();
            turtleThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        displayRaceResults(rabbitThread, turtleThread);
    }

    private static void displayProgressBar(int rabbitDistance, int turtleDistance,
                                           int rabbitTotal, int turtleTotal) {
        int barLength = 40;

        System.out.println("\n" + CYAN + "══════════════ ТЕКУЩЕЕ ПОЛОЖЕНИЕ ═════════════" + RESET);

        // Прогресс кролика
        int rabbitProgress = (int)(((double)(rabbitTotal - rabbitDistance) / rabbitTotal) * barLength);
        rabbitProgress = Math.min(barLength, Math.max(0, rabbitProgress));
        System.out.print(YELLOW + "Кролик:   [" + "█".repeat(rabbitProgress) +
                "░".repeat(barLength - rabbitProgress) + "] " +
                rabbitDistance + "м до финиша" + RESET);

        // Прогресс черепахи
        int turtleProgress = (int)(((double)(turtleTotal - turtleDistance) / turtleTotal) * barLength);
        turtleProgress = Math.min(barLength, Math.max(0, turtleProgress));
        System.out.print("\n" + GREEN + "Черепаха: [" + "█".repeat(turtleProgress) +
                "░".repeat(barLength - turtleProgress) + "] " +
                turtleDistance + "м до финиша" + RESET);

        System.out.println("\n" + CYAN + "──────────────────────────────────────────────" + RESET);
    }

    private static void displayRaceResults(Thread rabbitThread, Thread turtleThread) {
        System.out.println("\n" + PURPLE + "══════════════ ГОНКА ЗАВЕРШЕНА! ═════════════" + RESET);

        if (!rabbitThread.isAlive() && !turtleThread.isAlive()) {
            System.out.println(PURPLE + "🏁 Оба участника финишировали одновременно!" + RESET);
        } else if (!rabbitThread.isAlive()) {
            System.out.println(YELLOW + "🥇 Победитель: КРОЛИК!" + RESET);
        } else if (!turtleThread.isAlive()) {
            System.out.println(GREEN + "🥇 Победитель: ЧЕРЕПАХА!" + RESET);
        }
    }
}

class AnimalThread implements Runnable {
    private String name;
    private int priority;
    private volatile int distance;
    private volatile int totalDistance;
    private volatile boolean isFinished;

    public AnimalThread(String name, int priority) {
        this.name = name;
        this.priority = priority;
        this.distance = 0;
        this.totalDistance = 0;
        this.isFinished = false;
    }

    public int getPriority() {
        return priority;
    }

    public int getDistance() {
        return distance;
    }

    public int getTotalDistance() {
        return totalDistance;
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);

        try {
            synchronized (System.in) {
                System.out.print("\n" + name + ", введите дистанцию в метрах: ");
                if (scanner.hasNextInt()) {
                    totalDistance = scanner.nextInt();
                } else {
                    System.out.println(RabbitAndTurtle.RED + "Ошибка: необходимо ввести целое число!" + RabbitAndTurtle.RESET);
                    return;
                }
            }

            if (totalDistance <= 0) {
                System.out.println(RabbitAndTurtle.RED + "Дистанция должна быть положительным числом!" + RabbitAndTurtle.RESET);
                return;
            }

            System.out.println(RabbitAndTurtle.CYAN + name + " стартовал! Дистанция: " + totalDistance + "м" + RabbitAndTurtle.RESET);

            // Бежим дистанцию
            for (distance = totalDistance; distance > 0; distance--) {
                if (Thread.currentThread().isInterrupted()) {
                    System.out.println(RabbitAndTurtle.RED + name + " был прерван!" + RabbitAndTurtle.RESET);
                    return;
                }

                // Показываем прогресс каждые 10% дистанции или последние 5 метров
                if (distance % Math.max(1, totalDistance / 10) == 0 || distance <= 5) {
                    System.out.println(name + ": " + distance + "м до финиша");
                }

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    System.out.println(RabbitAndTurtle.RED + name + " был прерван!" + RabbitAndTurtle.RESET);
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            // Финиш
            if (distance == 0) {
                System.out.println(RabbitAndTurtle.PURPLE + "🎯 " + name + " ФИНИШИРОВАЛ!" + RabbitAndTurtle.RESET);
                isFinished = true;
            }

        } catch (Exception e) {
            System.out.println(RabbitAndTurtle.RED + "Ошибка в потоке " + name + ": " + e.getMessage() + RabbitAndTurtle.RESET);
        }
    }
}