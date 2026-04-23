package com.smartcampus.exceptionmapper;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import com.smartcampus.model.ErrorMessage;
import java.util.logging.Logger;

@Provider
public class ServerErrorMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(ServerErrorMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        LOGGER.severe("Internal server error: " + ex.getMessage());

        ErrorMessage error = new ErrorMessage(
            "An unexpected error occurred. Please contact the administrator.",
            500,
            "https://myuniversity.edu/api/docs/errors"
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(error).build();
    }
}
