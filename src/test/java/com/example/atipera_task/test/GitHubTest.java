package com.example.atipera_task.test;

import com.example.atipera_task.dto.BranchDTO;
import com.example.atipera_task.dto.RepositoryDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GitHubTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldReturnRepositoriesForValidUser() {
        ResponseEntity<RepositoryDTO[]> response = restTemplate.getForEntity("/repositories/TheRealDarZen", RepositoryDTO[].class);
        RepositoryDTO[] repositories = response.getBody();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(repositories).isNotNull();
        assertThat(repositories).isNotEmpty();

        RepositoryDTO firstRepo = repositories[0];
        assertThat(firstRepo.getRepositoryName()).isNotNull();
        assertThat(firstRepo.getOwnerLogin()).isEqualTo("TheRealDarZen");
        assertThat(firstRepo.getBranches()).isNotNull();
        assertThat(firstRepo.getBranches().size()).isGreaterThan(0);

        BranchDTO branch = firstRepo.getBranches().getFirst();
        assertThat(branch.getBranchName()).isNotNull();
        assertThat(branch.getLastCommitSha()).isNotNull();

    }
}

