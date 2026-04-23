package com.smartcampus.resource;

import java.util.Collection;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;
import com.smartcampus.repository.InMemoryDatabase;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    // GET /api/v1/rooms — returns all rooms
    @GET
    public Collection<Room> getRooms() {
        return InMemoryDatabase.rooms.values();
    }

    // POST /api/v1/rooms — create a new room
    @POST
    public Response createRoom(Room room) {
        InMemoryDatabase.rooms.put(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    // GET /api/v1/rooms/{id} — fetch a specific room by ID
    @GET
    @Path("/{id}")
    public Response getRoom(@PathParam("id") String id) {
        Room room = InMemoryDatabase.rooms.get(id);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"errorMessage\":\"Room not found\",\"errorCode\":404}")
                    .build();
        }
        return Response.ok(room).build();
    }

    // DELETE /api/v1/rooms/{id}
    @DELETE
    @Path("/{id}")
    public Response deleteRoom(@PathParam("id") String id) {
        boolean hasSensors = false;
        for (com.smartcampus.model.Sensor sensor : InMemoryDatabase.sensors.values()) {
            if (id.equals(sensor.getRoomId())) {
                hasSensors = true;
                break;
            }
        }

        if (hasSensors) {
            throw new RoomNotEmptyException(
                    "Room '" + id + "' cannot be deleted because it still has active sensors assigned to it.");
        }

        if (InMemoryDatabase.rooms.remove(id) != null) {
            return Response.noContent().build(); // 204 No Content
        }

        return Response.status(Response.Status.NOT_FOUND).build(); // 404
    }
}
