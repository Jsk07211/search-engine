## RANDOM
1. ISNULL(<column name>)
    - Used to find NULL values
2. CONCAT
3. IFNULL(<column if not null>, <alt value>)
4. GROUPCONCAT(<column name> ?SEPARATOR <optional separator>)

## AGGREGATE FUNCTIONS
- If we use aggregate functions, we need a **GROUP BY** clause

```
SELECT
    course,
    COUNT(usfid) AS numProfessors
FROM faculty_courses
GROUP BY course
ORDER BY course;
```
- We group the professors by the courses they teach and see how many professors teach for each class offered

```
SELECT
    course,
    COUNT(DISTINCT(usfid)) AS 'numProfessors'
FROM faculty_courses
GROUP BY course
ORDER BY course;
```
- We can use the distinct clause here to ensure each professor only gets counted once (some professors can teach multiple sections of the same course)

## JOINS
1. INNER JOIN
    - INTERSECTION (AND)
    - Only shows when ID is present in both
    - From the example below, table1 columns get shown first (LHS)

```
SELECT *
FROM demo_users
INNER JOIN demo_phones
ON table1.userid = table2.userid;
```

2. NATURAL JOIN
    - Equivalent to INNER JOIN if tables are correctly structured
    - Attempts to join on columns with the same name

3. OUTER JOIN
    - Pick a primary table and select all columns where primary table is not NULL
    - Primary table is dependent on the JOIN clause
    - FROM table1 -> table1 is LEFT table
    - JOIN table2 -> table2 is RIGHT table

```
SELECT users.* 
FROM users 
RIGHT JOIN posts 
ON posts.user_id = users.id
```
^In the above example:
    - Left table: Users
    - Right table: Posts

## Class Example: AGGREGATE + JOIN
```
SELECT
  course,
  GROUP_CONCAT(
    CONCAT(
      first, ' ',
      IFNULL(CONCAT(middle, '. '), ''),
      last
    )
    ORBER BY last  -- Ordering for group concat
    SEPARATOR ', ' -- Separator for group concat
  ) AS 'professors'
FROM faculty_courses
NATURAL RIGHT OUTER JOIN
faculty_names      -- faculty_names is RIGHT table
GROUP BY course
ORDER BY course;
```

## Class Example: Multiple Table Joins
```
SELECT
  CONCAT(
    first, ' ',
    IFNULL(CONCAT(middle, '. '), ''),
    last
  ) AS 'name',
  CONCAT(faculty_names.usfid, '@usfca.edu') AS 'email',
  IFNULL(CONCAT('@', githubid), '') AS 'github',
  COUNT(DISTINCT(course)) AS 'courses'
FROM faculty_names
NATURAL LEFT OUTER JOIN faculty_github
NATURAL LEFT OUTER JOIN faculty_courses
GROUP BY faculty_names.usfid     -- Group by professor ID
ORBER BY last;
```
- We get the lists of the courses taught by each professor