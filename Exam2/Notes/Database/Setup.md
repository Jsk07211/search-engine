## Getting Started
```
mysql -h sql.cs.usfca.edu -u user013 -D user013 -p
```

SELECT name AS pet,
  age, category, animal
FROM pet_names
NATURAL RIGHT OUTER JOIN pet_types
ORDER BY age;

SELECT name AS pet,
  age, category, animal
FROM pet_types 
LEFT OUTER JOIN pet_names
ON pet_names.animal_id = pet_types.animal_id
ORDER BY category;

SELECT animal, category,
  CONCAT(legs, ' legs, ', move) AS 'about'
FROM pet_types
ORDER BY category, animal;

SELECT category,
  MAX(legs) AS 'maximum legs',
  GROUP_CONCAT(animal) AS animals
FROM pet_types
GROUP BY category;