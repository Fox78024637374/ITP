# Лабораторная работа 7: Лямбды и Stream API

Условие: [`assignments/lab07-stream-api.md`](../assignments/lab07-stream-api.md).

Из корня репозитория запустите:

```bash
./mvnw -pl lab07 test
```

Windows PowerShell: `.\\mvnw.cmd -pl lab07 test`.

Основной код размещайте в `src/main/java/edu/course/lab07/`, тесты — в `src/test/java/edu/course/lab07/`. В начале каждого Java-файла укажите `package edu.course.lab07;`.

Модуль независим от остальных лабораторных. Если нужны модели из предыдущей работы, перенесите и при необходимости адаптируйте только нужные классы в этот модуль. Начальная успешная сборка не является выполнением задания: создайте реализацию и собственные тесты по условию.

## Реализация

Профиль — инженерия систем искусственного интеллекта: модель `Sample` (`id`, `label`, `source`, `featureCount`, `status`) и перечисление `SampleStatus` в `edu.course.lab07`.

- `StringPipeline.normalize` — подготовительная часть: `filter` отбрасывает `null` и пустые/пробельные строки, `map` обрезает пробелы и переводит в верхний регистр, `sorted` сортирует по длине, затем по алфавиту, `toList` возвращает новый список.
- `DataAnalytics.filterByStatus` — `filter` по статусу.
- `DataAnalytics.sortedNormalizedLabels` — `map` (нормализация меток: `trim` и нижний регистр), `sorted`, `toList`.
- `DataAnalytics.countBySource` — терминальная операция `collect(Collectors.groupingBy(Sample::getSource, Collectors.counting()))`.
- `DataAnalytics.maxByFeatureCount` — `max(Comparator.comparingInt(Sample::getFeatureCount))`, результат — `Optional<Sample>`.
- `DataAnalytics.sortedByFeatureCountAndId` — `sorted(comparingInt(getFeatureCount).thenComparing(getId))`, возвращается новый список.

Аналитика не содержит обычных циклов, не изменяет входной список, не использует внешние коллекции и `parallelStream`. `Optional.get()` в коде нет: в тесте максимум извлекается только после проверки через `orElseThrow()`.

## Тесты

- `StringPipelineTest` — подготовительная часть: `"java", "", "git", "maven", "api"` → `"API", "GIT", "JAVA", "MAVEN"`, проверка неизменности исходного списка, пустой список, `null` и пробельные значения.
- `DataAnalyticsTest` — фильтр по статусам, нормализованные метки, счёт по источникам, максимум через `Optional` (включая пустой список), сортировка по двум ключам с равными первичными, один элемент, отсутствие изменения входного списка, `null`-список и `null`-статус.
