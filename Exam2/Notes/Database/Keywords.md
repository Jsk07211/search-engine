## RANDOM
1. ISNULL(<column name>)
    - Used to find NULL values
2. CONCAT
    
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