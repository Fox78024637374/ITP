# Лабораторная работа 8: Конкурентная обработка

Условие: [`assignments/lab08-concurrency.md`](../assignments/lab08-concurrency.md).

Из корня репозитория запустите:

```bash
./mvnw -pl lab08 test
```

Windows PowerShell: `.\\mvnw.cmd -pl lab08 test`.

Основной код размещайте в `src/main/java/edu/course/lab08/`, тесты — в `src/test/java/edu/course/lab08/`. В начале каждого Java-файла укажите `package edu.course.lab08;`.

Модуль независим от остальных лабораторных. Если нужны модели из предыдущей работы, перенесите и при необходимости адаптируйте только нужные классы в этот модуль. Начальная успешная сборка не является выполнением задания: создайте реализацию и собственные тесты по условию.

В этом модуле уже даны `TaskFunction<T,R>` и `TaskResult<R>`. В `BatchProcessor<T,R>` оба метода пока выбрасывают `UnsupportedOperationException`: замените эти заглушки своей реализацией и добавьте тесты. Никакие исходные тесты не вызывают заглушки, поэтому стартовая сборка проходит.

## Реализация

- `BatchProcessor.processSequentially` — идёт по входному списку, ловит `Exception` от `TaskFunction.apply` и складывает `TaskResult.success(i, value)` либо `TaskResult.failure(i, error)`; успешные результаты не теряются из-за соседней ошибки.
- `BatchProcessor.processConcurrently` — на каждый элемент создаёт `Callable<TaskResult<R>>`, отправляет его в переданный `ExecutorService` и сохраняет `Future` в списке в порядке входа. Затем `future.get()` вызывается в том же порядке: порядок результата не зависит от того, какая задача завершилась раньше. Задачи ничего не пишут в общую коллекцию — каждая возвращает своё значение.
- `ExecutionException` (если задача завершилась фатальной ошибкой, которую `Exception` не ловит) обрабатывается: причина-`Exception` становится `TaskResult.failure(i, cause)`, `Error` пробрасывается дальше.
- При `InterruptedException` во время ожидания `future.get()` незавершённые `Future` отменяются через `cancel(true)`, флаг прерывания восстанавливается (`Thread.currentThread().interrupt()`), исключение пробрасывается вызывающему — молчаливое продолжение отсутствует.
- `BatchProcessor` не вызывает `shutdown`/`shutdownNow` у переданного executor: владелец executor — вызывающий код. Тесты создают executor, проверяют `isShutdown() == false` после вызова и завершают его в `finally` через `shutdown()` + `awaitTermination`.
- Профиль — инженерия систем искусственного интеллекта: `NumericStats` (record: сумма и среднее) и `NumericStatsCalculator.calculate(int[])`. Для null/пустого массива бросается `IllegalArgumentException`, который через `BatchProcessor` превращается в `TaskResult.failure` для этой части данных. В тесте на трёх частях `[1,2,3]`, `[]`, `[4,5]` вторая часть даёт ошибку, остальные — `NumericStats(6, 2.0)` и `NumericStats(9, 4.5)`.

## Тесты

- `CallableBasicsTest` — подготовительная часть: три `Callable<Integer>` (10, 20, 30) через `Executors.newFixedThreadPool(2)`, `Future` в порядке отправки, результат `[10, 20, 30]`, `shutdown` в `finally`, без `Thread.sleep` и без измерения скорости.
- `BatchProcessorTest` — пустой набор, порядок и значения, порядок при разном времени завершения (управляется `CountDownLatch`, а не `sleep`), одна ошибочная задача среди успешных (последовательно и конкурентно), checked-исключение становится ошибкой элемента, входной список не изменяется, `BatchProcessor` не завершает executor, `InterruptedException` пробрасывается с восстановленным флагом, null-аргументы отклоняются.
- `NumericStatsCalculatorTest` — сумма/среднее, отказ для null и пустого массива, обработка набора частей с одной некорректной частью.
