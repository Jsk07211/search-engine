Abstract
- A constructor cannot be abstract 
    - A constructor CANNOT be overriden
    - An abstract method MUST be overriden
    
- A static method cannot be abstract
    - A static method is always defining a method for a class
    - An abstract method is has no implementation for the class; it is to be implemented by its subclasses
    
extends
- Can only extend from one superclass; is-a relationship

implements
- Can implement multiple interfaces (lightweight classes)
- Interfaces != class (unlike abstract classes)
- is-a relationship

Interfaces
- No instance members!
    - All members are public, static and final (all three keywords are automatically applied even if we don't specify)
    - Not good for storing information because of these restrictions
    - Methods all have to be abstract, static or default (implicitly public)
- Interfaces can extends other interfaces (Eg. Collections)
    
default
- Implementation that doesn't depend on instance data

final (Cannot be redefined!)
- variable: Cannot be reinitialized
    - Prevents reference from changing
- method: cannot be overridden (Should use it sparingly though!)
    - private final methods aren't really a thing because private methods are visible only within the class, hence it won't be overriden by its subclasses
    - public (for all) and protected (public within its package) methods do use final though!
- class: cannot be inherited