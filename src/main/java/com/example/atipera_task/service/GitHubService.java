package com.example.atipera_task.service;

import com.example.atipera_task.dto.BranchDTO;
import com.example.atipera_task.dto.RepositoryDTO;
import com.example.atipera_task.exception.UserNotFoundException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GitHubService {
    private final RestTemplate restTemplate = new RestTemplate();

    public List<RepositoryDTO> getRepositories(String ownerLogin) {
        String url = "https://api.github.com/users/" + ownerLogin + "/repos";

        ResponseEntity<GitHubRepoResponse[]> response;
        try {
            response = restTemplate.getForEntity(url, GitHubRepoResponse[].class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new UserNotFoundException("User not found");
        }

        assert response.getBody() != null;
        return Arrays.stream(response.getBody())
                .filter(repo -> !repo.isFork())
                .map(repo -> {
                    List<BranchDTO> branches = fetchBranches(repo.getOwner().getLogin(), repo.getName());
                    return new RepositoryDTO(repo.getName(), repo.getOwner().getLogin(), branches);
                })
                .collect(Collectors.toList());
    }

    private List<BranchDTO> fetchBranches(String owner, String repoName) {
        String url = "https://api.github.com/repos/" + owner + "/" + repoName + "/branches";
        ResponseEntity<GitHubBranchResponse[]> response = restTemplate.getForEntity(url, GitHubBranchResponse[].class);

        assert response.getBody() != null;
        return Arrays.stream(response.getBody())
                .map(branch -> new BranchDTO(branch.getName(), branch.getCommit().getSha()))
                .collect(Collectors.toList());
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GitHubRepoResponse {
        private String name;
        private Owner owner;
        private boolean fork;

        @Data
        public static class Owner {
            private String login;
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GitHubBranchResponse {
        private String name;
        private Commit commit;

        @Data
        public static class Commit {
            private String sha;
        }
    }

}
