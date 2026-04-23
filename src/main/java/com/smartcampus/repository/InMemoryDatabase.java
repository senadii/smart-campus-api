package com.smartcampus.repository;
import com.smartcampus.model.*;
import java.util.concurrent.*;
import java.util.*;
public class InMemoryDatabase {
    public static Map<String, Room> rooms = new ConcurrentHashMap<>();
    public static Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    public static Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();
    
    static {
        Room r1 = new Room();
        r1.setId("room1");
        r1.setName("Main Hall");
        r1.setCapacity(50);
        rooms.put("room1", r1);
    }
}
