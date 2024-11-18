## Enabling Assertions
- Uses the `-ea` flag

## Uses for Assertion
### Internal Invariants
- When we know something should be invariant and we want to confirm

```
if (i <= 0) {
  // DO SOMETHING
} else {
  assert i > 0;  // Should only reach this point provided i > 0
}

```

### Control Invariants
- When we want to ensure the flow of control is working as expected

```
void foo(int i) {
  for (i < 10) {
    if (i < 10) {
      return;
    }
  }
  assert false; // Execution should never reach this point
}
```

### Private Preconditions/Postconditions
- **DO NOT USE** to check parameters of **PUBLIC** methods

#### Preconditions
- Confirm adherence to precondition in non-public method
DO:

```
private String convertString(String text) {
  assert text != null;
  
  // DO SOMETHING
  return text;
}
```

DO NOT:

```
public void addWord(String word) {
  // assert word != null;
  words.add(convertString(word));
}
```
For the above example, do this instead:

```
public void addWord(String word) {
  if (word != null) {
    words.add(convertString(word));
  }
}
```

#### Postconditions
```
if (i < 0) {
  i = 50;
}
assert i > 0;
```

## Warnings
- Use to verify assumptions made by programmer
- Use to verify input in **PRIVATE** methods

<br/>

- **DO NOT** use to validate user input in **PUBLIC** methods
    - We always need validation enabled here
- **DO NOT** use to perform **NECESSARY** operations
     - We always need the action to be performed

Example of necessary operation:

```
assert nums.add(10);
```

