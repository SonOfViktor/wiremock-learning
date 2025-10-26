package by.aston.laba.wiremock.service;

import by.aston.laba.wiremock.exception.LeraBotClientException;
import by.aston.laba.wiremock.dto.AssigneeTaskRequest;
import by.aston.laba.wiremock.dto.TaskDto;
import by.aston.laba.wiremock.dto.TaskFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpConnectTimeoutException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeraBotClient {
    private final RestClient restClient;

    public List<TaskDto> receiveTasks() {
        try {
            return restClient.get()
                    .uri("/tasks")
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                                throw new LeraBotClientException(res.getStatusText(), "4000");})
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new LeraBotClientException(res.getStatusText(), "5000");})
                    .body(new ParameterizedTypeReference<>() {});
        } catch (LeraBotClientException ex) {
            throw ex;
        } catch (ResourceAccessException ex) {
            if (ex.getCause() instanceof SocketTimeoutException || ex.getCause() instanceof HttpConnectTimeoutException) {
                throw new LeraBotClientException("Превышение времени запроса", "5004", ex.getCause());
            }
            throw new LeraBotClientException(ex.getMessage(), "5000", ex);
        } catch (Exception ex) {
            throw new LeraBotClientException(ex.getMessage(), "3000", ex);
        }
    }

    public List<TaskDto> receiveTasksByAssignee(TaskFilter filter) {
        try {
            return restClient.get()
                    .uri(UriComponentsBuilder.fromUri(URI.create("tasks"))
                            .queryParam("name", filter.name())
                            .queryParam("status", filter.status()).toUriString())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (HttpClientErrorException ex) {
            throw new LeraBotClientException(ex.getStatusText(), "4000");
        } catch(HttpServerErrorException ex) {
            throw new LeraBotClientException(ex.getStatusText(), "5000");
        } catch (ResourceAccessException ex) {
            if(ex.getCause() instanceof SocketTimeoutException || ex.getCause() instanceof HttpConnectTimeoutException) {
                throw new LeraBotClientException(ex.getCause().getMessage(), "5004", ex.getCause());
            }
            throw new LeraBotClientException(ex.getMessage(), "5000", ex);
        } catch (Exception ex) {
            throw new LeraBotClientException(ex.getMessage(), "3000", ex);
        }
    }

    public TaskDto assignTask(AssigneeTaskRequest taskRequest) {
        try {
            return restClient.post()
                    .uri("tasks")
                    .body(taskRequest)
                    .retrieve()
                    .body(TaskDto.class);
        } catch (HttpClientErrorException ex) {
            throw new LeraBotClientException(ex.getStatusText(), "4000");
        } catch(HttpServerErrorException ex) {
            throw new LeraBotClientException(ex.getStatusText(), "5000");
        } catch (ResourceAccessException ex) {
            if(ex.getCause() instanceof SocketTimeoutException || ex.getCause() instanceof HttpConnectTimeoutException) {
                throw new LeraBotClientException(ex.getCause().getMessage(), "5004", ex.getCause());
            }
            throw new LeraBotClientException(ex.getMessage(), "5000", ex);
        } catch (Exception ex) {
            throw new LeraBotClientException(ex.getMessage(), "3000", ex);
        }
    }
}
