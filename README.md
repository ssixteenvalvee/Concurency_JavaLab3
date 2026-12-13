1. domain (Данные)

    Dish (Блюдо):
        String name
        int cookingTimeMs
        EquipmentType requiredEquipment

    EquipmentType (Enum): OVEN, STOVE, SAUCEPAN, BLENDER и т.д.

    Order (Заказ):
        int id
        List<Dish> dishes
        long createdAt (время создания)
        long takenAt (время, когда повар взял)
        long readyAt (время готовности)
        Методы для расчета времени ожидания и готовки.

    Client (Клиент)
        int id
        Order order

2. management

    Restaurant (Главный класс / Simulation):
        Считывает количество официантов и поваров.
        Создает очереди ordersQueue и readyOrdersQueue.
        Инициализирует Semaphore для каждого EquipmentType (например, Map<EquipmentType, Semaphore>).
        Запускает потоки (ExecutorService или обычные Thread).
        Управляет закрытием ресторана (см. ниже про Poison Pill).
        Выводит Statistics.

    Statistics (Сборщик метрик):
        Считает общее время работы каждого повара.
        Считает среднее время ожидания заказа в очереди.
        Потокобезопасный (использовать AtomicLong, ConcurrentHashMap или synchronized).

3. Рабочие (Потоки)
    Waiter implements Runnable:
        В цикле берет Client из списка клиентов.
        Создает Order (генерация случайного набора блюд).
        Кладет заказ в ordersQueue (Producer).
        Важно: Официант также должен забирать готовые заказы из readyOrdersQueue и относить клиенту (Consumer). Тут нужно продумать логику: либо официант берет заказ, отдает на кухню, и ждет в readyOrdersQueue, либо он работает в стиле "взял заказ -> пошел на кухню -> взял готовый из другой очереди -> отнес".
    Cooker implements Runnable:
        В цикле берет Order из ordersQueue (Consumer).
        Для каждого Dish в заказе пытается захватить Semaphore нужного оборудования.
        Готовит (Thread.sleep).
        Отпускает Semaphore.
        Кладет готовый заказ в readyOrdersQueue (Producer).