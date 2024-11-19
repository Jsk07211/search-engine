## Synchronized
- Protects blocks of code, not objects
- Provides **mutual exclusion** which causes blocking
- Can be used to prevent:
    - Thread interference (Atomicity)
        - Operation is an individual unit carried out by a single thread 
    - Memory consistency errors (Visibility)
- Synchronized methods are always synchronized on the `this` object

## Volatile
- Indicates a variable is unstable and may be accessed concurrently
- Provides  _lightweight_  synchronization
    - Changes are always visible to other threads
    - Does not call blocking
- Threads always read latest value (not cached value)
- Write operations cannot depend on current value (Eg. i++)
- Read operations cannot be used with other variables (Eg. volatileVar < otherVar)

## UncheckedIOException()
- Checked exceptions have an UncheckedIOException() for threads because threads cannot throw exceptions

## Random Stuff
1. Why do we synchronize putAll() methods?
    - Otherwise we will constantly lock and unlock the code, which slows it down

2. Thread Pool and Work Queue?
    - Thread pool may be efficient but not responsive
        - What happens when we run out of available threads? Our website just stops responding
    - We use in tandem with work queue so threads can pick up tasks when they are free

