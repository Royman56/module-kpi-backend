package com.sixbell.monitoring.modulekpi.api.infrastructure.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.infrastructure.configuration.errors.ErrorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import com.fasterxml.jackson.databind.JavaType;

import java.util.List;
import java.util.Map;

/**
 * Utility class for HTTP testing with MockMvc that provides convenient methods
 * for making HTTP requests and handling responses with type safety.
 * Handles both successful responses (ResponseBase) and error responses (ErrorResponse).
 */
@Component
public class HttpUtil {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Performs a GET request and returns the response as a typed object.
     * For successful responses (200-299), returns ResponseBase with typed content.
     * For error responses (400+), returns ErrorResponse.
     *
     * @param url the URL to GET
     * @param contentType the expected content type within ResponseBase (for success responses)
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response (ResponseBase<T> or ErrorResponse)
     */
    public <T> HttpTestResult<T> get(String url, Class<T> contentType) {
        try {
            ResultActions resultActions = mockMvc.perform(
                    MockMvcRequestBuilders.get(url)
                            .contentType(MediaType.APPLICATION_JSON)
            );

            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            Object response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                // Success response - parse as ResponseBase<T>
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            } else if (status >= 400 && !responseContent.isEmpty()) {
                // Error response - parse as ErrorResponse
                response = objectMapper.readValue(responseContent, ErrorResponse.class);
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing GET request to " + url, e);
        }
    }

    /**
     * Performs a GET request and returns the response as a ResponseBase with typed content.
     *
     * @param url the URL to GET
     * @param contentType the expected content type within ResponseBase
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response
     */
    public <T> HttpTestResult<ResponseBase<T>> getWithResponseBase(String url, Class<T> contentType) {
        try {
            ResultActions resultActions = mockMvc.perform(
                    MockMvcRequestBuilders.get(url)
                            .contentType(MediaType.APPLICATION_JSON)
            );

            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            ResponseBase<T> response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing GET request to " + url, e);
        }
    }

    /**
     * Performs a POST request with a request body and returns the response as a typed object.
     * For successful responses (200-299), returns ResponseBase with typed content.
     * For error responses (400+), returns ErrorResponse.
     *
     * @param url the URL to POST to
     * @param requestBody the request body object
     * @param contentType the expected content type within ResponseBase (for success responses)
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response (ResponseBase<T> or ErrorResponse)
     */
    public <T> HttpTestResult<T> post(String url, Object requestBody, Class<T> contentType) {
        try {
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post(url)
                    .contentType(MediaType.APPLICATION_JSON);

            if (requestBody != null) {
                requestBuilder.content(objectMapper.writeValueAsString(requestBody));
            }

            ResultActions resultActions = mockMvc.perform(requestBuilder);
            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            Object response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                // Success response - parse as ResponseBase<T>
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            } else if (status >= 400 && !responseContent.isEmpty()) {
                // Error response - parse as ErrorResponse
                response = objectMapper.readValue(responseContent, ErrorResponse.class);
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing POST request to " + url, e);
        }
    }

    /**
     * Performs a POST request with a request body and returns the response as a ResponseBase with typed content.
     *
     * @param url the URL to POST to
     * @param requestBody the request body object
     * @param contentType the expected content type within ResponseBase
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response
     */
    public <T> HttpTestResult<ResponseBase<T>> postWithResponseBase(String url, Object requestBody, Class<T> contentType) {
        try {
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post(url)
                    .contentType(MediaType.APPLICATION_JSON);

            if (requestBody != null) {
                requestBuilder.content(objectMapper.writeValueAsString(requestBody));
            }

            ResultActions resultActions = mockMvc.perform(requestBuilder);
            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            ResponseBase<T> response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing POST request to " + url, e);
        }
    }

    /**
     * Performs a PUT request with a request body and returns the response as a typed object.
     * For successful responses (200-299), returns ResponseBase with typed content.
     * For error responses (400+), returns ErrorResponse.
     *
     * @param url the URL to PUT to
     * @param requestBody the request body object
     * @param contentType the expected content type within ResponseBase (for success responses)
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response (ResponseBase<T> or ErrorResponse)
     */
    public <T> HttpTestResult<T> put(String url, Object requestBody, Class<T> contentType) {
        try {
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put(url)
                    .contentType(MediaType.APPLICATION_JSON);

            if (requestBody != null) {
                requestBuilder.content(objectMapper.writeValueAsString(requestBody));
            }

            ResultActions resultActions = mockMvc.perform(requestBuilder);
            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            Object response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                // Success response - parse as ResponseBase<T>
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            } else if (status >= 400 && !responseContent.isEmpty()) {
                // Error response - parse as ErrorResponse
                response = objectMapper.readValue(responseContent, ErrorResponse.class);
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing PUT request to " + url, e);
        }
    }

    /**
     * Performs a PUT request with a request body and returns the response as a ResponseBase with typed content.
     *
     * @param url the URL to PUT to
     * @param requestBody the request body object
     * @param contentType the expected content type within ResponseBase
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response
     */
    public <T> HttpTestResult<ResponseBase<T>> putWithResponseBase(String url, Object requestBody, Class<T> contentType) {
        try {
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put(url)
                    .contentType(MediaType.APPLICATION_JSON);

            if (requestBody != null) {
                requestBuilder.content(objectMapper.writeValueAsString(requestBody));
            }

            ResultActions resultActions = mockMvc.perform(requestBuilder);
            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            ResponseBase<T> response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing PUT request to " + url, e);
        }
    }

    /**
     * Performs a DELETE request and returns the response as a typed object.
     * For successful responses (200-299), returns ResponseBase with typed content.
     * For error responses (400+), returns ErrorResponse.
     *
     * @param url the URL to DELETE
     * @param contentType the expected content type within ResponseBase (for success responses)
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response (ResponseBase<T> or ErrorResponse)
     */
    public <T> HttpTestResult<T> delete(String url, Class<T> contentType) {
        try {
            ResultActions resultActions = mockMvc.perform(
                    MockMvcRequestBuilders.delete(url)
                            .contentType(MediaType.APPLICATION_JSON)
            );

            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            Object response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                // Success response - parse as ResponseBase<T>
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            } else if (status >= 400 && !responseContent.isEmpty()) {
                // Error response - parse as ErrorResponse
                response = objectMapper.readValue(responseContent, ErrorResponse.class);
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing DELETE request to " + url, e);
        }
    }

    /**
     * Performs a GET request with query parameters.
     * For successful responses (200-299), returns ResponseBase with typed content.
     * For error responses (400+), returns ErrorResponse.
     *
     * @param url the base URL
     * @param params the query parameters
     * @param contentType the expected content type within ResponseBase (for success responses)
     * @param <T> the type of the content
     * @return HttpTestResult containing status and typed response (ResponseBase<T> or ErrorResponse)
     */
    public <T> HttpTestResult<T> getWithParams(String url, Map<String, String> params, Class<T> contentType) {
        try {
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get(url)
                    .contentType(MediaType.APPLICATION_JSON);

            if (params != null) {
                params.forEach(requestBuilder::param);
            }

            ResultActions resultActions = mockMvc.perform(requestBuilder);
            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            Object response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                // Success response - parse as ResponseBase<T>
                response = objectMapper.readValue(responseContent, 
                    objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, contentType));
            } else if (status >= 400 && !responseContent.isEmpty()) {
                // Error response - parse as ErrorResponse
                response = objectMapper.readValue(responseContent, ErrorResponse.class);
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing GET request to " + url, e);
        }
    }

    /**
     * Performs a GET request and returns the response as a List of typed objects.
     * For successful responses (200-299), returns ResponseBase with List<T> content.
     * For error responses (400+), returns ErrorResponse.
     *
     * @param url the URL to GET
     * @param elementType the type of elements in the List
     * @param <T> the type of the list elements
     * @return HttpTestResult containing status and typed response (ResponseBase<List<T>> or ErrorResponse)
     */
    public <T> HttpTestResult<List<T>> getWithList(String url, Class<T> elementType) {
        try {
            ResultActions resultActions = mockMvc.perform(
                    MockMvcRequestBuilders.get(url)
                            .contentType(MediaType.APPLICATION_JSON)
            );

            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            int status = resultActions.andReturn().getResponse().getStatus();

            Object response = null;
            if (status >= 200 && status < 300 && !responseContent.isEmpty()) {
                // Success response - parse as ResponseBase<List<T>>
                JavaType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, elementType);
                JavaType responseType = objectMapper.getTypeFactory().constructParametricType(ResponseBase.class, listType);
                response = objectMapper.readValue(responseContent, responseType);
            } else if (status >= 400 && !responseContent.isEmpty()) {
                // Error response - parse as ErrorResponse
                response = objectMapper.readValue(responseContent, ErrorResponse.class);
            }

            return new HttpTestResult<>(status, response, responseContent);
        } catch (Exception e) {
            throw new RuntimeException("Error performing GET request to " + url, e);
        }
    }

    /**
     * Result wrapper containing HTTP status, typed response, and raw response content.
     * Response can be either ResponseBase<T> (for success) or ErrorResponse (for errors).
     *
     * @param <T> the type of the content in ResponseBase
     */
    public static class HttpTestResult<T> {
        private final int status;
        private final Object response; // Can be ResponseBase<T> or ErrorResponse
        private final String rawContent;

        public HttpTestResult(int status, Object response, String rawContent) {
            this.status = status;
            this.response = response;
            this.rawContent = rawContent;
        }

        public int getStatus() {
            return status;
        }

        @SuppressWarnings("unchecked")
        public ResponseBase<T> getSuccessResponse() {
            if (isSuccess() && response instanceof ResponseBase) {
                return (ResponseBase<T>) response;
            }
            return null;
        }

        public ErrorResponse getErrorResponse() {
            if (isError() && response instanceof ErrorResponse) {
                return (ErrorResponse) response;
            }
            return null;
        }

        public Object getResponse() {
            return response;
        }

        public String getRawContent() {
            return rawContent;
        }

        public boolean isSuccess() {
            return status >= 200 && status < 300;
        }

        public boolean isClientError() {
            return status >= 400 && status < 500;
        }

        public boolean isServerError() {
            return status >= 500;
        }

        public boolean isError() {
            return status >= 400;
        }
    }
} 