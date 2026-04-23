package com.smartcampus.exceptionmapper;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.ErrorMessage;
@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {
    @Override
    public Response toResponse(SensorUnavailableException ex) {
        return Response.status(Response.Status.FORBIDDEN).entity(new ErrorMessage(ex.getMessage(), 403, "https://myuniversity.edu/api/docs/errors")).build();
    }
}
