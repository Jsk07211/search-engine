## Jetty Architecture
### Connectors
- Handles TCP/IP network connections
    - Supports HTTP, HTTP/2 and SSL protocols
- Uses socket connections
    - Calling new Server() sets that up for us

### Handlers
- Determines how to respond to an HTTP request
- Supports static resources
- Supports different contexts and sessions
- Supports servlets

## Configuring Server
```
public static void main(String[] args) {
  Server server = new Server(8080);
  server.setHandler(new HelloWorld());
  
  server.start();
  server.join();
}
```

