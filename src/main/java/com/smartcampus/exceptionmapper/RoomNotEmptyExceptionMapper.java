package com.smartcampus.exceptionmapper;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.ErrorMessage;
@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {
    @Override
    public Response toResponse(RoomNotEmptyException ex) {
        return Response.status(409).entity(new ErrorMessage(ex.getMessage(), 409, "https://myuniversity.edu/api/docs/errors")).build();
    }
}
