## HASHCODES
```Java
int i = 0;
System.out.println(i.hashCode());
```

- METHODS CANNOT BE USED ON PRIMITIVE TYPES!!
  
```Java
Integer arr[] = new arr[] {1, 2, 3};
System.out.println(arr[0].hashCode());
```

hashCode gets bucket number is the address of the element inside the set/map
hashCode returns int value of Integer for this case (Overrides hashCode from Object)
  - Code will not crash 

## STRING VS STRINGBUILDER
- Mutations to Strings only take effect if we capture the return value
- Scope matters for strings! Static variables can be changed by all methods since += automatically has the text point to the new buffer
