package com.clinware.stack;

import jakarta.inject.Singleton;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST API for the stack. The full contract is in the README.
 *
 * <p>One instance serves every request, and requests run on several threads.
 * Each endpoint holds the stack's lock while it changes the stack and takes its
 * snapshot, so a response always describes the result of that request alone.
 */
@Path("/api/stack")
@Singleton
@Produces(MediaType.APPLICATION_JSON)
public class StackResource {

    private final MinStack stack = new MinStack();

    @GET
    public StackState state() {
        synchronized (stack) {
            return StackState.of(stack);
        }
    }

    @POST
    @Path("/push")
    public StackState push(String body) {
        long value = PushRequest.parse(body).value();
        synchronized (stack) {
            stack.push(value);
            return StackState.of(stack);
        }
    }

    @POST
    @Path("/pop")
    public PopResponse pop() {
        synchronized (stack) {
            String popped = Long.toString(stack.pop());
            return new PopResponse(popped, StackState.of(stack));
        }
    }

    @GET
    @Path("/peek")
    public ValueResponse peek() {
        synchronized (stack) {
            return ValueResponse.of(stack.peek());
        }
    }

    @GET
    @Path("/min")
    public ValueResponse min() {
        synchronized (stack) {
            return ValueResponse.of(stack.min());
        }
    }

    @DELETE
    public StackState clear() {
        synchronized (stack) {
            stack.clear();
            return StackState.of(stack);
        }
    }
}
