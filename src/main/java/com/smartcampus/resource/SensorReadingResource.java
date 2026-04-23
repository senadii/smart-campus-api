package com.smartcampus.resource;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.repository.InMemoryDatabase;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // GET /api/v1/sensors/{sensorId}/readings
    @GET
    public List<SensorReading> getReadings() {
        List<SensorReading> list = InMemoryDatabase.readings.get(sensorId);
        if (list == null) {
            return new ArrayList<>();
        }
        return list;
    }

    // POST /api/v1/sensors/{sensorId}/readings
    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = InMemoryDatabase.sensors.get(sensorId);

        // Block readings if sensor is in MAINTENANCE mode
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor '" + sensorId + "' is in MAINTENANCE mode and cannot accept new readings.");
        }

        // Initialise the readings list for this sensor if it does not exist yet
        if (InMemoryDatabase.readings.get(sensorId) == null) {
            InMemoryDatabase.readings.put(sensorId, new ArrayList<>());
        }
        InMemoryDatabase.readings.get(sensorId).add(reading);

        // SIDE EFFECT: Update the parent sensor's currentValue to reflect the latest reading
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
