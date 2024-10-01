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

## Lazy vs Eager
Lazy operations 
- Executed when needed
- May not execute intermediate operation until the stream needs it

Eager operations
- Executed immediately 

## Intermediate vs Terminal
Intermediate operations
- Always lazy
- Return a new stream

Terminal operations
- Usually eager to trigger the stream
- Returns/has side effects
- Always closes the stream

## Stateless vs Stateful
- Do I need current state to decide?
- Eg. Is this number even (Stateless) vs is this the largest number in the array (Stateful)?
  * Stateless operations are ideal for lambda expressions
  * Stateful operations are bad for parallelism
  
## Short-circuiting
Intermediate short-circuiting operation
  - Produces a finite stream from an infinite stream

Terminal short-circuiting operation
  - Terminite in finite time given infinite input
    * Eg. I only want the first 10 primes generated

## Non-interfering
- Operations should be **non-interfering and stateless** for parallelism
  - Interference occurs when the source is unsafely modified during execution
    - Eg. mutation to data source; adding things to a list
    - Eg. source of stream is collection and we are removing elements from collection

## With side-effects
- Side effects occur when operations modify state outside scope
  - Eg. appending a value to a buffer
  - modification within function affects variables outside function scope
