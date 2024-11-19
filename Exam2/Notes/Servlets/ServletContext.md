## What is Context?
- Paths that determine which set of handlers will respond

```
ResourceHandler resourceHandler = new ResourceHandler();

// Otherwise 403 Forbidden Error if we try to see directories
resourceHandler.setDirectoriesListed(true);
resourceHandler.setResourceBase(".");
```
```
/**
 * Anything that goes to /resources will use my
 * handler for resourceContext
 */
ContextHandler resourceContext = new ContextHandler("/resources");

resourceContext.setHandler(resourceHandler);
```
```
/* Set servlets to handle the context
 * Can have separate ContextHandler and servletHandler, 
 * but we have a more convenient method
 */
 // This handler only responds to requests at /servlets
 servletContext.setContextPath("/servlets");
```
```
/*
 * Since servletContext's context path is /servlet,
 * we access our HelloServlet via /servlet/hello
 */
servletContext.addServlet(HelloServer.HelloServlet.class, "/hello");
```
```
// Responds to /servlet/today
servletContext.addServlet(TodayServer.TodayServlet.class, "/today");
```
```
// Catch all; Responds to /servlet/*
servletContext.addServlet(VisitServer.VisitServlet.class, "/");
```
- If there's nothing mapped to "/", /servlet shows nothing

```
server.start();
server.join();
```