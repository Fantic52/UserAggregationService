package com.test.task.useraggregatingservice.service;

import com.test.task.useraggregatingservice.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@SpringBootTest
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserAggregationServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserAggregationService userAggregationService;

    @Test
    void testGetAllUsersWithoutFilter() {
        var response = userAggregationService.getAllUsers(0, 10, null, null, null);
        var users = response.getContent();

        assertThat(users).hasSize(6);
        assertThat(response.getTotalElements()).isEqualTo(6);
    }

    @Test
    void testGetUsersWithPagination() {
        var page1 = userAggregationService.getAllUsers(0, 4, null, null, null);
        var page2 = userAggregationService.getAllUsers(1, 4, null, null, null);

        assertThat(page1.getContent()).hasSize(4);
        assertThat(page2.getContent()).hasSize(2);
        assertThat(page1.getTotalElements()).isEqualTo(6);
        assertThat(page2.getTotalElements()).isEqualTo(6);
    }

    @Test
    void testGetUsersWithFilter() {
        var response = userAggregationService.getAllUsers(0, 10, "Mary", null, null);
        var users = response.getContent();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getName()).isEqualTo("Mary");
        assertThat(response.getTotalElements()).isEqualTo(1);
    }

    @Test
    void testGetUsersWithUsernameFilter() {
        var response = userAggregationService.getAllUsers(0, 10, null, null, "bwhite");
        var users = response.getContent();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUsername()).isEqualTo("bwhite");
        assertThat(response.getTotalElements()).isEqualTo(1);
    }

    @Test
    void testGetUsersWithOffsetAcrossDatabases() {
        var response = userAggregationService.getAllUsers(1, 4, null, null, null);
        var users = response.getContent();

        assertThat(users).hasSize(2);
        assertThat(response.getTotalElements()).isEqualTo(6);
    }
}