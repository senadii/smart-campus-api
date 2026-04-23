# 🏫 Smart Campus API

A RESTful API built using **Java 17**, **JAX-RS (Jersey)**, **Maven**, and deployed on **Apache Tomcat 9**.
The API manages campus **rooms**, **sensors**, and **sensor readings** using an in-memory data store.

---

## 📌 API Overview

The API follows REST principles and exposes three main resources:

| Resource  | Path                              | Description                          |
| --------- | --------------------------------- | ------------------------------------ |
| Discovery | `/api/v1`                         | Entry point with available endpoints |
| Rooms     | `/api/v1/rooms`                   | Manage rooms                         |
| Sensors   | `/api/v1/sensors`                 | Manage sensors                       |
| Readings  | `/api/v1/sensors/{id}/readings`   | Manage sensor readings               |

### Key Features

* Create, view, and delete rooms
* Assign sensors to rooms
* Add and retrieve sensor readings
* Filter sensors using query parameters (`?type=...`)
* Sub-resource for sensor readings
* Proper HTTP status codes and error handling

---

## ⚙️ Build & Run Instructions

### 1. Build the Project

```bash
mvn clean package
```

This generates:

```
target/smart-campus-api.war
```

### 2. Deploy to Tomcat 9

Copy the WAR file into Tomcat's `webapps` folder:

```bash
copy target/smart-campus-api.war C:\apache-tomcat-9\webapps\
```

### 3. Start Tomcat

```bash
C:\apache-tomcat-9\bin\startup.bat
```

### 4. Access the API

Base URL:

```
http://localhost:8080/smart-campus-api/api/v1
```

Test the discovery endpoint:

```bash
curl http://localhost:8080/smart-campus-api/api/v1
```

---

## 🔗 Sample curl Commands

### 1. Create a Room

```bash
curl -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id":"room-1","name":"Lab","capacity":30}'
```

### 2. Get All Rooms

```bash
curl http://localhost:8080/smart-campus-api/api/v1/rooms
```

### 3. Create a Sensor

```bash
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id":"sensor-1","type":"CO2","status":"ACTIVE","roomId":"room-1"}'
```

### 4. Add a Sensor Reading

```bash
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/sensor-1/readings \
-H "Content-Type: application/json" \
-d '{"id":"r1","value":400,"timestamp":"2026-04-23T10:00:00"}'
```

### 5. Get Sensor Readings

```bash
curl http://localhost:8080/smart-campus-api/api/v1/sensors/sensor-1/readings
```

### 6. Filter Sensors by Type

```bash
curl "http://localhost:8080/smart-campus-api/api/v1/sensors?type=CO2"
```

---

## ✅ Notes

* Returns proper HTTP status codes (`200`, `201`, `204`, `404`, `409`, `422`, `503`)
* Uses in-memory storage (data resets when server restarts)
* Designed to be simple, clear, and aligned with coursework requirements

---


## Answers to Report Questions

### Part 1: Service Architecture & Setup
**1.1. Explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.**
A: By default, JAX-RS uses the lifecycle of a resource class per request, so yes, a new instance of the resource is instantiated for every incoming HTTP request and this is not a singleton. This ensures that each request is handled independently by storing data inside the resource class itself does not persist after the request is completed. Because of this, application data must be stored in a shared location, such as a separate class (InMemoryDatabase.java) using static data structures. This way, all requests can access the same data. Since multiple Users can use the API at the same time, the server runs on multiple threads. In a case like two users trying to add data at the same time this might cause data loss and errors if it is not handled properly. 
To prevent this risk we can use thread-safe data structures such as ConcurrentHashMap and CopyOnWriteArrayList instead of standard collections like HashMap or ArrayList. 
In this system, ConcurrentHashMap is used to store Rooms and Sensors, allowing multiple threads to read and write at the same time more safely, while CopyOnWriteArrayList is used for Sensor Readings, making it more suitable for scenarios where data is read frequently and updated occasionally, as this list creates a new copy of the array every time it is modified. 

**1.2. Why is the provision of "Hypermedia" (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?**
A: HATEOAS stands for “Hypermedia As The Engine Of Application State”. It is considered as a hallmark of advanced RESTful design because it allows clients to dynamically discover what actions are possible and where resources are located just by parsing the server's response. This approach is similar to how users browse web pages by clicking links on a webpage instead of manually typing URLs to navigate a site. 
This approach also benefits client developers much more compared to static documentation, as they don’t need to forcefully hardcode URLs like http://api/v1/rooms. Instead, they can follow the links provided in the server’s response. This makes the system flexible and if the server changes its URL structure, the client won't break. As long as the relationship names or link names like “rooms” stay the same, the client can read the updated links and continue working smoothly like an interactive map that guides the client to the right place. This makes the API more flexible, maintainable, and easier to use compared to relying on static documentation.

### Part 2: Room Management
**2.1. When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing.**
A: When returning a list of rooms, returning only IDs results in a much smaller payload, which reduces network bandwidth, making the response faster. However, it increases client-side processing because the client makes additional requests for each ID to retrieve full details, leading to higher latency and the “N+1 problem”. On the other hand, returning full room objects increases the size of the response and uses more bandwidth, which may affect performance on slower connections. However, it is more efficient for the client, as all required data is received in a single request, reducing latency and simplifying processing. Therefore, returning full objects is generally more efficient for client usability, while returning only IDs is more efficient for bandwidth, and a balanced approach may be used depending on the application.

**2.2. Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.**
A: Yes, the DELETE operation in this implementation is idempotent. In REST, idempotency means that making the same request multiple times has the same effect on the server’s state as making it once. For example, If a client sends a valid DELETE /api/v1/rooms/{id} request for the first time, the room will be successfully removed from the in-memory Map, and the server will return a 204 No Content status. If the client mistakenly transmits the exact same request a second or third time, the system will not find the room and will return a 404 Not Found error. Therefore, repeated requests do not cause any additional changes, which means the operation is idempotent.

### Part 3: Sensor Operations & Linking
**3.1. We explicitly use the @Consumes(MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch?**
A: The @Consumes(MediaType.APPLICATION_JSON) annotation defines the data format that the endpoint is willing to accept and acts as a contract between the client and the server. When a request is sent, JAX-RS will be checking the Content-Type header during the routing phase. If a client sends data in a different format, such as application/xml or text/plain, JAX-RS detects the mismatch and rejects the request before it reaches the actual method. So the business logic is never executed, and no attempts are made to process or convert the data. Instead, JAX-RS automatically rejects the request and generates an HTTP 415 Unsupported Media Type error response. This “fail fast” behaviour is beneficial because it prevents invalid data from being processed, saves server resources, and removes the need for manual validation code in the application.

**3.2. You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/v1/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections?**
A: In RESTful design, path parameters are used to identify specific resources, while query parameters are used to filter or modify collections of resources. Using a path-based approach for filtering, such as /api/v1/sensors/type/CO2, make the API difficult to scale. If additional filters are needed to be added like for filtering by both type and status the number of possible URL combinations increases which may lead to complex and hardcoded routes. So to provide a more flexible and scalable solution we can use query parameters and they are preferred for 2 reasons. First, query parameters are more accurate. A path like /sensors/type/CO2 looks like a fixed sub-resource, but “type” is just a filter, not something separate. Second one is they are more flexible. Help to  easily combine filters like /sensors?type=CO2&status=active, while path-based URLs become long and hard to manage.

### Part 4: Deep Nesting with Sub-Resources
**4.1. Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class?**
A: The Sub-Resource Locator pattern improves API architecture by delegating nested request paths to separate classes instead of handling everything in one large controller. This clear separation makes classes more responsible for a specific part of the system and makes the code easier to understand, test, and maintain.
By splitting logic across multiple resources, this avoid “God class” problem that occurs when all endpoints—such as /sensors/{id}/readings/{rid}—are placed in a single controller. Large monolithic classes are difficult to manage, debug, and extend, especially when the API grows. This approach improves scalability and flexibility, since new sub-resources can be added with minimal impact on existing code. Additionally, the parent resource can pass context (like sensorId) to the sub-resource, allowing it to handle requests more efficiently without reprocessing the URL. Overall, delegating logic results in a more modular, maintainable, and scalable API design.

### Part 5: Advanced Error Handling, Exception Mapping & Logging
**5.1. Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?**
A: HTTP 422 Unprocessable Entity is more semantically accurate than 404 Not Found when the problem is inside the request body rather than the URL. A 404 means the resource identified in the URL does not exist (e.g., requesting /sensors/999 when that sensor isn’t found). The issue is with the endpoint target itself.
But 422 is used when the request is valid in structure and correctly reach the endpoint, but the data inside it is logically wrong. For an example, a POST /sensors request may include a roomId that doesn’t exist. The request is well-formed, but the server cannot process it because of invalid data in it.
The key difference is that 404 refers to a missing resource in the URL, while 422 refers to invalid or inconsistent data in the payload. Using 422 clearly communicates that the request was understood but rejected due to semantic errors, making APIs eeasier to debug and more aligned with REST principles.

**5.2. From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?**
A:Exposing internal Java stack traces to external API consumers is a serious security risk as it reveals detailed internal information and attackers use them to plan targeted attacks. Stack traces enable technology and version fingerprinting. Which include framework names and versions (e.x.Tomcat), allowing attackers to search for known vulnerabilities in those exact versions and exploit them.
By exposing internal architecture of the application reveal how the system is structured and where key logic resides. Which will help hackers to get blueprint of the codebase.
Stack traces can also reveal exact line numbers and logic flaws. If an error like a NullPointerException occurs, attackers can identify which input caused the failure and use that knowledge to make malicious requests that trigger crashes or bypass validation, potentially leading to denial-of-service or deeper exploitation.
Additionally, stack traces might also include server file paths which expose details about the operating system and deployment structure, which can aid an attacker who is targeting the environment.
Overall, a stack trace acts like a map of the system’s internals. To mitigate this risk, applications should log full error details only on the server side and return a generic error message (e.g., HTTP 500) to clients, preventing leakage of sensitive implementation details. `ServerErrorMapper` is made to prevent this kind of risks. 

**5.3. Why is it advantageous to use JAX-RS filters for cross-cuttingconcerns like logging, rather than manually inserting Logger.info() statements inside every single resource method??**
A:Using JAX-RS filters for logging is better than placing Logger.info() in every resource method because it follows Separation of Concerns and DRY (Don’t Repeat Yourself).
A single LoggingFilter can handle logging for all requests and responses automatically instead of duplicating the same logging code in methods like getRooms, addSensor, or addReading. This also help to improve maintainability of the system. With manual logging, you would have to update every method individually, which is an error-prone.
Another advantage is reliability is this act as a filter runs for every request by defaulta and guarantees complete coverage even as the API grows. Overall, filters keep resource classes focused purely on business logic, making the code cleaner, easier to read, and more scalable.

