package com.scholarshipsync.core.model.dto;

/**
 * The outcome of an action: it worked or it did not, plus a message
 * that can be shown to the user.
 */
public final class Result {
    private final boolean ok;
    private final String message;

    private Result(boolean ok, String message) {
        this.ok = ok;
        this.message = message;
    }

    public static Result success(String message) {
        return new Result(true, message);
    }

    public static Result failure(String message) {
        return new Result(false, message);
    }

    public boolean isOk() { return ok; }
    public String getMessage() { return message; }
}
