# SportComplex Control

Учебный Android-прототип для учета деятельности спортивного комплекса.

Проект сделан простым:

- интерфейс находится в XML-файлах `app/src/main/res/layout`;
- логика экранов написана на Java;
- база данных - MySQL;
- MySQL запускается через Docker;
- отдельного REST API и серверной папки нет.

## Что реализовано

- главный экран со сводными показателями;
- учет клиентов;
- учет спортивных секций;
- оформление абонементов;
- расписание тренировок;
- проверка занятости тренера и зала;
- отметка посещаемости со списанием занятия;
- финансовая и статистическая сводка.

## Запуск MySQL

В корне проекта выполнить:

```powershell
docker compose up -d
```

Если контейнер уже был создан раньше, примените исправление пользователя MySQL:

```powershell
Get-Content mysql\fix_existing_container.sql | docker exec -i sportcomplex_mysql mysql --default-character-set=utf8mb4 -uroot -prootpass
```

База будет доступна на:

- хост: `localhost`;
- порт: `3306`;
- база: `sportcomplex`;
- пользователь: `sport`;
- пароль: `sportpass`.

Для Android-эмулятора приложение подключается к MySQL через адрес `10.0.2.2:3306`. Если запускать на реальном телефоне, в `SportRepository.java` нужно заменить `10.0.2.2` на IP-адрес компьютера в локальной сети.

## Где основные файлы

- `app/src/main/java/com/example/sportcomplex/MainActivity.java` - главный экран и обработка кнопок;
- `app/src/main/java/com/example/sportcomplex/data/SportRepository.java` - подключение к MySQL и SQL-запросы;
- `app/src/main/res/layout/activity_main.xml` - общий экран с меню;
- `app/src/main/res/layout/screen_*.xml` - отдельные разделы приложения;
- `mysql/schema.sql` - таблицы и стартовые данные MySQL;
- `docker-compose.yml` - запуск MySQL через Docker.

## Запуск Android

1. Запустить MySQL командой `docker compose up -d`.
2. Открыть проект в Android Studio.
3. Запустить приложение на эмуляторе.
