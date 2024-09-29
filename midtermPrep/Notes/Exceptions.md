java.lang.RuntimeException == unchecked/runtime exception
- Otherwise, it is a checked exception! Only checked exceptions MUST be caught 

Check Javadocs to see what a particular method throws explicitly :)

As long as a path starts from the root directory, it is an absolute path
- Normalization is the removal of . and .. from the path
- If it starts with ./, then it will never be an absolute path
