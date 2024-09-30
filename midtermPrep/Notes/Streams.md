|---------------------------------------------------------|
| Stream                         | Collection             |
|---------------------------------------------------------|
|Computation Pipeline            | Data Structure         |
|(Series of actions)             | (Storage)              |
|---------------------------------------------------------|
| Infinite/Finite                | Finite                 |
|---------------------------------------------------------|
| Lazy Intermediate Operations   | Eager Operations       |
| (Performed when results needed)| (Performed immediately)|
|---------------------------------------------------------|
| Functional Operations          | Mutative Operations    |
| (No side effects)              | (Has side effects)     |
|---------------------------------------------------------|
| Consumable                     | Permanent              |
|---------------------------------------------------------|
* Streams are closeable resources -- once you finish using it, it closes
  * They are closed by the terminal operation :tada:
  
Stateless vs Stateful
- Do I need current state to decide?
- Eg. Is this number even (Stateless) vs is this the largest number in the array (Stateful)?
  * Stateless operations are ideal for lambda expressions
  

