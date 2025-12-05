package com.sixbell.monitoring.modulekpi.api.infrastructure.configuration.errors;

/**
 * Represents a custom exception extending {@link RuntimeException}.
 * <p>
 * This class provides constructors to specify an error message and, optionally,
 * an underlying cause for the exception. It can serve as a base class for custom
 * exceptions in the application.
 *
 * <p>Usage example:</p>
 * <pre>
 *     throw new BaseException("An error occurred");
 *     throw new BaseException("An error occurred", cause);
 * </pre>
 *
 * @see RuntimeException
 */
public class BaseException extends RuntimeException {

    /**
     * Creates a new instance of {@code BaseException} with a specified error message
     * and an underlying cause.
     *
     * @param message the error message describing the exception.
     * @param cause   the underlying cause of the exception (maybe {@code null}).
     */
    public BaseException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new instance of {@code BaseException} with a specified error message.
     *
     * @param message the error message describing the exception.
     */
    public BaseException(String message) {
        super(message);
    }
}
