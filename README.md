# Restaurant Simulation (Producer-Consumer Pattern)
Лабораторная работа по многопоточному программированию на Java. Проект моделирует работу ресторана, используя паттерн Producer-Consumer, блокирующие очереди, семафоры и виртуальные потоки (Java 21+).
## Архитектура
- Producers: Генератор клиентов (Simulation.java) и Cooker (после готовки).
- Consumers: Waiter & Cooker.
- Синхронизация: ArrayBlockingQueue & Semaphore (для ограничения доступа к кухонной утвари).
- Мягкое завершение: Order.STOP_PILL. После получения STOP_PILL-заказа работа начинает "загругляться". 
## 1.Каждый официант и повар работает в отдельном потоке.
Где реализовано: `management/Simulation.java` в `run()`. 
Используется `.newVirtualThreadPerExecutor()`, т.к. это современный, оптимизированный подход, который позволяет быстро
работать программе, не монтируясь к потокам ОС. Более того, виртуальные потоки позволяет эффективно управлять их "сном".


```java
ExecutorService cookPool = Executors.newVirtualThreadPerTaskExecutor();
ExecutorService waiterPool = Executors.newVirtualThreadPerTaskExecutor();

for (int i = 0; i < waiterNum; i++) {
waiterPool.execute(new Waiter(i, this.clientsQueue, this.ordersQueue, this.ordersDoneQueue, metrics));
}

for (int i = 0; i < cookerNum; i++) {
cookPool.execute(new Cooker(i, this.ordersQueue, this.ordersDoneQueue, this.equipmentAvailable, metrics));
}
```
## 2. Официанты создают заказы через случайные интервалы времени.
Где реализовано: `management/Simulation.java` (while-loop).
Генератор клиентов создает заказы со случайной задержкой. 
Официанты (`workers/Waiter.java`) забирают этих клиентов из очереди и передают заказы на кухню.
```java
this.clientsQueue.put(client);
Thread.sleep(TLrandom.nextInt(100, 301)); // Случайный интервал от 100 до 300 мс
```
## 3. Повара получают заказы из общей очереди.
Где реализовано: `workers/Cooker.java` (`run()`).
Повара используют метод `take()`, который потокобезопасно извлекает заказ из общей очереди `ordersQueue`.
## 4. Очередь имеет ограниченную вместимость.
`management/Simulation.java.`
Все очереди (`clientsQueue`, `ordersQueue`, `ordersDoneQueue`) инициализируются с фиксированной вместимостью `QUEUE_CAPACITY = 10`. 
Если кухня не успевает, официанты блокируются.
```java
private final static int QUEUE_CAPACITY = 10;
private final ArrayBlockingQueue<Order> ordersQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
```
## 5. Время приготовления зависит от состава заказа.
```java
// Dishes.java:
PIZZA(17 * 35, EquipmentType.OVEN), // 35 "минут" 
// Cooker.java:
Thread.sleep(dish.getTime());
```
## 6. Для приготовления требуется оборудование. Использование ограничено с помощью Semaphore
Где:
`domain/EquipmentType.java`, `management/Simulation.java`, `workers/Cooker.java`.
Каждый тип оборудования имеет `capacity`. В `Simulation.java` создается `Semaphore` для каждого типа. 
`Cooker` захватывает семафор перед готовкой и отпускает в блоке `finally`.
```java
// Cooker.java:
Semaphore equipmentTaken = equipmentAvailable.get(dish.getEquipment());
if (!equipmentTaken.tryAcquire()) {
    System.out.println("[COOK " + cookId + "]: I can't cook " + dish.name() + "! I'll wait.");
    equipmentTaken.acquire(); // Wait
}
try {
    Thread.sleep(dish.getTime()); // Cooking
} finally {
    equipmentTaken.release();
}
```
## 7. Количество официантов и поваров задается пользователем
```java
public Simulation(int wn, int cn) {
    this.waiterNum = wn;
    this.cookerNum = cn;
    // ...
}
```
Так же есть конструктор по умолчанию.
## 8. После закрытия ресторана все принятые заказы должны быть выполнены
```java
// Simulation.java:
clientsQueue.put(new Client(-1, Order.STOP_PILL));
for (int j = 0; j < COOKERS_NUMBER; j++) {
    this.ordersQueue.put(Order.STOP_PILL);
}
// ...
waiterPool.awaitTermination(30, TimeUnit.SECONDS);
cookPool.awaitTermination(30, TimeUnit.SECONDS);
```
Где: `management/Simulation.java, workers/Cooker.java, workers/Waiter.java`
- Когда время работы (`WORK_DAY_MS`) истекает, генератор кладет стоп-сигнал (`Order.STOP_PILL`) в очередь.
- `Cooker`'ы дорабатывают текущие заказы, затем получают Стоп-заказ и завершают работу. Официанты делают то же самое.
- Главный поток ждет завершения всех задач через `awaitTermination`, гарантируя, что ни один заказ не будет потерян.

`WORK_DAY_MS` по умолчанию 12,000мс, и считется, что 1 секунда == 1 час работы. Можно сказать идёт симуляция 12-часовой смены общепита.

## 9. Формируется статистика загрузки поваров и времени ожидания.
Где: `management/Metrics.java, workers/Cooker.java, workers/Waiter.java`

- Время ожидания: Рассчитывается как разница `acceptedAt` - `createdAt` в классе `Order`. Официант записывает заказ в метрики.

- Загрузка `Cooker`'a: Повар замеряет время от взятия заказа до его готовности (`busyTime`) и общее время смены (`shiftTime`). 
Затем в `Metrics.java` считается процент производительности: `(busyTime / shiftTime) * 100%`
```java
 // Metrics.java:
double utilization = (totalShift == 0) ? 0 : ((double) totalBusy / totalShift) * 100;
System.out.printf("Cook #%d: Busy %d ms. Shift %d ms. Performance: %.1f%%\n", ...);
```
# Запуск
- Необходима Java 21+ из-за использования виртуальных потоков.
- Скомпилируйте проект.
```java
public class Main {
    public static void main(String[] args) {
        Simulation sim = new Simulation();
        sim.run();
    }
} 
```
В Intellij Idea достаточно просто запустить `main`.