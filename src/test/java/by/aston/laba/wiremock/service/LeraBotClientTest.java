package by.aston.laba.wiremock.service;

import by.aston.laba.wiremock.dto.AssigneeTaskRequest;
import by.aston.laba.wiremock.dto.TaskDto;
import by.aston.laba.wiremock.dto.TaskFilter;
import by.aston.laba.wiremock.enums.Status;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest
@AutoConfigureWireMock(port = 0)
@ActiveProfiles("test")
class LeraBotClientTest {

    @Value("${wiremock.server.port}")
    String port;

    @Autowired
    LeraBotClient leraBotClient;

    @Test
    void receiveTasks_shoudReturnTasks_whenStatus200() {
        WireMock.stubFor(WireMock.get(WireMock.urlEqualTo("/tasks"))
                .willReturn(WireMock.ok()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
//                        .withTransformers("response-template")));
                        .withBodyFile("all-tasks.json")));

        List<TaskDto> actual = leraBotClient.receiveTasks();
        List<TaskDto> expected = createTasksForReceiveTasksApi();

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void receiveTasks_shoudReturn4000Error_whenStatus400() {
        WireMock.stubFor(WireMock.get(WireMock.anyUrl())
                .willReturn(WireMock.badRequest()));

        assertThatThrownBy(() -> leraBotClient.receiveTasks())
                .hasMessage("Bad Request")
                .hasFieldOrPropertyWithValue("code", "4000");
    }

    @Test
    void receiveTasks_shoudReturn5000Error_whenStatus500() {
        WireMock.stubFor(WireMock.get(WireMock.anyUrl())
                .willReturn(WireMock.serverError()));

        assertThatThrownBy(() -> leraBotClient.receiveTasks())
                .hasMessage("Server Error")
                .hasFieldOrPropertyWithValue("code", "5000");
    }

    @Test
    void receiveTasks_shoudReturn3000Error_whenReadTimeout() {
        WireMock.stubFor(WireMock.get(WireMock.urlEqualTo("/tasks"))
                .willReturn(WireMock.ok()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBodyFile("all-tasks.json")
                        .withFixedDelay(3000)));

        assertThatThrownBy(() -> leraBotClient.receiveTasks())
                .hasMessage("Превышение времени запроса")
                .hasFieldOrPropertyWithValue("code", "5004");
    }

    @Test
    void receiveTasksByAssignee_shoudReturnTasks_whenStatus200() {
        TaskFilter taskFilter = new TaskFilter("KonstantinAlver", Status.DONE);

        WireMock.stubFor(WireMock.get(WireMock.urlPathEqualTo("/tasks"))
                .withQueryParams(Map.of("name", WireMock.equalTo("KonstantinAlver"),
                        "status", WireMock.equalTo("DONE")))
                .willReturn(WireMock.ok()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBodyFile("query-tasks.json")));

        List<TaskDto> actual = leraBotClient.receiveTasksByAssignee(taskFilter);
        List<TaskDto> expected = createTasksForQueryTasksApi();

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void assignTask_shoudReturnTask_whenStatus200() {
        TaskDto expected = new TaskDto("LBC-1000", "Создать новый банк",
                "Сергей Ермолаев", LocalDate.of(2025, 10, 15), Status.BACKLOG);

        stubFor(WireMock.post(WireMock.urlEqualTo("/tasks"))
                .withRequestBody(WireMock.matchingJsonPath("$.assignee", equalTo("Сергей Ермолаев")))
                .withRequestBody(WireMock.matchingJsonPath("$.title", equalTo("Создать новый банк")))
                .willReturn(WireMock.ok()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBodyFile("assign-task.json")));

        TaskDto actual = leraBotClient.assignTask(new AssigneeTaskRequest("Сергей Ермолаев", "Создать новый банк"));

        assertThat(actual).isEqualTo(expected);
        WireMock.verify(1, WireMock.postRequestedFor(WireMock.urlPathEqualTo("/tasks")));
    }

    private List<TaskDto> createTasksForReceiveTasksApi() {
        return List.of(
                new TaskDto("LBC-123", "Покрыть тестами http клиенты",
                        "Евгений Мамычкин", LocalDate.now(), Status.WORKED),
                new TaskDto("LBC-321", "Напиши Hello world",
                        "София Чеботарёва", LocalDate.now(), Status.IN_REVIEW));
    }

    private List<TaskDto> createTasksForQueryTasksApi() {
        return List.of(
                new TaskDto("LBC-567", "Покрыть тестами http клиенты",
                        "KonstantinAlver", LocalDate.of(2025, 10, 24), Status.DONE),
                new TaskDto("LBC-765", "Рефакторинг всех микросервисов",
                        "KonstantinAlver", LocalDate.of(2025, 10, 14), Status.DONE));
    }

    @AfterEach
    void tearDown() {
        Assertions.assertTrue(
                getAllServeEvents().stream().allMatch(ServeEvent::getWasMatched),
                "Не все заглушки wiremock вызваны правильно!");
    }

}