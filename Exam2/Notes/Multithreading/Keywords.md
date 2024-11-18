## Synchronized
- Protects blocks of code, not objects
- Provides **mutual exclusion** which causes blocking
- Can be used to prevent:
    - Thread interference (Atomicity)
        - Operation is an individual unit carried out by a single thread 
    - Memory consistency errors (Visibility)

## Volatile
- Indicates a variable is unstable and may be accessed concurrently
- Provides  _lightweight_  synchronization
    - Changes are always visible to other threads
    - Does not call blocking
- Threads always read latest value (not cached value)
- Write operations cannot depend on current value (Eg. i++)
- Read operations cannot be used with other variables (Eg. volatileVar < otherVar)
