## States
1. New
2. Runnable
3. Waiting
    - Waits for a condition (Eg. wait())
4. Timed Waiting
    - Waits but with a timer (Eg. wait(500) = wait up to 500ms, then runnable)
5. Blocked
    - Have worked to do, but no access to the required resource
    - Can be caused by synchronization
    - Usually not voluntary... (We try to avoid this state!)
6. Terminated
    - Thread exits run method

Possible transitions:
- New -> Runnable (start()/run())
- Runnable <-> Waiting (wait() -> Waiting, notify()/notifyAll() -> Runnable)
- Runnable <-> Timed Waiting (wait(500) -> Timed Waiting, notify()/notifyAll() -> Runnable)
- Runnable <-> Blocked
- Runnable -> Terminated (Once terminated, can never go back to any other state)

## Example
Parent: Runnable

```
worker = new Worker();
```
Parent: exec(new Worker()); <br/>
Worker: New

```
worker.start();
```
Parent: exec(worker.start()); <br/>
Worker: Runnable -> start() calls run() method - Eg. calculate(1000);
* Worker: exec(calculate(1000));

```
calculate(500);
```
Parent: exec(calculate(500)); <br/>
Worker: exec(calculate(1000)); ...

```
worker.join();
```
Parent: Waiting <br/>

```
// After join
```
Worker: Terminated <br/>
Parent: Runnable

```
}  // Program ends
```
Parent: Terminated