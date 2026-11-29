-- Створення та наповнення бази даних lab11 (Відділи — Співробітники — Завдання)
USE lab11;

DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- Відділи
CREATE TABLE departments (
    department_id INTEGER PRIMARY KEY,
    name          CHAR(30) NOT NULL,
    phone         CHAR(15)
);

-- Співробітники
CREATE TABLE employees (
    employee_id   INTEGER PRIMARY KEY,
    last_name     VARCHAR(20) NOT NULL,
    first_name    VARCHAR(10) NOT NULL,
    position      VARCHAR(20),
    department_id INTEGER NOT NULL,
    CONSTRAINT departments_employees_fk FOREIGN KEY (department_id)
        REFERENCES departments (department_id)
);

-- Завдання (при видаленні співробітника його завдання видаляються разом з ним)
CREATE TABLE tasks (
    task_id     INTEGER AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(50) NOT NULL,
    employee_id INTEGER NOT NULL,
    CONSTRAINT employees_tasks_fk FOREIGN KEY (employee_id)
        REFERENCES employees (employee_id) ON DELETE CASCADE
);

INSERT INTO departments (department_id, name, phone) VALUES
    (1, 'Відділ розробки', '044-201-11-11'),
    (2, 'Відділ тестування', '044-201-22-22'),
    (3, 'Відділ кадрів', NULL);

INSERT INTO employees (employee_id, last_name, first_name, position, department_id) VALUES
    (101, 'Петренко', 'Андрій', 'Програміст', 1),
    (102, 'Іваненко', 'Олена', 'Тімлід', 1),
    (103, 'Бойко', 'Олександр', 'Програміст', 1),
    (104, 'Сидоренко', 'Максим', 'Тестувальник', 2),
    (105, 'Кравчук', 'Ірина', NULL, 2),
    (106, 'Литвиненко', 'Наталія', 'HR-менеджер', 3);

INSERT INTO tasks (description, employee_id) VALUES
    ('Розробити форму входу', 101),
    ('Виправити помилку у звіті', 101),
    ('Провести перевірку коду', 102),
    ('Скласти план релізу', 102),
    ('Налаштувати базу даних', 103),
    ('Написати тести для API', 104),
    ('Перевірити мобільну версію', 105),
    ('Оновити штатний розклад', 106);
