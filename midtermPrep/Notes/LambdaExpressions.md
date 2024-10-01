## Functional Interface
- Can only be applied to classes with **ONE** abstract method
  - So we know for sure which method we are writing a lambda expression for 
  - No limit to the number of default or static methods though 

Instances of functional interfaces can be created with lambda expressions or method references


## 24 Sep Lecture
word.sort((one, two) -> Integer.compare(one.legnth(), two.length())));
  - It can infer type of one and two since **sort** expects to compare between two strings
  - '->' is also referred to as 'yield'; if we only have one line, we can do -> without needing
    a return statement or curly braces
    
More verbose version:
word.sort((String one, String two) -> {
  return Integer.compare(one.length(), two.length();
});

Lambda functions lets us pass functions like objects (but they are not objects)
  - Eg. We just passed the function as though it were a Comparator object
  
Comparator has a lot of static functions we can use to create more lambda expressions
Eg.
```Java
words.sort(Comparator.comparingInt(s->s.length()));

// Using length function as a lambda expression
word.sort(Comparator.comparingInt(String::length));
```

Equivalent to (really iffy non-compilable Haskell code):
```Haskell
-- s.length() is function, f, that we apply to each item in the array 

wordSort :: (a -> a) -> [String] -> [String]
wordSort f arr = todo
```

## Link to Javadocs
[Package java.util.function](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/function/package-summary.html)
