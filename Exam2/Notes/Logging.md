## Severity Levels
1. TRACE (Lowest)
2. DEBUG
3. INFO
4. WARN
5. ERROR
6. FATAL (Highest)

## Logging Configurations
### Appenders
- Controls where log messages are output
- Usually to the console and log file

### Layout
- Controls what information is output for an appender
- Formats the log messages: timestamp, level, message, etc

  ** Pattern Layouts **
  - %level: level of logging event
  - %message: log message
  - %n: new line
  - %date{pattern}: timestamp + formatting of timestamp
  - %thread: thread name
  - %throwable: exception message
  - %location/%file: location where logging event is created (EXPENSIVE OPERATION)

  MORE PATTERNS [HERE](https://logging.apache.org/log4j/2.x/manual/pattern-layout.html)

### Loggers
- Identified by a name
- For a given logger, the level of messages they send can be set

<br/>

- ** Root logger **
    - Default logger, always accessible
    - Outputs ERROR messages to console by default