package com.smartcampus.resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.smartcampus.model.Sensor;
import com.smartcampus.repository.InMemoryDatabase;
import com.smartcampus.exception.LinkedResourceNotFoundException;
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {
    @GET
    public Collection<Sensor> getSensors(@QueryParam("type") String type) {
        if (type != null && !type.trim().isEmpty()) {
            List<Sensor> filtered = new ArrayList<>();
            for (Sensor s : InMemoryDatabase.sensors.values()) {
                if (type.equalsIgnoreCase(s.getType())) {
                    filtered.add(s);
                }
            }
            return filtered;
        }
        return InMemoryDatabase.sensors.values();
    }
    @POST
    public Response addSensor(Sensor sensor) {
        if (!InMemoryDatabase.rooms.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Room not found");
        }
        InMemoryDatabase.sensors.put(sensor.getId(), sensor);
        return Response.status(201).entity(sensor).build();
    }
    // Sub-Resource Locator: delegates /sensors/{id}/readings to SensorReadingResource
    @Path("/{id}/readings")
    public SensorReadingResource getReadingResource(@PathParam("id") String id) {
        // Validate the sensor exists before delegating — throws 404 if not found
        if (!InMemoryDatabase.sensors.containsKey(id)) {
            throw new LinkedResourceNotFoundException("Sensor with ID '" + id + "' not found.");
        }
        return new SensorReadingResource(id);
    }
}
